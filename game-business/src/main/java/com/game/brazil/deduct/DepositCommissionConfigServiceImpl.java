package com.game.brazil.deduct;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.jeecg.modules.system.entity.brazil.BrazilDepositCommissionConfig;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerReferralInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilDepositCommissionConfigMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerReferralInfoMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class DepositCommissionConfigServiceImpl implements DepositCommissionConfigService{
    @Resource
    BrazilDepositCommissionConfigMapper brazilDepositCommissionConfigMapper;

    @Override
    public void depositCommissionConfig(Long parentId,Long playerId) {
        //查询上级充值分成配置
        BrazilDepositCommissionConfig brazilDepositCommissionConfig=brazilDepositCommissionConfigMapper.selectOne(
                new LambdaQueryWrapper<BrazilDepositCommissionConfig>()
                        .eq(BrazilDepositCommissionConfig::getPlayerId,parentId)
        );
        if(brazilDepositCommissionConfig!=null&&brazilDepositCommissionConfig.getSyncAllPlayer()){
            BrazilDepositCommissionConfig newconfig=new BrazilDepositCommissionConfig();
            BeanUtils.copyProperties(brazilDepositCommissionConfig,newconfig);
            newconfig.setPlayerId(playerId);
            newconfig.setId(null);
            brazilDepositCommissionConfigMapper.insert(newconfig);
        }
    }
}
