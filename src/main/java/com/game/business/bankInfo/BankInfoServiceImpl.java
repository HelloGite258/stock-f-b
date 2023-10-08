package com.game.business.bankInfo;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.business.player.dto.PlayerRedisEntity;
import com.game.config.ThreadLocalUserData;
import org.jeecg.modules.system.brazil.area.entity.AgentInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerAttachBankInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerAttachBankInfoMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class BankInfoServiceImpl implements BankInfoService {

    @Resource
    BrazilPlayerAttachBankInfoMapper playerAttachBankInfoMapper;

    @Override
    public List<BrazilPlayerAttachBankInfo> getBankInfoList() {
        AgentInfo agent = ThreadLocalUserData.getAgent();
        PlayerRedisEntity user = ThreadLocalUserData.getUser();
        return playerAttachBankInfoMapper.selectList(new LambdaQueryWrapper<BrazilPlayerAttachBankInfo>()
                .eq(BrazilPlayerAttachBankInfo::getAgentId, agent.getId())
                .eq(BrazilPlayerAttachBankInfo::getPlayerId, user.getPlayerId()));
    }
}
