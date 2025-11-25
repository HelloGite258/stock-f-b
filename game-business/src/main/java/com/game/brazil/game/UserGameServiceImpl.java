package com.game.brazil.game;

import com.YLZ.game.constants.BaseConstants;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.brazil.config.SystemConfigService;
import com.game.brazil.game.dto.*;
import com.game.brazil.take.dto.OrderHistoryInDto;
import com.game.brazil.take.dto.OrderHistoryOutDto;
import com.game.business.carouse.mapper.GameCarouseInfoMapper;
import com.game.business.game.brand.GameBrandService;
import com.game.business.verificationOfWithdrawalLog.service.VerificationOfWithdrawalLogService;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
import com.game.business.welfareDeliveryLogs.mapper.WelfareDeliveryLogsMapper;
import com.game.common.constant.StaticConstant;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.err.ServiceException;
import com.game.utils.MD5Util;
import com.game.utils.RedisUtil;
import com.game.utils.StringUtils;
import com.game.utils.login.dto.PlayerRedisEntity;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.system.dto.GameBrandInDto;
import org.jeecg.modules.system.entity.brazil.*;
import org.jeecg.modules.system.mapper.brazil.*;
import org.jeecg.modules.system.util.InternalApiUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static com.YLZ.game.constants.GameConstants.*;

@Slf4j
@Service
public class UserGameServiceImpl implements UserGameService {

    @Value("${game.brGameBaseUrl}")
    private String brGameBaseUrl;

    @Value("${game.brGameBaseUrl2}")
    private String brGameBaseUrl2;

    @Value("${game.brGameBaseUrl3}")
    private String brGameBaseUrl3;

    @Resource
    private GameBrandService gameBrandService;

    @Resource
    private GameCarouseInfoMapper gameCarouseInfoMapper;

    @Resource
    private SystemConfigService systemConfigService;

    @Autowired
    @Qualifier("restTemplate")
    private RestTemplate restTemplate;

    @Autowired(required = false) // 这个可以解决idea报错
    @Qualifier("restTemplateOfServe") // 表示根据名称来找bean
    private RestTemplate restTemplateOfServe;

    @Resource
    private WelfareDeliveryLogsMapper welfareDeliveryLogsMapper;

    @Resource
    BrazilPlayerReferralInfoMapper brazilPlayerReferralInfoMapper;
    @Resource
    RedisUtil redisUtil;
    @Resource
    BrailInviteChestInfoMapper brailInviteChestInfoMapper;

    @Resource
    private BrazilPlayerWalletInfoService playerWalletInfoService;

    @Resource
    VerificationOfWithdrawalLogService verificationOfWithdrawalLogService;

    @Resource
    GameBrandMapper gameBrandMapper;

    @Resource
    BrazilTranscationLogInfoMapper brazilTranscationLogInfoMapper;


    /**
     * 根据分类名称 查询热门游戏列表
     *
     * @param category 分类名称
     * @return 游戏列表
     */
    @Override
    public List<GameInfoDto> getGameSlotList(String category) {
        //获取列表
        return gameBrandService.getBrBrandList(ThreadLocalUserData.getAgent().getSiteId(), null, getGameCategory(category));
    }


    /**
     * 根据品牌 分类 查询热门游戏列表
     *
     * @param brandId    品牌Id
     * @param categoryId 分类Id
     * @return 游戏列表
     */
    @Override
    public List<GameInfoDto> getGameSlotList(Integer brandId, Integer categoryId) {
        //获取列表
        return gameBrandService.getBrBrandList(ThreadLocalUserData.getAgent().getId(), brandId, categoryId);
    }

    /**
     * 根据品牌名称 分类Id 查询热门游戏列表
     *
     * @param playType 品牌名称
     * @param category 分类Id
     * @return 游戏列表
     */
    @Override
    public List<GameInfoDto> getGameTypeList(String playType, String category) {
        if (
                playType.equals("Slots") ||
                        playType.equals("Blockchain") ||
                        playType.equals("Cartas") ||
                        playType.equals("Pescaria") ||
                        playType.equals("Ao Vivo") ||
                        playType.equals("Esporte")
        ) {
            return getGameSlotList(playType);
        } else {
            return gameBrandService.getBrBrandList(playType, getGameCategory(category), ThreadLocalUserData.getAgent().getSiteId());
        }
    }

