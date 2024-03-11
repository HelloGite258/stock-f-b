package com.game.business.playerVip;

import com.YLZ.game.constants.BaseConstants;
import com.YLZ.game.constants.CacheConstant;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.business.verificationOfWithdrawalLog.service.VerificationOfWithdrawalLogService;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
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

    @Resource
    private VerificationOfWithdrawalLogService verificationOfWithdrawalLogService;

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
        return brazilPlayerVipInfoMapper.queryBankGroupSelectList(agentId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void getPlayerVipUpgrade(BrazilPlayerInfo player) {
        //获取当前VIP成长值
        BigDecimal growthValue = player.getGrowthValue();
        //当前玩家VIP等级
        Integer status = player.getStatus();
        //VIP等级配置信息
        List<BrazilPlayerVipInfo> list = brazilPlayerVipInfoMapper.queryPlayerVipList(player.getAgentId());
        if (list == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
        }
        for (BrazilPlayerVipInfo brazilPlayerVipInfoDto : list) {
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
                opPlayerBalanceInDto.setCarouseId(brazilPlayerVipInfoDto.getId());
                opPlayerBalanceInDto.setOperateSource("LV." + brazilPlayerVipInfoDto.getVipLevel() + " VIP upgrade bonus");
                opPlayerBalanceInDto.setRewardLevel(brazilPlayerVipInfoDto.getVipLevel());
                opPlayerBalanceInDto.setClickIp(ThreadLocalUserData.getUserIp());
                opPlayerBalanceInDto.setCarouseType(BaseConstants.CAROUSE_TYPE_UPGRADE);
                opPlayerBalanceInDto.setTransactionId("vip" + System.currentTimeMillis() + "upgrade" + player.getId() + brazilPlayerVipInfoDto.getVipLevel());
                player.setStatus(brazilPlayerVipInfoDto.getVipLevel());
                //金币 福利日志 修改余额
                brazilPlayerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
                if (brazilPlayerVipInfoDto.getRate().compareTo(BigDecimal.ZERO) > 0) {
                    //增加打码
                    verificationOfWithdrawalLogService.upVerificationOfWithdrawal(
                            player.getAgentId(),
                            player.getId(),
                            rewardAmount,
                            BigDecimal.ZERO,
                            brazilPlayerVipInfoDto.getRate(),
                            BaseConstants.CAROUSE_TYPE_UPGRADE,
                            false);
                }
            }
        }
        //修改VIP等级
        if (status != null && player.getStatus() != null && status < player.getStatus()) {
            brazilPlayerInfoMapper.updateById(player);
        }
    }

}
