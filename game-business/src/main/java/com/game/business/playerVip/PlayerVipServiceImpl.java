package com.game.business.playerVip;

import com.YLZ.game.constants.CacheConstant;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.business.playerVip.dto.out.PlayerVipInfoOutDto;
import com.game.business.playerVip.dto.out.PlayerVipOutDto;
import com.game.business.referral.ChangePlayerInfoService;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerVipInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilCoinChangeLogMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerVipInfoMapper;
import org.springframework.cache.annotation.Cacheable;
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
    public BrazilPlayerVipInfo queryNextLevelInfo(BrazilPlayerInfo playerInfo) {
        BrazilPlayerVipInfo vipInfo=brazilPlayerVipInfoMapper.selectOne(
                new LambdaQueryWrapper<BrazilPlayerVipInfo>()
                        .eq(BrazilPlayerVipInfo::getVipLevel,playerInfo.getStatus()+1)
                        .eq(BrazilPlayerVipInfo::getAgentId,playerInfo.getAgentId())
        );
        return vipInfo;
    }

    @Override
    @Cacheable(value = CacheConstant.API_WEB_VIP_CONFIG_CACHE,key="#agentId",unless = "#result == null or #result.size()==0 " )
    public List<BrazilPlayerVipInfo> queryVipList(Long agentId) {
        List<BrazilPlayerVipInfo> list=brazilPlayerVipInfoMapper.queryBankGroupSelectList(agentId);
        return list;
    }

}