    @Override
    public List<GameInfoDto> getGameTypeList(Integer brandId, Integer categoryId) {
        return gameBrandService.getBrBrandList(brandId, categoryId, ThreadLocalUserData.getAgent().getSiteId());
    }

    @Override
    public List<String> getGameBrandList(Integer category) {
        Long agentId = ThreadLocalUserData.getAgent().getSiteId();
        GameBrandInDto dto = new GameBrandInDto();
        dto.setCategoryId(category);
        dto.setAgentId(agentId);
        List<GameBrandEntity> brandEntities = gameBrandMapper.getAgentGameBrandList2(dto);
        List<String> list = new ArrayList<>();
        brandEntities.forEach(item -> {
            if (item.getAvailable()) {
                list.add(item.getBrandName());
            }
        });
        return list;
    }

    public Integer getGameCategory(String category) {
        category = category.replaceAll(" ", "").toLowerCase();
        switch (category) {
            case "slots":
                return GAME_CATEGORY_SLOT;
            case "cartas":
            case "blockchain":
                return GAME_CATEGORY_LEISURE;
            case "aovivo":
                return GAME_CATEGORY_LIVE;
            case "esporte":
                return GAME_CATEGORY_SPORT;
            case "pescaria":
                return GAME_CATEGORY_FISHING;
            default:
                return null;
        }
    }

    @Override
    public List<GiftOutDto> getGift() {
        List<GiftOutDto> list = new ArrayList<>();
        List<BrazilGameCarouseInfo> bannerChartConfigs = gameCarouseInfoMapper.selectList(new LambdaQueryWrapper<BrazilGameCarouseInfo>()
                .eq(BrazilGameCarouseInfo::getAgentId, ThreadLocalUserData.getAgent().getSiteId())
                .eq(BrazilGameCarouseInfo::getAvailable, true)
                .orderByAsc(BrazilGameCarouseInfo::getSort));
        if (bannerChartConfigs != null && !bannerChartConfigs.isEmpty()) {
            for (BrazilGameCarouseInfo bar : bannerChartConfigs) {
                GiftOutDto gift = new GiftOutDto();
                gift.setId(Long.valueOf(bar.getActivityType()));
                gift.setImage(bar.getImgUrl());
                gift.setTitle(bar.getActivityName());
                gift.setUrl(bar.getDescription());
                gift.setWeigh(bar.getSort());
                list.add(gift);
            }
        }
        return list;
    }

