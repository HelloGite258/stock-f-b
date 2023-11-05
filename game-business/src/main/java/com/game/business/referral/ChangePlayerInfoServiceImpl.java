package com.game.business.referral;

import com.YLZ.game.constants.BaseConstants;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.business.carouse.mapper.GameCarouseInfoMapper;
import com.game.business.referral.dto.ChangePlayerInfoOutDto;
import com.game.business.referral.dto.ChangePlayerOutDto;
import com.game.business.referral.dto.InviteParamConfigDto;
import com.game.business.referral.mapper.ChangePlayerInfoMapper;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
import com.game.business.welfareDeliveryLogs.mapper.WelfareDeliveryLogsMapper;
import com.game.config.PlayerRedisEntity;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.MD5Util;
import com.game.utils.RedisUtil;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.system.dto.InvitationReportOutDto;
import org.jeecg.modules.system.entity.brazil.BrazilGameCarouseInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerReferralInfo;
import org.jeecg.modules.system.entity.brazil.BrazilWelfareDeliveryLogsEntity;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerInfoMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerReferralInfoMapper;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;

@Service
public class ChangePlayerInfoServiceImpl implements ChangePlayerInfoService {

    @Resource
    private BrazilPlayerReferralInfoMapper brazilPlayerReferralInfoMapper;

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

