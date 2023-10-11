package com.game.business.referral;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.business.player.dto.PlayerRedisEntity;
import com.game.common.constant.StaticConstant;
import com.game.err.NoLoginException;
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
        Long effectivePlayerCount = brazilPlayerReferralInfoMapper.transcationLogInfoCount(brazilPlayerInfo.getId());

        map.put("changePlayerInfoCount", changePlayerInfoCount);
        map.put("effectivePlayerCount", effectivePlayerCount);
        return map;
    }

    @Override
    public Map effectiveBetting(HttpServletRequest request, String year, String month) {
        Map map = new HashMap();
        BrazilPlayerInfo brazilPlayerInfo = this.playerInfoBy(request);
        //获取好友有效投注
        BigDecimal operateAmountMoney = new BigDecimal(brazilPlayerReferralInfoMapper.transcationLogInfoCount(brazilPlayerInfo.getId(), year, month));
        //获取累计返利
        BigDecimal accumulatedRebateMoney = new BigDecimal(0);
        map.put("operateAmountMoney", operateAmountMoney);
        map.put("accumulatedRebateMoney", accumulatedRebateMoney);
        return map;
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
            throw new NoLoginException("Not Login!");
        }
        String s = (String) redisUtil.get(StaticConstant.PREFIX_USER_TOKEN + token);
        if (StringUtils.isEmpty(s)) {
            throw new NoLoginException("Login expires!");
        }
        //获取登录用户
        PlayerRedisEntity playerRedisEntity = JSONObject.parseObject(s, PlayerRedisEntity.class);
        BrazilPlayerInfo brazilPlayerInfo = brazilPlayerInfoMapper.queryByVcustId(playerRedisEntity.getVCustId());
        return brazilPlayerInfo;
    }

}
