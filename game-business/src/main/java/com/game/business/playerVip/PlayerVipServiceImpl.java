package com.game.business.playerVip;

import com.game.business.referral.ChangePlayerInfoService;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerVipInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilCoinChangeLogMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerVipInfoMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PlayerVipServiceImpl implements PlayerVipService {
    @Resource
    private BrazilPlayerVipInfoMapper brazilPlayerVipInfoMapper;

    @Resource
    private BrazilCoinChangeLogMapper brazilCoinChangeLogMapper;

    @Resource
    private ChangePlayerInfoService changePlayerInfoService;

    @Override
    public Map playerVipLevel(HttpServletRequest request) {
        Map map = new HashMap();
        BrazilPlayerInfo brazilPlayerInfo = changePlayerInfoService.playerInfoByInfo(request);
        //获取代理VIP等级信息
        List<BrazilPlayerVipInfo> brazilPlayerVipInfoList = brazilPlayerVipInfoMapper.queryBankGroupSelectList(brazilPlayerInfo.getAgentId());

        //获取当前玩家存款总金额
        BigDecimal operateAmountMoney;
        Long operateAmountMoneyLong = brazilCoinChangeLogMapper.recordLog(brazilPlayerInfo.getId(), 6L);
        operateAmountMoney = new BigDecimal(operateAmountMoneyLong);

        //获取当前玩家投注总金额
        BigDecimal bettingRecordMoney;
        Long bettingRecordMoneyLong = brazilCoinChangeLogMapper.recordLog(brazilPlayerInfo.getId(), 3L);
        bettingRecordMoney = new BigDecimal(bettingRecordMoneyLong);
        Boolean percentage = false;
        BigDecimal percentageMoney = new BigDecimal(0);
        //玩家等级
        Integer vipLevel = 0;
        if (!brazilPlayerVipInfoList.isEmpty()) {
            for (int i = 0; i < brazilPlayerVipInfoList.size(); i++) {
                BrazilPlayerVipInfo brazilPlayerVipInfo = brazilPlayerVipInfoList.get(i);
                Integer operateAmountMoneyResult = operateAmountMoney.compareTo(brazilPlayerVipInfo.getLevelUpDepositAmount());
                Integer bettingRecordMoneyResult = bettingRecordMoney.compareTo(brazilPlayerVipInfo.getLevelUpWaterAmount());
                if (percentage) {
                    percentage = false;
                    percentageMoney = operateAmountMoney.divide(brazilPlayerVipInfo.getLevelUpDepositAmount());
                    map.put("levelUpWaterAmount", brazilPlayerVipInfo.getLevelUpWaterAmount());
                    map.put("rewardAmount", brazilPlayerVipInfo.getRewardAmount());
                    break;
                }
                if (operateAmountMoneyResult >= 0 && bettingRecordMoneyResult >= 0) {
                    vipLevel = brazilPlayerVipInfo.getVipLevel();
                    percentage = true;
                }
            }
        }

        map.put("percentageMoney", percentageMoney);
        map.put("vipLevel", vipLevel);
        map.put("bettingRecordMoney", bettingRecordMoney);
        map.put("operateAmountMoney", operateAmountMoney);
        return map;
    }
}
