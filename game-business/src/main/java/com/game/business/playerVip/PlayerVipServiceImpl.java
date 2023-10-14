package com.game.business.playerVip;

import com.game.business.playerVip.dto.out.PlayerVipInfoOutDto;
import com.game.business.playerVip.dto.out.PlayerVipOutDto;
import com.game.business.referral.ChangePlayerInfoService;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerVipInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilCoinChangeLogMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerVipInfoMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.ArrayList;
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
    public PlayerVipOutDto playerVipLevel(HttpServletRequest request) {
        PlayerVipOutDto playerVipOutDto = new PlayerVipOutDto();
        List<PlayerVipInfoOutDto> playerVipInfoOutDtoList = new ArrayList<>();
        BrazilPlayerInfo brazilPlayerInfo = changePlayerInfoService.playerInfoByInfo(request);
        //获取代理VIP等级信息
        List<BrazilPlayerVipInfo> brazilPlayerVipInfoList = brazilPlayerVipInfoMapper.queryBankGroupSelectList(brazilPlayerInfo.getAgentId());

        //获取当前玩家投注总金额
        BigDecimal bettingRecordMoney;
        //有效玩家数量
        BigDecimal effectivePlayerNum;
        Long bettingRecordMoneyLong = brazilCoinChangeLogMapper.recordLog(brazilPlayerInfo.getId(), 3L);
        bettingRecordMoney = new BigDecimal(bettingRecordMoneyLong);
        Boolean percentage = false;
        BigDecimal percentageMoney = new BigDecimal(0);
        //有效玩家数量
        Long effectivePlayerCount = changePlayerInfoService.effectivePlayer(brazilPlayerInfo.getId());
        effectivePlayerNum = new BigDecimal(effectivePlayerCount);
        //玩家实际成长值
        bettingRecordMoney = bettingRecordMoney.add(effectivePlayerNum);
        //玩家等级
        Integer vipLevel = 0;
        if (!brazilPlayerVipInfoList.isEmpty()) {
            for (int i = 0; i < brazilPlayerVipInfoList.size(); i++) {
                PlayerVipInfoOutDto playerVipInfoOutDto = this.playerVipInfoOutDtoConvert(brazilPlayerVipInfoList.get(i));
                playerVipInfoOutDtoList.add(playerVipInfoOutDto);
                BrazilPlayerVipInfo brazilPlayerVipInfo = brazilPlayerVipInfoList.get(i);
                Integer operateAmountMoneyResult = bettingRecordMoney.compareTo(brazilPlayerVipInfo.getLevelUpDepositAmount());
                if (percentage) {
                    percentage = false;
                    percentageMoney = bettingRecordMoney.divide(brazilPlayerVipInfo.getLevelUpDepositAmount());
                    playerVipOutDto.setLevelUpDepositAmount(brazilPlayerVipInfo.getLevelUpDepositAmount());
                }
                if (operateAmountMoneyResult >= 0) {
                    vipLevel = brazilPlayerVipInfo.getVipLevel();
                    percentage = true;
                }
            }
        }
        playerVipOutDto.setBettingRecordMoney(bettingRecordMoney);
        playerVipOutDto.setPercentageMoney(percentageMoney);
        playerVipOutDto.setVipLevel(vipLevel);
        playerVipOutDto.setPlayerVipInfoOutDtos(playerVipInfoOutDtoList);
        return playerVipOutDto;
    }

    private PlayerVipInfoOutDto playerVipInfoOutDtoConvert(BrazilPlayerVipInfo brazilPlayerVipInfo) {
        PlayerVipInfoOutDto playerVipInfoOutDto = new PlayerVipInfoOutDto();
        playerVipInfoOutDto.setLevelUpDepositAmount(brazilPlayerVipInfo.getLevelUpDepositAmount());
        playerVipInfoOutDto.setLevelUpWaterAmount(brazilPlayerVipInfo.getLevelUpWaterAmount());
        playerVipInfoOutDto.setRewardAmount(brazilPlayerVipInfo.getRewardAmount());
        playerVipInfoOutDto.setVipLevel(brazilPlayerVipInfo.getVipLevel());
        playerVipInfoOutDto.setCommission(brazilPlayerVipInfo.getCommission());
        playerVipInfoOutDto.setBettingRebate(brazilPlayerVipInfo.getBettingRebate());
        return playerVipInfoOutDto;
    }
}