    @Override
    public ChangePlayerOutDto changePlayerInfoCount() {
        ChangePlayerOutDto outDto;
        try {
            PlayerRedisEntity playerRedisEntity = ThreadLocalUserData.getUser();
            //查询缓存中是否存在
            String cacheKey = "FB:INVITE:ChangePlayerInfoCount:" + playerRedisEntity.getPlayerId();
            if (redisUtil.hasKey(cacheKey)) {
                return JSONObject.parseObject((String) redisUtil.get(cacheKey), ChangePlayerOutDto.class);
            }
            //不存在查询数据库
            outDto = changePlayerInfoMapper.queryChangePlayerInfoCount(playerRedisEntity.getPlayerId(), BaseConstants.CAROUSE_TYPE_INVITE);
            //缓存一个小时
            redisUtil.set(cacheKey, JSONObject.toJSONString(outDto), 3600);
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
    public List<InviteParamConfigDto> queryInviteCarouseConfigList() {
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
        JSONArray paramList = parmList.get(0).getJSONArray("paramList");
        Long count;
        List<BrazilWelfareDeliveryLogsEntity> welfareList;
        //获取领取奖励历史
        List<InviteParamConfigDto> dataList = new ArrayList<>();
        for (int i = 0; i < paramList.size(); i++) {
            JSONObject jsonObject = paramList.getJSONObject(i);
            InviteParamConfigDto dto = new InviteParamConfigDto();
            dto.setInviteNum(jsonObject.getInteger("inviteNum"));
            dto.setRewardMoney(jsonObject.getBigDecimal("rewardMoney"));
            dto.setRewardStatus(0);
            dataList.add(dto);
        }
        try {
            PlayerRedisEntity player = ThreadLocalUserData.getUser();
            //查询缓存中是否存在
            String cacheKey = "FB:INVITE:queryInviteCarouseConfigList:" + player.getPlayerId();
            if (redisUtil.hasKey(cacheKey)) {
                JSONArray array = JSONObject.parseArray((String) redisUtil.get(cacheKey));
                return array.toJavaList(InviteParamConfigDto.class);
            }
            //获取该玩家的领取记录
            welfareList = welfareDeliveryLogsMapper.queryInviteWelfareList(player.getPlayerId(), BaseConstants.CAROUSE_TYPE_INVITE);
            //总计邀请玩家-达成该活动目标的玩家数
            count = brazilPlayerReferralInfoMapper.selectCount(
                    new LambdaQueryWrapper<BrazilPlayerReferralInfo>()
                            .eq(BrazilPlayerReferralInfo::getParentPlayerId, player.getPlayerId())
                            .eq(BrazilPlayerReferralInfo::getAvailFlag, true)
                            .eq(BrazilPlayerReferralInfo::getDeductStatus, false)
                            .eq(BrazilPlayerReferralInfo::getIsJoinInviteNum, true)
            );
            Long finalCount = count;
            dataList.forEach(dto -> {
                //判断该等级奖励的状态
                int rewardStatus = finalCount >= dto.getInviteNum() ? 1 : 0;
                for (BrazilWelfareDeliveryLogsEntity welfare : welfareList) {
                    Integer level = welfare.getRewardLevel();
                    if (Objects.equals(level, dto.getInviteNum())) {
                        rewardStatus = 2;
                        break;
                    }
                }
                dto.setRewardStatus(rewardStatus);
            });
            //缓存一个小时
            redisUtil.set(cacheKey, JSONObject.toJSONString(dataList), 3600);
        } catch (Exception e) {
            //
        }

        return dataList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void getInviteCarouseReward(Integer inviteLevel) {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        //判断是否邀请总人数是否达标
        Integer invitePlayerValidCount = changePlayerInfoMapper.invitePlayerValidCount(player.getPlayerId());
        if (inviteLevel > invitePlayerValidCount) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1072);
        }
        //判断该目标是否存在奖励
        BrazilGameCarouseInfo info = gameCarouseInfoMapper.selectOne(
                new LambdaQueryWrapper<BrazilGameCarouseInfo>()
                        .eq(BrazilGameCarouseInfo::getAgentId, player.getAgentId())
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
        JSONArray paramList = parmList.get(0).getJSONArray("paramList");
        for (int i = 0; i < paramList.size(); i++) {
            JSONObject jsonObject = paramList.getJSONObject(i);
            Integer inviteNum = jsonObject.getInteger("inviteNum");
            //奖励金额
            BigDecimal rewardMoney = jsonObject.getBigDecimal("rewardMoney");
            if (Objects.equals(inviteNum, inviteLevel)) {
                //判断是否已领取
                if (changePlayerInfoMapper.isClickReward(player.getPlayerId(), BaseConstants.CAROUSE_TYPE_INVITE, inviteNum) > 0) {
                    throw new ServiceBaseException(ServiceErrorCode.ERROR1031);
                }
                //发送对应奖励
                OpPlayerBalanceInDto dto = new OpPlayerBalanceInDto();
                //设置订单id
                String txid = MD5Util.MD5Encode(player.getPlayerId() + ":" + new Date().getTime(), "utf8");
                dto.setTransactionId(txid);
                dto.setPlayerId(player.getPlayerId());
                dto.setAgentId(player.getAgentId());
                dto.setOpAmount(rewardMoney);
                dto.setOperateType(BaseConstants.WALLET_LOG_INVITE_NUM_REWARD);
                dto.setOperateSource("INVITE NUM REWARD");
                dto.setCarouseId(info.getId());
                dto.setCarouseType(BaseConstants.CAROUSE_TYPE_INVITE);
                dto.setRewardLevel(inviteNum);
                brazilPlayerWalletInfoService.opPlayerBalance(dto);
                return;
            }
        }
        //奖励不存在
        throw new ServiceBaseException(ServiceErrorCode.ERROR1030);
    }

    private Map<String, Date> timeQuery(Long searchDay) {
        Map<String, Date> map = new HashMap<>(0);
        Calendar calendarStartTime = Calendar.getInstance();
        calendarStartTime.set(Calendar.HOUR_OF_DAY, 0);
        calendarStartTime.set(Calendar.MINUTE, 0);
        calendarStartTime.set(Calendar.SECOND, 0);
        calendarStartTime.set(Calendar.MILLISECOND, 0);

        Calendar calendarEndTime = Calendar.getInstance();
        calendarEndTime.set(Calendar.HOUR_OF_DAY, 23);
        calendarEndTime.set(Calendar.MINUTE, 59);
        calendarEndTime.set(Calendar.SECOND, 59);
        calendarEndTime.set(Calendar.MILLISECOND, 999);
        Date startTime;
        Date endTime;
        if (searchDay == 2L) {
            //获取本周时间
            calendarStartTime.set(Calendar.DAY_OF_WEEK, calendarStartTime.getActualMinimum(Calendar.DAY_OF_WEEK));
            startTime = calendarStartTime.getTime();
            map.put("startTime", startTime);

            calendarEndTime.set(Calendar.DAY_OF_WEEK, calendarEndTime.getActualMaximum(Calendar.DAY_OF_WEEK));
            endTime = calendarEndTime.getTime();
            map.put("endTime", endTime);
        } else if (searchDay == 3L) {
            //获取当月时间
            calendarStartTime.set(Calendar.DAY_OF_MONTH, 1);
            startTime = calendarStartTime.getTime();
            map.put("startTime", startTime);

            calendarEndTime.add(Calendar.DAY_OF_MONTH, -1);
            endTime = calendarEndTime.getTime();
            map.put("endTime", endTime);
        } else if (searchDay == 4L) {
            //获取上月时间
            calendarStartTime.add(Calendar.MONTH, -1);
            calendarStartTime.set(Calendar.DAY_OF_MONTH, 1);
            startTime = calendarStartTime.getTime();
            map.put("startTime", startTime);

            int month = calendarEndTime.get(Calendar.MONTH);
            calendarEndTime.set(Calendar.MONTH, month - 1);
            calendarEndTime.set(Calendar.DAY_OF_MONTH, calendarEndTime.getActualMaximum(Calendar.DAY_OF_MONTH));
            endTime = calendarEndTime.getTime();
            map.put("endTime", endTime);
        } else {
            //获取当天时间
            startTime = calendarStartTime.getTime();
            endTime = calendarEndTime.getTime();
            map.put("startTime", startTime);
            map.put("endTime", endTime);
        }
        return map;
    }

}
