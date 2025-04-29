package com.game.business.referral;

import com.YLZ.game.constants.BaseConstants;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.business.carouse.mapper.GameCarouseInfoMapper;
import com.game.business.referral.dto.*;
import com.game.business.referral.mapper.ChangePlayerInfoMapper;
import com.game.business.referral.mapper.ReferralBenefitMapper;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
import com.game.business.welfareDeliveryLogs.mapper.WelfareDeliveryLogsMapper;
import com.game.err.ServiceException;
import com.game.utils.TimeQueryUtil;
import com.game.utils.login.dto.PlayerRedisEntity;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.IpUtils;
import com.game.utils.MD5Util;
import com.game.utils.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.system.dto.InvitationReportOutDto;
import org.jeecg.modules.system.entity.brazil.BrazilGameCarouseInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.entity.brazil.BrazilWelfareDeliveryLogsEntity;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerInfoMapper;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Slf4j
public class ChangePlayerInfoServiceImpl implements ChangePlayerInfoService {

    @Resource
    BrazilPlayerWalletInfoService brazilPlayerWalletInfoService;

    @Resource
    private GameCarouseInfoMapper gameCarouseInfoMapper;

    @Resource
    private WelfareDeliveryLogsMapper welfareDeliveryLogsMapper;

    @Resource
    ChangePlayerInfoMapper changePlayerInfoMapper;

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private BrazilPlayerInfoMapper brazilPlayerInfoMapper;

    @Resource
    private ReferralBenefitMapper referralBenefitMapper;

    @Resource
    private BrazilPlayerWalletInfoService playerWalletInfoService;


    @Override
    public ChangePlayerOutDto changePlayerInfoCount() {
        ChangePlayerOutDto outDto;
        try {
            BrazilGameCarouseInfo info = gameCarouseInfoMapper.selectOne(
                    new LambdaQueryWrapper<BrazilGameCarouseInfo>()
                            .eq(BrazilGameCarouseInfo::getAgentId, ThreadLocalUserData.getAgent().getId())
                            .eq(BrazilGameCarouseInfo::getActivityType, BaseConstants.CAROUSE_TYPE_INVITE)
                            .last(" limit 1 ")
            );
            if (info == null) {
                return new ChangePlayerOutDto();
            }
            List<JSONObject> parmList = JSONObject.parseArray(info.getParams()).toJavaList(JSONObject.class);
            if (parmList == null || parmList.isEmpty()) {
                return new ChangePlayerOutDto();
            }
            JSONObject param = parmList.get(0);
            InviteConfigDto configDto = new InviteConfigDto();
            configDto.setBetWater(param.getBigDecimal("betWater"));
            configDto.setDepositCount(param.getInteger("depositCount"));
            configDto.setDepositSum(param.getBigDecimal("depositSum"));

            PlayerRedisEntity playerRedisEntity = ThreadLocalUserData.getUser();
            //不存在查询数据库
            outDto = changePlayerInfoMapper.queryChangePlayerInfoCount(playerRedisEntity.getPlayerId(), BaseConstants.CAROUSE_TYPE_INVITE, configDto.getBetWater());
            return outDto;
        } catch (Exception e) {
            outDto = new ChangePlayerOutDto();
        }
        return outDto;
    }

    @Override
    public List<ChangePlayerInfoOutDto> effectiveBetting() {
        List<ChangePlayerInfoOutDto> changePlayerInfoOutDtoList = new ArrayList<>();
        PlayerRedisEntity playerRedisEntity = ThreadLocalUserData.getUser();
        Long playerId = playerRedisEntity.getPlayerId();
        List<InvitationReportOutDto> treeList;
        treeList = brazilPlayerInfoMapper.getInvitationReportQuery(playerId);
        if (treeList != null && !treeList.isEmpty()) {
            for (InvitationReportOutDto invitationReportOutDto : treeList) {
                ChangePlayerInfoOutDto changePlayerInfoOutDto = new ChangePlayerInfoOutDto();
                changePlayerInfoOutDto.setCustId(invitationReportOutDto.getCustId());
                changePlayerInfoOutDto.setAccumulatedRebateMoney(invitationReportOutDto.getReferralAmount());
                changePlayerInfoOutDto.setOperateAmountMoney(invitationReportOutDto.getBetSumValue());
                changePlayerInfoOutDtoList.add(changePlayerInfoOutDto);
            }
        }
        return changePlayerInfoOutDtoList;
    }

