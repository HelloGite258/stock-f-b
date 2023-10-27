package com.game.business.referral;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.common.constant.StaticConstant;
import com.game.config.PlayerRedisEntity;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.RedisUtil;
import com.game.utils.StringUtils;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerReferralInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerInfoMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerReferralInfoMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class ChangePlayerInfoServiceImpl implements ChangePlayerInfoService {

    @Resource
    private BrazilPlayerReferralInfoMapper brazilPlayerReferralInfoMapper;

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private BrazilPlayerInfoMapper brazilPlayerInfoMapper;


    @Override
    public Map changePlayerInfoCount(HttpServletRequest request) {
        Map map = new HashMap();
        BrazilPlayerInfo brazilPlayerInfo = this.playerInfoBy(request);
        //获取邀请玩家数量
        LambdaQueryWrapper<BrazilPlayerReferralInfo> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(BrazilPlayerReferralInfo::getParentPlayerId,
                brazilPlayerInfo.getId());
        Long changePlayerInfoCount = brazilPlayerReferralInfoMapper.selectCount(lambdaQueryWrapper);

        //获取有效邀请玩家数量
        Long effectivePlayerCount = this.effectiveNumberOfPlayers(brazilPlayerInfo.getId());

        map.put("changePlayerInfoCount", changePlayerInfoCount);
        map.put("effectivePlayerCount", effectivePlayerCount);
        return map;
    }

    @Override
    public Map effectiveBetting(HttpServletRequest request, Long searchDay) {
        Map map = new HashMap();
        BrazilPlayerInfo brazilPlayerInfo = this.playerInfoBy(request);
        //获取好友有效投注
        BigDecimal operateAmountMoney;
        //获取累计返利
        BigDecimal accumulatedRebateMoney = new BigDecimal(0);
        Map<String, Date> dateMap = this.timeQuery(searchDay);
        Long operateAmountMoneyLong = brazilPlayerReferralInfoMapper.transcationLogInfoCount(brazilPlayerInfo.getId(), dateMap.get("startTime"), dateMap.get("endTime"));
        operateAmountMoney = new BigDecimal(operateAmountMoneyLong);
        map.put("operateAmountMoney", operateAmountMoney);
        map.put("accumulatedRebateMoney", accumulatedRebateMoney);
        return map;
    }

    @Override
    public BrazilPlayerInfo playerInfoByInfo(HttpServletRequest request) {
        return this.playerInfoBy(request);
    }

    @Override
    public Long effectivePlayer(Long id) {
        return this.effectiveNumberOfPlayers(id);
    }

    /**
     * 获取登录用户
     *
     * @param request
     * @return
     */
    private BrazilPlayerInfo playerInfoBy(HttpServletRequest request) {
        String token = request.getHeader("X-T");
        if (StringUtils.isEmpty(token)) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR4011);
        }
        String s = (String) redisUtil.get(StaticConstant.PREFIX_USER_TOKEN + token);
        if (StringUtils.isEmpty(s)) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR4012);
        }
        //获取登录用户
        PlayerRedisEntity playerRedisEntity = JSONObject.parseObject(s, PlayerRedisEntity.class);
        BrazilPlayerInfo brazilPlayerInfo = brazilPlayerInfoMapper.queryByVcustId(playerRedisEntity.getVCustId());
        return brazilPlayerInfo;
    }

    private Map<String, Date> timeQuery(Long searchDay) {
        Map<String, Date> map = new HashMap<>();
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

    private Long effectiveNumberOfPlayers(Long id){
        Long effectivePlayerCount = brazilPlayerReferralInfoMapper.transcationLogInfoCount(id);
        return effectivePlayerCount;
    }
}
