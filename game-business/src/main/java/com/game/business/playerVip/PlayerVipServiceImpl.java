package com.game.business.playerVip;

import com.YLZ.game.constants.CacheConstant;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.config.PlayerRedisEntity;
import com.game.config.ThreadLocalUserData;
import org.jeecg.modules.system.dto.BrazilPlayerVipInfoDto;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerVipInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerInfoMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerVipInfoMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

@Service
public class PlayerVipServiceImpl implements PlayerVipService {

    @Resource
    private BrazilPlayerVipInfoMapper brazilPlayerVipInfoMapper;

    @Resource
    private BrazilPlayerInfoMapper brazilPlayerInfoMapper;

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
    public void getPlayerVipUpgrade(Long playerId) {
        PlayerRedisEntity user = ThreadLocalUserData.getUser();
        BrazilPlayerInfo player = user.getPlayerInfo();
        //获取当前VIP成长值
        BigDecimal growthValue = player.getGrowthValue();
        Integer status = player.getStatus();
        List<BrazilPlayerVipInfoDto> list = brazilPlayerVipInfoMapper.queryBankGroupSelectList(user.getAgentId());
        for (BrazilPlayerVipInfoDto brazilPlayerVipInfoDto : list) {
            BigDecimal levelUpDepositAmount = brazilPlayerVipInfoDto.getLevelUpDepositAmount();
            if (null != levelUpDepositAmount && null != growthValue && growthValue.compareTo(levelUpDepositAmount) > -1) {
                player.setStatus(brazilPlayerVipInfoDto.getVipLevel());
            }
        }
        if (status != null && player.getStatus() != null && status < player.getStatus()) {
            brazilPlayerInfoMapper.updateById(player);
        }
    }

}
