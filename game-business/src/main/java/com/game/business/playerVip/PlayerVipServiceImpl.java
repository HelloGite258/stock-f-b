package com.game.business.playerVip;

import com.YLZ.game.constants.BaseConstants;
import com.YLZ.game.constants.CacheConstant;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.system.dto.BrazilPlayerVipInfoDto;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerVipInfo;
import org.jeecg.modules.system.mapper.brazil.*;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

@Service
public class PlayerVipServiceImpl implements PlayerVipService {

    @Resource
    private BrazilPlayerVipInfoMapper brazilPlayerVipInfoMapper;

    @Resource
    private BrazilPlayerInfoMapper brazilPlayerInfoMapper;

    @Resource
    private BrazilPlayerWalletInfoService brazilPlayerWalletInfoService;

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
                OpPlayerBalanceInDto opPlayerBalanceInDto = new OpPlayerBalanceInDto();
                BigDecimal rewardAmount = brazilPlayerVipInfoDto.getRewardAmount();
                if (rewardAmount == null) {
                    rewardAmount = new BigDecimal(0);
                }
                opPlayerBalanceInDto.setAgentId(player.getAgentId());
                opPlayerBalanceInDto.setPlayerId(player.getId());
                opPlayerBalanceInDto.setOpAmount(rewardAmount);
                opPlayerBalanceInDto.setOperateType(BaseConstants.WALLET_LOG_VIP_UPGRADE_BONUS);
                opPlayerBalanceInDto.setOperator("VIP Gift Money");
                opPlayerBalanceInDto.setOperateSource("LV." + brazilPlayerVipInfoDto.getVipLevel() + "VIP upgrade bonus");
                opPlayerBalanceInDto.setOperateType(BaseConstants.CAROUSE_TYPE_UPGRADE);
                opPlayerBalanceInDto.setRewardLevel(brazilPlayerVipInfoDto.getVipLevel());
                player.setStatus(brazilPlayerVipInfoDto.getVipLevel());
                brazilPlayerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
            }
        }
        //修改VIP等级
        if (status != null && player.getStatus() != null && status < player.getStatus()) {
            brazilPlayerInfoMapper.updateById(player);
        }
    }

}