    @Override
    public String gameUrl(GameInfoDto gameInfoDto) throws UnknownHostException {
        //禁止游戏判断
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        if (player.getPlayerInfo().getGameStatus()) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1106);
        }
        GameInfoSwitchingEntity gameInfoSwitchingEntity = gameBrandService.queryGameSwitchingInfo(gameInfoDto.getGame_code(),
                gameInfoDto.getId(), player.getAgentId());
        if (gameInfoSwitchingEntity == null) {
            //游戏未开启或关闭中
            throw new ServiceBaseException(ServiceErrorCode.ERROR1108);
        }
        gameInfoDto.setGame_code(gameInfoSwitchingEntity.getGameId());
        gameInfoDto.setName(gameInfoSwitchingEntity.getBrandName());
        gameInfoDto.setGame_type(gameInfoSwitchingEntity.getType());
        return getGameUrl(gameInfoDto);
    }

    @Override
    public String gameUrl2(GameInfoDto gameInfoDto) throws UnknownHostException {
        //禁止游戏判断
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        if (player.getPlayerInfo().getGameStatus()) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1106);
        }
        GameInfoSwitchingEntity gameInfoSwitchingEntity = gameBrandService.queryGameSwitchingInfo(gameInfoDto.getGame_code(),
                gameInfoDto.getId(), player.getAgentId());

        if (gameInfoSwitchingEntity != null) {
            //游戏未开启或关闭中
            gameInfoDto.setGame_code(gameInfoSwitchingEntity.getGameId());
            gameInfoDto.setName(gameInfoSwitchingEntity.getBrandName());
            gameInfoDto.setGame_type(gameInfoSwitchingEntity.getType());
            return getGameUrl(gameInfoDto);
        } else {
            try {
                GameInfoEntity gameInfoEntity = gameBrandService.queryGameInfo(gameInfoDto.getGame_code(),
                        gameInfoDto.getId());
                if (gameInfoEntity == null) {
                    throw new ServiceBaseException(ServiceErrorCode.ERROR1108);
                }
                String device = "m";
                return getGameUrl(gameInfoEntity, device, gameInfoDto.getLang());
            } catch (Exception e) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1108);
            }
        }
    }

    @Override
    public UserInviteConfigDto getInvite() {
        UserInviteConfigDto userInviteConfigDto = new UserInviteConfigDto();
        //获取下级达标配置
        JSONObject agentConfig = systemConfigService.getSystemConfig(ThreadLocalUserData.getAgent().getSiteId(), "agentConfig");
        BigDecimal needDeposit = agentConfig.getBigDecimal("agent_activation_deposit_amount");
        BigDecimal needBet = agentConfig.getBigDecimal("agent_effective_turnover");

        userInviteConfigDto.setDepositSum(needDeposit);
        userInviteConfigDto.setTotalSum(needBet);
        //获取活动配置
        BrazilGameCarouseInfo info = gameCarouseInfoMapper.selectOne(
                new LambdaQueryWrapper<BrazilGameCarouseInfo>()
                        .eq(BrazilGameCarouseInfo::getAgentId, ThreadLocalUserData.getAgent().getSiteId())
                        .eq(BrazilGameCarouseInfo::getActivityType, BaseConstants.CAROUSE_TYPE_INVITE)
                        .eq(BrazilGameCarouseInfo::getAvailable, true)
                        .last(" limit 1 ")
        );
        if (info != null) {
            userInviteConfigDto.setId(info.getId());
            //获取对应的参数配置
            BrazilInviteChestInfo brazilInviteChestInfo = getInviteChest();
            List<JSONObject> parmList = new ArrayList<>();
            try {
                if (brazilInviteChestInfo != null) {
                    if (brazilInviteChestInfo.getOpenStatus() && org.apache.commons.lang3.StringUtils.isNotBlank(brazilInviteChestInfo.getParams())) {
                        JSONObject jsonObject = new JSONObject();
                        JSONObject player = new JSONObject();
                        player.put("player", JSONObject.parseArray(brazilInviteChestInfo.getParams()).toJavaList(JSONObject.class));
                        jsonObject.put("paramList", player);
                        parmList.add(jsonObject);
                    }
                } else if (StringUtils.isNotBlank(info.getParams())) {
                    parmList = JSONObject.parseArray(info.getParams()).toJavaList(JSONObject.class);
                }
            } catch (Exception e) {
                log.error(e.getMessage(), e);
            }
            if (parmList != null && parmList.size() > 0) {
                JSONObject paramDto = parmList.get(0).getJSONObject("paramList");
                JSONArray paramList = paramDto.getJSONArray("player");//默认获取玩家的
                List<JSONObject> list = paramList.toJavaList(JSONObject.class);
                List<BrazilWelfareDeliveryLogsEntity> invites = new ArrayList<>();
                Integer fCount = 0;
                try {
                    //获取玩家
                    PlayerRedisEntity playerRedisEntity = ThreadLocalUserData.getUser();
                    Boolean firstDeposit = brazilInviteChestInfo.getNeedFirstDeposit();
                    //查询达标玩家数量
                    fCount = brazilPlayerReferralInfoMapper.queryBaoxiangFinishChildCount(needDeposit, needBet, firstDeposit, playerRedisEntity.getPlayerId());

                    //查询已领取的数量
                    invites = welfareDeliveryLogsMapper.queryInviteBaoxiangList(
                            playerRedisEntity.getPlayerId(),
                            BaseConstants.CAROUSE_TYPE_INVITE
                    );
                } catch (Exception e) {
                    log.error(e.getMessage(), e);
                }
                for (JSONObject jsonObject : list) {
                    Integer inviteNum = jsonObject.getInteger("inviteNum");
                    if (inviteNum < 1) {
                        continue;
                    }
                    UserInviteParamConfigDto userInviteParamConfigDto = new UserInviteParamConfigDto();
                    userInviteParamConfigDto.setId(inviteNum);
                    //0 未开 1 可以开 2 已经开了
                    Integer status = 0;
                    if (fCount >= inviteNum) {
                        status = 1;
                        //判断是否领取过
                        for (BrazilWelfareDeliveryLogsEntity invite : invites) {
                            if (invite.getRewardLevel().equals(inviteNum)) {
                                if (invite.getIsPlayerClick() != null && invite.getIsPlayerClick()) {
                                    status = 2;
                                }
                                if (invite.getStatus() != 0) {
                                    status = 2;
                                }
                                break;
                            }
                        }
                    }
                    userInviteParamConfigDto.setOpen(status);
                    userInviteParamConfigDto.setPrize(jsonObject.getBigDecimal("rewardMoney"));
                    userInviteParamConfigDto.setNum(inviteNum);
                    userInviteParamConfigDto.setDm(jsonObject.getBigDecimal("betAmountLimit"));
                    userInviteConfigDto.getData().add(userInviteParamConfigDto);
                }
            }

        }
        return userInviteConfigDto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void getInvite(Integer inviteNum, HttpServletRequest request) {
        //获取玩家
        PlayerRedisEntity playerRedisEntity = ThreadLocalUserData.getUser();
        Boolean isLock = false;
        // 缓存锁
        String taskExecuteCacheKey = "FB:PROCESS:getBoxiangReward:" + playerRedisEntity.getPlayerId();
        String taskExecuteCacheVal = "Locking...";
        try {
            // redis加锁-5分钟
            isLock = redisUtil.tryLock(taskExecuteCacheKey, taskExecuteCacheVal, 60 * 5);
            if (!isLock) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1043);
            }
            UserInviteConfigDto dto = getInvite();
            for (UserInviteParamConfigDto datum : dto.getData()) {
                if (inviteNum.equals(datum.getId())) {
                    if (datum.getOpen() == 1) {//领取奖励
                        //查询订单
                        BrazilWelfareDeliveryLogsEntity logsEntity = welfareDeliveryLogsMapper.selectOne(
                                new LambdaQueryWrapper<BrazilWelfareDeliveryLogsEntity>()
                                        .eq(BrazilWelfareDeliveryLogsEntity::getWelfareType, BaseConstants.CAROUSE_TYPE_INVITE)
                                        .eq(BrazilWelfareDeliveryLogsEntity::getAgentId, playerRedisEntity.getAgentId())
                                        .eq(BrazilWelfareDeliveryLogsEntity::getPlayerId, playerRedisEntity.getPlayerId())
                                        .eq(BrazilWelfareDeliveryLogsEntity::getRewardLevel, datum.getId())
                        );
                        if (logsEntity != null) {
                            logsEntity.setIsPlayerClick(true);
                            welfareDeliveryLogsMapper.updateById(logsEntity);
                        } else {
                            //设置订单id
                            String txid = MD5Util.MD5Encode(playerRedisEntity.getPlayerId() + "getbaoxiangreward" + new Date().getTime(), "utf8");
                            //修改为审核发放
                            BrazilWelfareDeliveryLogsEntity deliveryLog = new BrazilWelfareDeliveryLogsEntity();
                            deliveryLog.setPlayerId(playerRedisEntity.getPlayerId());
                            deliveryLog.setAgentId(playerRedisEntity.getAgentId());
                            deliveryLog.setWelfareType(BaseConstants.CAROUSE_TYPE_INVITE);
                            deliveryLog.setOperateAmount(datum.getPrize());
                            deliveryLog.setStatisticalDate(LocalDate.now());
                            deliveryLog.setStatisticalTime(LocalDateTime.now());
                            deliveryLog.setClickTime(LocalDateTime.now());
                            deliveryLog.setStatus(0);
                            deliveryLog.setTxid(txid);
                            deliveryLog.setRewardLevel(datum.getNum());
                            deliveryLog.setClickIp(ThreadLocalUserData.getUserIp());
                            deliveryLog.setDeviceId(null);
                            deliveryLog.setTotalDepositAmount(playerRedisEntity.getPlayerInfo().getTotalin());
                            deliveryLog.setOrderStatus(false);
                            deliveryLog.setIsPlayerClick(true);
                            welfareDeliveryLogsMapper.insert(deliveryLog);
                        }

                        /*
                        //发送对应奖励
                        OpPlayerBalanceInDto opPlayerBalanceInDto = new OpPlayerBalanceInDto();
                        opPlayerBalanceInDto.setTransactionId(txid);
                        opPlayerBalanceInDto.setPlayerId(playerRedisEntity.getPlayerId());
                        opPlayerBalanceInDto.setAgentId(playerRedisEntity.getAgentId());
                        opPlayerBalanceInDto.setOpAmount(datum.getPrize());
                        opPlayerBalanceInDto.setOperateType(BaseConstants.WALLET_LOG_INVITE_NUM_REWARD);
                        opPlayerBalanceInDto.setOperateSource("邀请宝箱");
                        opPlayerBalanceInDto.setCarouseId(dto.getId());
                        opPlayerBalanceInDto.setCarouseType(BaseConstants.CAROUSE_TYPE_INVITE);
                        opPlayerBalanceInDto.setRewardLevel(datum.getNum());
                        opPlayerBalanceInDto.setClickIp(ThreadLocalUserData.getUserIp());
                        playerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
                        //打码任务
                        if (datum.getDm() != null && datum.getDm().compareTo(BigDecimal.ZERO) == 1) {
                            //增加打码
                            verificationOfWithdrawalLogService.upVerificationOfWithdrawal(
                                    playerRedisEntity.getAgentId(),
                                    playerRedisEntity.getPlayerId(),
                                    BigDecimal.ZERO,
                                    datum.getPrize(),
                                    BigDecimal.ZERO,
                                    datum.getDm(),
                                    BaseConstants.CAROUSE_TYPE_INVITE,
                                    false);
                        }*/
                    }
                }
            }
        } catch (ServiceBaseException e) {
            log.error(e.getMessage(), e);
            throw new ServiceBaseException("Unknow error!");
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new ServiceBaseException("Unknow error!");
        } finally {
            //解锁
            if (isLock) {
                redisUtil.unlock(taskExecuteCacheKey, taskExecuteCacheVal);
            }
        }

    }

    @Override
    public BrazilInviteChestInfo getInviteChest() {
        Long workerId = ThreadLocalUserData.getHWorkerId();
        Long agentId = ThreadLocalUserData.getHAgentId() != null ? ThreadLocalUserData.getHAgentId() : ThreadLocalUserData.getAgent().getDefaultAgentId();
        try {
            PlayerRedisEntity playerRedisEntity = ThreadLocalUserData.getUser();
            workerId = playerRedisEntity.getPlayerInfo().getWorkerId();
            agentId = playerRedisEntity.getPlayerInfo().getAgentId();
        } catch (Exception e) {
            //未登录获取不到
        }
        LambdaQueryWrapper<BrazilInviteChestInfo> queryWrapper = new LambdaQueryWrapper<BrazilInviteChestInfo>();
        queryWrapper.eq(BrazilInviteChestInfo::getAgentId, agentId);
        queryWrapper.isNotNull(BrazilInviteChestInfo::getParams);
        Boolean queryWorker = false;
        if (workerId != null) {
            queryWrapper.eq(BrazilInviteChestInfo::getWorkerId, workerId);
            queryWorker = true;
        } else {
            queryWrapper.isNull(BrazilInviteChestInfo::getWorkerId);
        }
        queryWrapper.last("limit 1");

        BrazilInviteChestInfo brazilInviteChestInfo = brailInviteChestInfoMapper.selectOne(
                queryWrapper
        );
        if (queryWorker && brazilInviteChestInfo == null) {
            //查询代理的
            LambdaQueryWrapper<BrazilInviteChestInfo> queryWrapper2 = new LambdaQueryWrapper<>();
            queryWrapper2.eq(BrazilInviteChestInfo::getAgentId, agentId);
            queryWrapper2.isNull(BrazilInviteChestInfo::getWorkerId);
            queryWrapper2.isNotNull(BrazilInviteChestInfo::getParams);
            queryWrapper2.last("limit 1");
            brazilInviteChestInfo = brailInviteChestInfoMapper.selectOne(
                    queryWrapper2
            );

        }
        if (brazilInviteChestInfo == null) {
            //查询代理的
            LambdaQueryWrapper<BrazilInviteChestInfo> queryWrapper2 = new LambdaQueryWrapper<>();
            queryWrapper2.eq(BrazilInviteChestInfo::getAgentId, ThreadLocalUserData.getAgent().getDefaultAgentId());
            queryWrapper2.isNull(BrazilInviteChestInfo::getWorkerId);
            queryWrapper2.isNotNull(BrazilInviteChestInfo::getParams);
            queryWrapper2.last("limit 1");
            brazilInviteChestInfo = brailInviteChestInfoMapper.selectOne(
                    queryWrapper2
            );
        }
        return brazilInviteChestInfo;
    }

    @Override
    public JSONArray getGiftParams(Integer id) {
        BrazilGameCarouseInfo data = gameCarouseInfoMapper.selectOne(
                new LambdaQueryWrapper<BrazilGameCarouseInfo>()
                        .eq(BrazilGameCarouseInfo::getAgentId, ThreadLocalUserData.getAgent().getSiteId())
                        .eq(BrazilGameCarouseInfo::getActivityType, id)
                        .eq(BrazilGameCarouseInfo::getAvailable, true)
                        .last("limit 1")
        );
        if (data != null && org.apache.commons.lang3.StringUtils.isNotBlank(data.getParams())) {
            return JSONArray.parseArray(data.getParams());
        }
        return null;
    }

    @Override
    public OrderHistoryOutDto getWithdrawalOrder() {
        OrderHistoryOutDto orderHistoryOutDto = new OrderHistoryOutDto();
        BrazilTranscationLogInfo brazilTranscationLogInfo = brazilTranscationLogInfoMapper.selectOne(new LambdaQueryWrapper<BrazilTranscationLogInfo>()
                .eq(BrazilTranscationLogInfo::getPlayerId, ThreadLocalUserData.getUser().getPlayerId())
                .eq(BrazilTranscationLogInfo::getOrderType, 2)
                .eq(BrazilTranscationLogInfo::getOperateStatus, 0)
                .orderByDesc(BrazilTranscationLogInfo::getOperateTime)
                .last(" limit 1"));
        if (brazilTranscationLogInfo != null) {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            if (brazilTranscationLogInfo.getOperateTime() != null) {
                orderHistoryOutDto.setCreate_time(dateFormat.format(brazilTranscationLogInfo.getOperateTime()));
            }
            orderHistoryOutDto.setId(brazilTranscationLogInfo.getId());
            orderHistoryOutDto.setAdd_order(brazilTranscationLogInfo.getTransactionId());
            orderHistoryOutDto.setTake_order(brazilTranscationLogInfo.getThirdTransactionId());
            orderHistoryOutDto.setMoney(brazilTranscationLogInfo.getOperateAmount());
            orderHistoryOutDto.setStatus(brazilTranscationLogInfo.getOperateStatus());
            orderHistoryOutDto.setCard(brazilTranscationLogInfo.getTargetSourceBankAccountNum().substring(0, 4) + "****");
            orderHistoryOutDto.setTrue_money(brazilTranscationLogInfo.getOperateRealAmount());
        }
        return orderHistoryOutDto;
    }

    @Override
    public void getWithdrawalOrder(OrderHistoryInDto orderHistoryInDto) {
        brazilTranscationLogInfoMapper.withdrawalOrder(orderHistoryInDto.getId());
    }

    @Override
    public List<TotalDepositParamDto> getGiftParamsType22() {
        BrazilGameCarouseInfo data = gameCarouseInfoMapper.selectOne(
                new LambdaQueryWrapper<BrazilGameCarouseInfo>()
                        .eq(BrazilGameCarouseInfo::getAgentId, ThreadLocalUserData.getAgent().getSiteId())
                        .eq(BrazilGameCarouseInfo::getActivityType, BaseConstants.CAROUSE_TYPE_TOTAL_DEPOSIT)
                        .eq(BrazilGameCarouseInfo::getAvailable, true)
                        .last("limit 1")
        );
        if (data != null && org.apache.commons.lang3.StringUtils.isBlank(data.getParams())) {
            return new ArrayList<>();
        }
        List<TotalDepositParamDto> list = JSONArray.parseArray(data.getParams(), TotalDepositParamDto.class);
        try {
            PlayerRedisEntity player = ThreadLocalUserData.getUser();
            list.forEach(item -> {
                if (player.getPlayerInfo().getTotalin().compareTo(item.getAccumulatedAmount()) > -1) {
                    item.setRewardStatus(1);
                    //查询奖励是否已领取
                    Integer count = welfareDeliveryLogsMapper.queryClickRewardCount(player.getPlayerId(), BaseConstants.CAROUSE_TYPE_TOTAL_DEPOSIT, item.getAccumulatedAmount());
                    if (count >= 1) {
                        item.setRewardStatus(2);
                    }
                } else {
                    item.setRewardStatus(0);
                }
                item.setId(data.getId());
            });

        } catch (ServiceBaseException e) {
            log.error(e.getMessage(), e);

        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new ServiceBaseException("Unknow error!");
        }
        return list;
    }

    @Override
    @Transactional
    public void clickTotalDepositReward(Integer index) {
        //获取玩家
        PlayerRedisEntity playerRedisEntity = ThreadLocalUserData.getUser();
        Boolean isLock = false;
        // 缓存锁
        String taskExecuteCacheKey = "FB:PROCESS:clickTotalDepositReward:" + playerRedisEntity.getPlayerId();
        String taskExecuteCacheVal = "Locking...";
        try {
            // redis加锁-5分钟
            isLock = redisUtil.tryLock(taskExecuteCacheKey, taskExecuteCacheVal, 60 * 5);
            if (!isLock) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1043);
            }
            List<TotalDepositParamDto> rewards = getGiftParamsType22();
            TotalDepositParamDto reward = rewards.get(index);
            if (reward.getRewardStatus() == 1) {
                //设置订单id
                String txid = MD5Util.MD5Encode(playerRedisEntity.getPlayerId() + "clickTotalDepositReward" + new Date().getTime(), "utf8");
                //发送对应奖励
                OpPlayerBalanceInDto opPlayerBalanceInDto = new OpPlayerBalanceInDto();
                opPlayerBalanceInDto.setTransactionId(txid);
                opPlayerBalanceInDto.setPlayerId(playerRedisEntity.getPlayerId());
                opPlayerBalanceInDto.setAgentId(playerRedisEntity.getAgentId());
                opPlayerBalanceInDto.setOpAmount(reward.getRewardMoney());
                opPlayerBalanceInDto.setOperateType(BaseConstants.CAROUSE_TYPE_TOTAL_DEPOSIT);
                opPlayerBalanceInDto.setOperateSource(String.format("累充 %s 奖励", reward.getAccumulatedAmount().setScale(0, BigDecimal.ROUND_HALF_UP)));
                opPlayerBalanceInDto.setCarouseId(reward.getId());
                opPlayerBalanceInDto.setCarouseType(BaseConstants.CAROUSE_TYPE_TOTAL_DEPOSIT);
                opPlayerBalanceInDto.setRewardLevel(reward.getAccumulatedAmount().intValue());
                opPlayerBalanceInDto.setClickIp(ThreadLocalUserData.getUserIp());
                opPlayerBalanceInDto.setDepositAmount(playerRedisEntity.getPlayerInfo().getTotalin());
                playerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
                //打码任务
                if (reward.getBetAmountLimit() != null && reward.getBetAmountLimit().compareTo(BigDecimal.ZERO) == 1) {
                    //增加打码
                    verificationOfWithdrawalLogService.upVerificationOfWithdrawal(
                            playerRedisEntity.getAgentId(),
                            playerRedisEntity.getPlayerId(),
                            reward.getAccumulatedAmount(),
                            reward.getRewardMoney(),
                            BigDecimal.ZERO,
                            reward.getBetAmountLimit(),
                            BaseConstants.CAROUSE_TYPE_TOTAL_DEPOSIT,
                            false);
                }
            }

        } catch (ServiceBaseException e) {
            log.error(e.getMessage(), e);
            throw new ServiceBaseException("Unknow error!");
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new ServiceBaseException("Unknow error!");
        } finally {
            //解锁
            if (isLock) {
                redisUtil.unlock(taskExecuteCacheKey, taskExecuteCacheVal);
            }
        }
    }


    private String getGameUrl(GameInfoDto dto) throws UnknownHostException {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        JSONObject reqDto = new JSONObject();
        String url = "";
        if (dto.getGame_type().equals(2)) {
            url = brGameBaseUrl2 + "/yllwin/getGameLink";
            reqDto.put("platform", dto.getName());
        } else if (dto.getGame_type().equals(3)) {
            url = brGameBaseUrl2 + "/pg/getGameLink";
        } else if (dto.getGame_type().equals(4)) {
            url = brGameBaseUrl2 + "/pp/getGameLink";
        } else {
            url = brGameBaseUrl + "/br/getGameLink";
        }
        reqDto.put("gameId", dto.getGame_code());
        if (!ThreadLocalUserData.getUserIp().equals("0:0:0:0:0:0:0:1")) {
            reqDto.put("ip", ThreadLocalUserData.getUserIp());
        } else {
            reqDto.put("ip", InetAddress.getLocalHost().getHostAddress());
        }
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add(StaticConstant.X_ACCESS_TOKEN, player.getToken());
        //添加
        HttpEntity entity = new HttpEntity(InternalApiUtil.getParam(reqDto), httpHeaders);
        ResponseEntity<JSONObject> response = restTemplate.postForEntity(url, entity, JSONObject.class);
        JSONObject result = response.getBody();
        if (!result.getBoolean("success")) {
            throw new ServiceException(result.getString("message"));
        }
        if (StringUtils.isEmpty(result.getString("result"))) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1108);
        }
        return result.getString("result");
    }

    private String getGameUrl(GameInfoEntity gameInfoEntity, String device,String lang) {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        JSONObject reqDto = new JSONObject();
        reqDto.put("portfolio", gameInfoEntity.getProductType());
        reqDto.put("brandId", gameInfoEntity.getGameBrand());
        reqDto.put("gameId", gameInfoEntity.getGameId());
        reqDto.put("lang", lang);
        reqDto.put("device", device);
        String url = brGameBaseUrl3 + "/win_api/getGameUrl";
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add(StaticConstant.X_ACCESS_TOKEN, player.getToken());
        //添加
        HttpEntity entity = new HttpEntity(InternalApiUtil.getParam(reqDto), httpHeaders);
        ResponseEntity<JSONObject> response = restTemplateOfServe.postForEntity(url, entity, JSONObject.class);
        JSONObject result = response.getBody();
        if (!result.getBoolean("success")) {
            throw new ServiceException(result.getString("message"));
        }
        if (StringUtils.isEmpty(result.getString("result"))) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1108);
        }
        log.info("游戏链接--------{}", result.getString("result"));
        return result.getString("result");
    }

}