    @Override
    public InviteConfigDto queryInviteCarouseConfigList() {
        // 获取当前活动配置信息
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        BrazilGameCarouseInfo info = gameCarouseInfoMapper.selectOne(
                new LambdaQueryWrapper<BrazilGameCarouseInfo>()
                        .eq(BrazilGameCarouseInfo::getAgentId, agentInfo.getId())
                        .eq(BrazilGameCarouseInfo::getActivityType, BaseConstants.CAROUSE_TYPE_INVITE)
                        .last(" limit 1 ")
        );
        if (info == null) {
            return null;
        }
        List<JSONObject> parmList = JSONObject.parseArray(info.getParams()).toJavaList(JSONObject.class);
        if (parmList == null || parmList.isEmpty()) {
            return null;
        }
        JSONObject param = parmList.get(0);
        JSONObject paramDto = parmList.get(0).getJSONObject("paramList");
        JSONArray paramList=paramDto.getJSONArray("player");//默认获取玩家的
        InviteConfigDto outDto = new InviteConfigDto();
        outDto.setBetWater(param.getBigDecimal("betWater"));
        outDto.setDepositCount(param.getInteger("depositCount"));
        outDto.setDepositSum(param.getBigDecimal("depositSum"));
        List<BrazilWelfareDeliveryLogsEntity> welfareList;
        //是否单一奖励
        Boolean isSingle=param.containsKey("isSingle")?param.getBoolean("isSingle"):false;
        List<InviteParamConfigDto> dataList = new ArrayList<>();
        //获取领取奖励历史
        try {
            //获取领取奖励历史
            if(isSingle!=null && isSingle){
                JSONObject jsonObject = paramList.getJSONObject(0);
                //默认增加一个不可领取的宝箱
                InviteParamConfigDto dto = new InviteParamConfigDto();
                dto.setInviteNum(0);
                dto.setRewardMoney(BigDecimal.ZERO);
                dto.setDepositSum(jsonObject.getBigDecimal("depositSum"));
                dto.setRewardStatus(0);

                PlayerRedisEntity player = ThreadLocalUserData.getUser();
                //获取博主类型奖励配置
                if(player.getPlayerInfo().getPlayerRole()==3){
                    paramList=paramDto.getJSONArray("blogger");
                    jsonObject = paramList.getJSONObject(0);
                    dto.setDepositSum(jsonObject.getBigDecimal("depositSum"));
                }
                dataList.add(dto);
                BigDecimal totalSum = BigDecimal.ZERO;
                //获取该玩家的领取记录-2
                welfareList = welfareDeliveryLogsMapper.queryInviteWelfareList(player.getPlayerId(), BaseConstants.CAROUSE_TYPE_INVITE);
                if (welfareList != null && welfareList.isEmpty()) {
                    for (BrazilWelfareDeliveryLogsEntity item : welfareList) {
                        totalSum = totalSum.add(item.getOperateAmount());
                    }
                }
                outDto.setTotalSum(totalSum);
                //总计邀请玩家-达成该活动目标的玩家数
                Integer count = changePlayerInfoMapper.invitePlayerValidCount(player.getPlayerId(), outDto.getBetWater());
                //计算出剩余待领取的宝箱数
                Integer clickCount=welfareList.size();
                Integer canClickCount=count-clickCount;
                if(canClickCount>0){
                    dataList=new ArrayList<>();
                    InviteParamConfigDto inviteParamConfigDto = new InviteParamConfigDto();
                    inviteParamConfigDto.setInviteNum(canClickCount);
                    BigDecimal reward=jsonObject.getBigDecimal("rewardMoney");
                    inviteParamConfigDto.setRewardMoney(reward.multiply(new BigDecimal(canClickCount)).setScale(2,BigDecimal.ROUND_HALF_DOWN));
                    inviteParamConfigDto.setDepositSum(jsonObject.getBigDecimal("depositSum"));
                    inviteParamConfigDto.setRewardStatus(1);
                    dataList.add(inviteParamConfigDto);
                }
            }else{
                for (int i = 0; i < paramList.size(); i++) {
                    JSONObject jsonObject = paramList.getJSONObject(i);
                    InviteParamConfigDto dto = new InviteParamConfigDto();
                    dto.setInviteNum(jsonObject.getInteger("inviteNum"));
                    dto.setRewardMoney(jsonObject.getBigDecimal("rewardMoney"));
                    dto.setDepositSum(jsonObject.getBigDecimal("depositSum"));
                    dto.setRewardStatus(0);
                    dataList.add(dto);
                }

                PlayerRedisEntity player = ThreadLocalUserData.getUser();
                if(player.getPlayerInfo().getPlayerRole()==3){
                    dataList=new ArrayList<>();
                    paramList=paramDto.getJSONArray("blogger");
                    for (int i = 0; i < paramList.size(); i++) {
                        JSONObject jsonObject = paramList.getJSONObject(i);
                        InviteParamConfigDto dto = new InviteParamConfigDto();
                        dto.setInviteNum(jsonObject.getInteger("inviteNum"));
                        dto.setRewardMoney(jsonObject.getBigDecimal("rewardMoney"));
                        dto.setDepositSum(jsonObject.getBigDecimal("depositSum"));
                        dto.setRewardStatus(0);
                        dataList.add(dto);
                    }
                }
                //获取该玩家的领取记录-2
                welfareList = welfareDeliveryLogsMapper.queryInviteWelfareList(player.getPlayerId(), BaseConstants.CAROUSE_TYPE_INVITE);
                //总计邀请玩家-达成该活动目标的玩家数
                Integer count = changePlayerInfoMapper.invitePlayerValidCount(player.getPlayerId(), outDto.getBetWater());
                dataList.forEach(dto -> {
                    //判断该等级奖励的状态
                    int rewardStatus = count >= dto.getInviteNum() ? 1 : 0;
                    for (BrazilWelfareDeliveryLogsEntity welfare : welfareList) {
                        Integer level = welfare.getRewardLevel();
                        if (Objects.equals(level, dto.getInviteNum())) {
                            rewardStatus = 2;
                            break;
                        }
                    }
                    dto.setRewardStatus(rewardStatus);
                });
            }


        } catch (ServiceBaseException e) {
            if (!e.getErrorId().equals(ServiceErrorCode.ERROR4013.errorCode)) {
                throw new ServiceBaseException(e.errorId, e.message);
            }
        } catch (Exception e) {
            throw new ServiceBaseException("1000", "System error!");
            //
        }
        outDto.setRewardList(dataList);
        return outDto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void getInviteCarouseReward(Integer inviteLevel, HttpServletRequest request) {
        // 获取当前活动配置信息
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        if(agentInfo.getId()!=player.getAgentId()){
            throw new ServiceBaseException(ServiceErrorCode.ERROR1001);
        }
        Boolean isLock = false;
        // 缓存锁
        String taskExecuteCacheKey = "FB:PROCESS:INVITE:REWARD:" + player.getPlayerId();
        String taskExecuteCacheVal = "Locking...";
        try {
            // redis加锁-5分钟
            isLock = redisUtil.tryLock(taskExecuteCacheKey, taskExecuteCacheVal, 60 * 5);
            if (!isLock) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1060);
            }
            //判断该目标是否存在奖励
            BrazilGameCarouseInfo info = gameCarouseInfoMapper.selectOne(
                    new LambdaQueryWrapper<BrazilGameCarouseInfo>()
                            .eq(BrazilGameCarouseInfo::getAgentId, agentInfo.getId())
                            .eq(BrazilGameCarouseInfo::getActivityType, BaseConstants.CAROUSE_TYPE_INVITE)
                            .last(" limit 1 ")
            );
            if (info == null) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1030);
            }
            List<JSONObject> parmList = JSONObject.parseArray(info.getParams()).toJavaList(JSONObject.class);
            if (parmList == null || parmList.isEmpty()) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1030);
            }
            JSONObject param = parmList.get(0);
            InviteConfigDto outDto = new InviteConfigDto();
            outDto.setBetWater(param.getBigDecimal("betWater"));
            outDto.setDepositCount(param.getInteger("depositCount"));
            outDto.setDepositSum(param.getBigDecimal("depositSum"));
            //是否单一奖励
            Boolean isSingle=param.containsKey("isSingle")?param.getBoolean("isSingle"):false;

            if(isSingle!=null && isSingle){

                //获取该玩家的领取记录-2
                List<BrazilWelfareDeliveryLogsEntity> welfareList = welfareDeliveryLogsMapper.queryInviteWelfareList(player.getPlayerId(), BaseConstants.CAROUSE_TYPE_INVITE);
                //总计邀请玩家-达成该活动目标的玩家数
                Integer count = changePlayerInfoMapper.invitePlayerValidCount(player.getPlayerId(), outDto.getBetWater());
                //计算出剩余待领取的宝箱数
                Integer clickCount=welfareList.size();
                Integer canClickCount=count-clickCount;
                if(canClickCount>0){
                    InviteParamConfigDto dto = new InviteParamConfigDto();
                    dto.setInviteNum(canClickCount);

                    JSONObject object=param.getJSONObject("paramList");
                    JSONArray paramList = player.getPlayerInfo().getPlayerRole()==3?object.getJSONArray("blogger"):object.getJSONArray("player");
                    JSONObject jsonObject = paramList.getJSONObject(0);
                    //奖励金额
                    BigDecimal reward=jsonObject.getBigDecimal("rewardMoney");
                    //需要达标的充值金额
                    BigDecimal depositSum = jsonObject.getBigDecimal("depositSum");
                    //判断充值金额 是否达标
                    if (player.getPlayerInfo().getTotalin().compareTo(depositSum) == -1) {
                        throw new ServiceBaseException(ServiceErrorCode.ERROR1074);
                    }
                    for (int i = 0; i < canClickCount; i++) {
                        //设置订单id
                        String txid = MD5Util.MD5Encode(player.getPlayerId() + ":" + new Date().getTime(), "utf8");
                        //发送对应奖励
                        OpPlayerBalanceInDto opPlayerBalanceInDto = new OpPlayerBalanceInDto();
                        opPlayerBalanceInDto.setTransactionId(txid);
                        opPlayerBalanceInDto.setPlayerId(player.getPlayerId());
                        opPlayerBalanceInDto.setAgentId(player.getAgentId());
                        opPlayerBalanceInDto.setOpAmount(reward);
                        opPlayerBalanceInDto.setOperateType(BaseConstants.WALLET_LOG_INVITE_NUM_REWARD);
                        opPlayerBalanceInDto.setOperateSource("INVITE NUM REWARD");
                        opPlayerBalanceInDto.setCarouseId(info.getId());
                        opPlayerBalanceInDto.setCarouseType(BaseConstants.CAROUSE_TYPE_INVITE);
                        opPlayerBalanceInDto.setRewardLevel(clickCount+1);
                        opPlayerBalanceInDto.setClickIp(ThreadLocalUserData.getUserIp());
                        brazilPlayerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
                        clickCount++;
                    }

                }
                return;
            }else {
                //判断是否邀请总人数是否达标
                Integer invitePlayerValidCount = changePlayerInfoMapper.invitePlayerValidCount(player.getPlayerId(), outDto.getBetWater() );
                if (inviteLevel > invitePlayerValidCount) {
                    throw new ServiceBaseException(ServiceErrorCode.ERROR1072);
                }
                JSONObject object=param.getJSONObject("paramList");
                JSONArray paramList = player.getPlayerInfo().getPlayerRole()==3?object.getJSONArray("blogger"):object.getJSONArray("player");
                for (int i = 0; i < paramList.size(); i++) {
                    JSONObject jsonObject = paramList.getJSONObject(i);
                    Integer inviteNum = jsonObject.getInteger("inviteNum");
                    //奖励金额
                    BigDecimal rewardMoney = jsonObject.getBigDecimal("rewardMoney");
                    //需要达标的充值金额
                    BigDecimal depositSum = jsonObject.getBigDecimal("depositSum");
                    if (Objects.equals(inviteNum, inviteLevel)) {

                        //判断充值金额 是否达标
                        if (player.getPlayerInfo().getTotalin().compareTo(depositSum) == -1) {
                            throw new ServiceBaseException(ServiceErrorCode.ERROR1074);
                        }
                        //判断是否已领取
                        if (changePlayerInfoMapper.isClickReward(player.getPlayerId(), BaseConstants.CAROUSE_TYPE_INVITE, inviteNum) > 0) {
                            throw new ServiceBaseException(ServiceErrorCode.ERROR1031);
                        }
                        //判断同ip是否领取
                        String ip = IpUtils.getIpAddr(request);
                        if (StringUtils.isBlank(ip)) {
                            throw new ServiceBaseException(ServiceErrorCode.ERROR1058);
                        }
                        Integer clickIPNum = changePlayerInfoMapper.isClickFroIp(BaseConstants.CAROUSE_TYPE_INVITE, inviteNum, ip);
                        //设置订单id
                        String txid = MD5Util.MD5Encode(player.getPlayerId() + ":" + new Date().getTime(), "utf8");
                        if (clickIPNum == 0) {
                            //发送对应奖励
                            OpPlayerBalanceInDto dto = new OpPlayerBalanceInDto();
                            dto.setTransactionId(txid);
                            dto.setPlayerId(player.getPlayerId());
                            dto.setAgentId(player.getAgentId());
                            dto.setOpAmount(rewardMoney);
                            dto.setOperateType(BaseConstants.WALLET_LOG_INVITE_NUM_REWARD);
                            dto.setOperateSource("INVITE NUM REWARD");
                            dto.setCarouseId(info.getId());
                            dto.setCarouseType(BaseConstants.CAROUSE_TYPE_INVITE);
                            dto.setRewardLevel(inviteNum);
                            dto.setClickIp(ip);
                            brazilPlayerWalletInfoService.opPlayerBalance(dto);
                        } else {
                            BrazilWelfareDeliveryLogsEntity deliveryLog = new BrazilWelfareDeliveryLogsEntity();
                            deliveryLog.setPlayerId(player.getPlayerId());
                            deliveryLog.setAgentId(player.getAgentId());
                            deliveryLog.setWelfareType(BaseConstants.CAROUSE_TYPE_INVITE);
                            deliveryLog.setOperateAmount(rewardMoney);
                            deliveryLog.setStatisticalDate(LocalDate.now());
                            deliveryLog.setStatisticalTime(LocalDateTime.now());
                            deliveryLog.setClickTime(LocalDateTime.now());
                            deliveryLog.setStatus(2);
                            deliveryLog.setTxid(txid);
                            deliveryLog.setClickIp(ip);
                            deliveryLog.setRewardLevel(inviteNum);
                            welfareDeliveryLogsMapper.insert(deliveryLog);
                        }
                        return;
                    }
                }
            }
            //奖励不存在
            throw new ServiceBaseException(ServiceErrorCode.ERROR1030);

        }catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new ServiceException(e.getMessage());
        } finally {
            //解锁
            if (isLock) {
                redisUtil.unlock(taskExecuteCacheKey, taskExecuteCacheVal);
            }
        }

    }

    @Override
    public MyInvitationDataOutDto getMySubordinates() {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        MyInvitationDataOutDto myInvitationDataDto = new MyInvitationDataOutDto();
        //佣金数据
        myInvitationDataDto.setInvitationCommissionOutDto(referralBenefitMapper.getInvitationCommission(player.getAgentId(), player.getPlayerId()));
        //下级总投注数据
        myInvitationDataDto.setLowerLevelTotalDataOutDto(referralBenefitMapper.getLowerLevelTotalData(player.getAgentId(), player.getPlayerId()));
        //下级总数据
        myInvitationDataDto.setLowerLevelTotalBettingDataOutDto(referralBenefitMapper.getLowerLevelTotalBettingData(player.getAgentId(), player.getPlayerId()));
        return myInvitationDataDto;
    }

    @Override
    public IPage<SubordinateDataOutDto> getContributingUsers(Integer pageNo, Integer pageSize, String startTime, String endTime, Integer gameType) {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        Page<SubordinateDataOutDto> page = new Page<>(pageNo, pageSize);
        return referralBenefitMapper.getContributingUsers(page, startTime, endTime, gameType, player.getPlayerId());
    }

    @Override
    public IPage<ContributingUsersOutDto> getPlayersSubordinate(PlayerInDto playerInDto) {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        Page<ContributingUsersOutDto> page = new Page<>(playerInDto.getPageNo(), playerInDto.getPageSize());
        return referralBenefitMapper.getPlayersSubordinate(page, playerInDto, player.getPlayerId());
    }

    @Override
    public IPage<PlayerSubordinateOutDto> getPlayerSubordinate(PlayerInDto playerInDto) {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        Page<PlayerSubordinateOutDto> page = new Page<>(playerInDto.getPageNo(), playerInDto.getPageSize());
        return referralBenefitMapper.getPlayerSubordinate(page, playerInDto, player.getPlayerId());
    }

    @Override
    public IPage<RechargeStatisticsOutDto> getRechargeStatistics(PlayerInDto playerInDto) {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        Page<RechargeStatisticsOutDto> page = new Page<>(playerInDto.getPageNo(), playerInDto.getPageSize());
        return referralBenefitMapper.getRechargeStatistics(page, playerInDto, player.getPlayerId());
    }

    @Override
    public IPage<BettingStatisticsOutDto> getBettingStatistics(PlayerInDto playerInDto) {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        Page<BettingStatisticsOutDto> page = new Page<>(playerInDto.getPageNo(), playerInDto.getPageSize());
        return referralBenefitMapper.getBettingStatistics(page, playerInDto, player.getPlayerId());
    }

    @Override
    public List<GameBrandTree> getGameBrandTree() {
        return referralBenefitMapper.getGameBrandTree();
    }

    @Override
    public IPage<PlayerRegistrationInformationOutDto> getPlayerRegistrationInformation(PlayerRegistrationInDto playerRegistrationInDto) {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        Page<PlayerRegistrationInformationOutDto> page = new Page<>(playerRegistrationInDto.getPageNo(), playerRegistrationInDto.getPageSize());
        IPage<PlayerRegistrationInformationOutDto> playerRegistrationInformationOutDtoPage = referralBenefitMapper.getPlayerRegistrationInformation(page, playerRegistrationInDto, player.getPlayerId());
        playerRegistrationInformationOutDtoPage.getRecords().forEach(record -> {
            record.setLoginStatus(redisUtil.hasKey("auth:" + player.getAgentId() + "_" + record.getPlayerId()));
        });
        return playerRegistrationInformationOutDtoPage;
    }

    @Override
    public TodayCommissionOutDto getTodayCommission() {
        BrazilPlayerInfo player = ThreadLocalUserData.getUser().getPlayerInfo();
        TodayCommissionOutDto todayCommissionOutDto = new TodayCommissionOutDto();
        todayCommissionOutDto.setPlayerId(player.getCustId());
        todayCommissionOutDto.setPlayerLevel(player.getStatus());
        todayCommissionOutDto.setTodayCommission(referralBenefitMapper.getTodayCommission(player.getAgentId(), player.getId(), TimeQueryUtil.timeQuery(2)));
        return todayCommissionOutDto;
    }

    @Override
    public IPage<CommissionRecordsOutDto> getCommissionRecords(Integer searchDay, Integer pageNo, Integer pageSize) {
        Page<CommissionRecordsOutDto> page = new Page<>(pageNo, pageSize);
        return referralBenefitMapper.getCommissionRecords(page, TimeQueryUtil.timeQuery(searchDay), ThreadLocalUserData.getUser().getPlayerId(), ThreadLocalUserData.getAgent().getId());
    }

    @Override
    public BigDecimal getCommissionRecordsAssemble(Integer searchDay, Integer pageNo, Integer pageSize) {
        return referralBenefitMapper.getCommissionRecordsAssemble(TimeQueryUtil.timeQuery(searchDay), ThreadLocalUserData.getUser().getPlayerId(), ThreadLocalUserData.getAgent().getId());
    }

    @Override
    public IPage<SubordinateEventsOutDto> getSubordinateEvents(PlayerInDto playerInDto) {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        Page<SubordinateEventsOutDto> page = new Page<>(playerInDto.getPageNo(), playerInDto.getPageSize());
        IPage<SubordinateEventsOutDto> iPage = referralBenefitMapper.getSubordinateEvents(page, playerInDto, player.getPlayerId(), player.getAgentId());
        iPage.getRecords().forEach(x -> x.setTotal(x.getAgentCommission().add(x.getEventCommission())));
        return iPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void getCommissionCollection() {
        BrazilPlayerInfo player = ThreadLocalUserData.getUser().getPlayerInfo();
        BigDecimal referralAmount = referralBenefitMapper.getTodayCommission(player.getAgentId(), player.getId(), TimeQueryUtil.timeQuery(2));
        if (referralAmount.compareTo(BigDecimal.ZERO) > 0) {
            //设置订单id
            String txId = MD5Util.MD5Encode(player.getId() + ":" + new Date().getTime(), "utf8");
            // 更新钱包数据-上分
            OpPlayerBalanceInDto opPlayerBalanceInDto = new OpPlayerBalanceInDto();
            opPlayerBalanceInDto.setTransactionId(txId);
            opPlayerBalanceInDto.setPlayerId(player.getId());
            opPlayerBalanceInDto.setAgentId(player.getAgentId());
            opPlayerBalanceInDto.setCarouseId(player.getId());
            opPlayerBalanceInDto.setCarouseType(BaseConstants.CAROUSE_TYPE_REFERRAL);
            opPlayerBalanceInDto.setOpAmount(referralAmount);
            opPlayerBalanceInDto.setOperateType(BaseConstants.WALLET_LOG_OPERATE_REFERRAL);
            opPlayerBalanceInDto.setOperator("Subordinate Betting Rebate");
            opPlayerBalanceInDto.setOperateSource("Rebate Date " + LocalDate.now());
            opPlayerBalanceInDto.setClickIp(ThreadLocalUserData.getUserIp());
            playerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
            referralBenefitMapper.updateCompleteReferral(ThreadLocalUserData.getUser().getPlayerId(), TimeQueryUtil.timeQuery(2));
        }
    }

    @Override
    public List<ContactInformationOutDto> getContactInformation() {
        return referralBenefitMapper.getContactInformation();
    }

    @Override
    public BettingStatisticsSummaryOutDto getBettingStatisticsSummary(PlayerInDto playerInDto) {
        Long playerId = ThreadLocalUserData.getUser().getPlayerId();
        return referralBenefitMapper.getBettingStatisticsSummary(playerInDto, playerId);
    }

    @Override
    public RechargeStatisticsSummaryOutDto getRechargeStatisticsSummary(PlayerInDto playerInDto) {
        Long playerId = ThreadLocalUserData.getUser().getPlayerId();
        return referralBenefitMapper.getRechargeStatisticsSummary(playerInDto, playerId);
    }

    @Override
    public PlayerSubordinateSummaryOutDto getPlayerSubordinateSummary(PlayerInDto playerInDto) {
        Long playerId = ThreadLocalUserData.getUser().getPlayerId();
        return referralBenefitMapper.getPlayerSubordinateSummary(playerInDto, playerId,"+"+playerId);
    }

    @Override
    public ContributingUsersOutDtoSummary getPlayersSubordinateSummary(PlayerInDto playerInDto) {
        return referralBenefitMapper.getPlayersSubordinateSummary(playerInDto, ThreadLocalUserData.getUser().getPlayerId());
    }

    @Override
    public IPage<SubordinateDataDetailsOutDto> getContributingUsersDetails(Integer pageNo, Integer pageSize, String startTime, Integer gameType, String playerId) {
        Page<SubordinateDataDetailsOutDto> page = new Page<>(pageNo, pageSize);
        return referralBenefitMapper.getContributingUsersDetails(page, startTime, gameType, ThreadLocalUserData.getUser().getPlayerId(), playerId);
    }

    @Override
    public SubordinateDetailsSummaryOutDto getContributingUsersSummaryDetails(String startTime, Integer gameType, String playerId) {
        return referralBenefitMapper.getContributingUsersSummaryDetails(startTime, gameType, ThreadLocalUserData.getUser().getPlayerId(), playerId);
    }

    @Override
    public BettingStatisticsDetailsSummaryOutDto getBettingStatisticsDetails(Integer pageNo, Integer pageSize, String startTime, String endTime, Integer gameType, Long playerId) {
        Page<BettingStatisticsDetailsOutDto> page = new Page<>(pageNo, pageSize);
        IPage<BettingStatisticsDetailsOutDto> bettingStatisticsDetails = referralBenefitMapper.getBettingStatisticsDetails(page, startTime, endTime, gameType, playerId);
        BettingStatisticsDetailsSummaryOutDto bettingStatisticsDetailsSummaryOutDto = new BettingStatisticsDetailsSummaryOutDto();
        BigDecimal bettingAmount = new BigDecimal(0);
        Integer betsNumber = 0;
        BigDecimal winLose = new BigDecimal(0);
        for (BettingStatisticsDetailsOutDto bettingStatisticsDetailsOutDto : bettingStatisticsDetails.getRecords()) {
            bettingAmount = bettingAmount.add(bettingStatisticsDetailsOutDto.getBettingAmount());
            betsNumber++;
            winLose = winLose.add(bettingStatisticsDetailsOutDto.getWinLose());
        }
        bettingStatisticsDetailsSummaryOutDto.setBetsNumber(betsNumber);
        bettingStatisticsDetailsSummaryOutDto.setBettingAmount(bettingAmount);
        bettingStatisticsDetailsSummaryOutDto.setWinLose(winLose);
        bettingStatisticsDetailsSummaryOutDto.setBettingStatisticsDetailsOutDtoIPage(bettingStatisticsDetails);
        return bettingStatisticsDetailsSummaryOutDto;
    }

    @Override
    public List<ProportionalCommitteeOutDto> getProportionalCommittee() {
        return referralBenefitMapper.getProportionalCommittee(ThreadLocalUserData.getAgent().getId());
    }

}
