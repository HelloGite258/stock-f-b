package com.game.business.playerVip;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
    public BrazilPlayerVipInfo queryNextLevelInfo(BrazilPlayerInfo playerInfo) {
        BrazilPlayerVipInfo vipInfo=brazilPlayerVipInfoMapper.selectOne(
                new LambdaQueryWrapper<BrazilPlayerVipInfo>()
                        .eq(BrazilPlayerVipInfo::getVipLevel,playerInfo.getStatus()+1)
                        .eq(BrazilPlayerVipInfo::getAgentId,playerInfo.getAgentId())
        );
        return vipInfo;
    }

}
