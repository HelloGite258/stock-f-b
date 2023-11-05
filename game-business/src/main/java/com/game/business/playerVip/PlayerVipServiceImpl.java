package com.game.business.playerVip;

import com.YLZ.game.constants.BaseConstants;
import com.YLZ.game.constants.CacheConstant;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.jeecg.modules.system.dto.BrazilPlayerVipInfoDto;
import org.jeecg.modules.system.entity.brazil.BrazilCoinChangeLog;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerVipInfo;
import org.jeecg.modules.system.entity.brazil.BrazilWelfareDeliveryLogsEntity;
import org.jeecg.modules.system.mapper.brazil.*;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Service
public class PlayerVipServiceImpl implements PlayerVipService {

    @Resource
    private BrazilPlayerVipInfoMapper brazilPlayerVipInfoMapper;

    @Resource
    private BrazilPlayerInfoMapper brazilPlayerInfoMapper;

    @Resource
    private BrazilWelfareDeliveryLogsMapper brazilWelfareDeliveryLogsMapper;

    @Resource
    private BrazilCoinChangeLogMapper brazilCoinChangeLogMapper;

    @Resource
    private BrazilPlayerWalletInfoMapper brazilPlayerWalletInfoMapper;

    @Override
    public BrazilPlayerVipInfo queryNextLevelInfo(BrazilPlayerInfo playerInfo) {
        BrazilPlayerVipInfo vipInfo = brazilPlayerVipInfoMapper.selectOne(
                new LambdaQueryWrapper<BrazilPlayerVipInfo>()
                        .eq(BrazilPlayerVipInfo::getVipLevel, playerInfo.getStatus() + 1)
                        .eq(BrazilPlayerVipInfo::getAgentId, playerInfo.getAgentId())
        );
        return vipInfo;
    }

    @Override
    @Cacheable(value = CacheConstant.API_WEB_VIP_CONFIG_CACHE, key = "#agentId", unless = "#result == null or #result.size()==0 ")
    public List<BrazilPlayerVipInfoDto> queryVipList(Long agentId) {
        List<BrazilPlayerVipInfoDto> list = brazilPlayerVipInfoMapper.queryBankGroupSelectList(agentId);
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @Cacheable(value = CacheConstant.API_WEB_VIP_CONFIG_CACHE, key = "#player.agentId", unless = "#result == null or #result.size()==0 ")
    public void getPlayerVipUpgrade(BrazilPlayerInfo player) {
        //获取当前VIP成长值
        BigDecimal growthValue = player.getGrowthValue();
        Integer status = player.getStatus();
        List<BrazilPlayerVipInfoDto> list = brazilPlayerVipInfoMapper.queryBankGroupSelectList(player.getAgentId());
        for (BrazilPlayerVipInfoDto brazilPlayerVipInfoDto : list) {
            BigDecimal levelUpDepositAmount = brazilPlayerVipInfoDto.getLevelUpDepositAmount();
            if (null != levelUpDepositAmount && null != growthValue && growthValue.compareTo(levelUpDepositAmount) > -1 && brazilPlayerVipInfoDto.getVipLevel() > status) {
                BigDecimal rewardAmount = brazilPlayerVipInfoDto.getRewardAmount();
                if (rewardAmount == null) {
                    rewardAmount = new BigDecimal(0);
                }
                BigDecimal money = player.getMoney();
                if (money == null) {
                    money = new BigDecimal(0);
                }
                //修改玩家余额
                brazilPlayerWalletInfoMapper.updateMoney(rewardAmount, player.getId());

                //金币领取日志
                BrazilCoinChangeLog brazilCoinChangeLog = new BrazilCoinChangeLog();
                brazilCoinChangeLog.setAgentId(player.getAgentId());
                brazilCoinChangeLog.setPlayerId(player.getId());
                brazilCoinChangeLog.setBalanceAfter(money);
                brazilCoinChangeLog.setBalanceBefore(money.add(rewardAmount));
                brazilCoinChangeLog.setOperateAmount(rewardAmount);
                brazilCoinChangeLog.setOperateType(BaseConstants.WALLET_LOG_VIP_UPGRADE_BONUS);
                brazilCoinChangeLog.setOperator("VIP Gift Money");
                brazilCoinChangeLog.setOperateTime(new Date());
                brazilCoinChangeLog.setOperateDate(new Date());
                brazilCoinChangeLog.setOperateSource("LV." + brazilPlayerVipInfoDto.getVipLevel() + "VIP upgrade bonus");
                brazilCoinChangeLogMapper.insert(brazilCoinChangeLog);

                //福利领取添加
                BrazilWelfareDeliveryLogsEntity brazilWelfareDeliveryLogsEntity = new BrazilWelfareDeliveryLogsEntity();
                brazilWelfareDeliveryLogsEntity.setAgentId(player.getAgentId());
                brazilWelfareDeliveryLogsEntity.setPlayerId(player.getId());
                brazilWelfareDeliveryLogsEntity.setWelfareType(BaseConstants.CAROUSE_TYPE_UPGRADE);
                brazilWelfareDeliveryLogsEntity.setOperateAmount(rewardAmount);
                brazilWelfareDeliveryLogsEntity.setIsClick(true);
                brazilWelfareDeliveryLogsEntity.setClickTime(LocalDateTime.now());
                brazilWelfareDeliveryLogsEntity.setCoinLogId(brazilCoinChangeLog.getId());
                brazilWelfareDeliveryLogsEntity.setStatisticalDate(LocalDateTime.now().toLocalDate());
                brazilWelfareDeliveryLogsEntity.setStatisticalTime(LocalDateTime.now());
                brazilWelfareDeliveryLogsEntity.setRewardLevel(brazilPlayerVipInfoDto.getVipLevel());
                brazilWelfareDeliveryLogsMapper.insert(brazilWelfareDeliveryLogsEntity);

                player.setStatus(brazilPlayerVipInfoDto.getVipLevel());
            }
        }
        //修改VIP等级
        if (status != null && player.getStatus() != null && status < player.getStatus()) {
            brazilPlayerInfoMapper.updateById(player);
        }
    }

}
