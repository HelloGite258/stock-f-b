package com.game.brazil.deduct;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.system.entity.brazil.BrazilDepositCommissionConfig;
import org.jeecg.modules.system.mapper.brazil.BrazilDepositCommissionConfigMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Slf4j
@Service
public class DepositCommissionConfigServiceImpl implements DepositCommissionConfigService {
    @Resource
    BrazilDepositCommissionConfigMapper brazilDepositCommissionConfigMapper;

    @Override
    public void depositCommissionConfig(Long parentId, Long playerId) {
        //查询上级充值分成配置
        BrazilDepositCommissionConfig brazilDepositCommissionConfig = brazilDepositCommissionConfigMapper.selectOne(
                new LambdaQueryWrapper<BrazilDepositCommissionConfig>()
                        .eq(BrazilDepositCommissionConfig::getPlayerId, parentId)
        );
        if (brazilDepositCommissionConfig != null) {
            if (brazilDepositCommissionConfig.getSyncAllPlayer()) {
                BrazilDepositCommissionConfig newconfig = new BrazilDepositCommissionConfig();
                BeanUtils.copyProperties(brazilDepositCommissionConfig, newconfig);
                newconfig.setPlayerId(playerId);
                newconfig.setId(null);
                brazilDepositCommissionConfigMapper.insert(newconfig);
            } else if (StringUtils.isNotBlank(brazilDepositCommissionConfig.getCommissionConfig())) {
                try {
                    BrazilDepositCommissionConfig data = JSON.parseObject(brazilDepositCommissionConfig.getCommissionConfig(), BrazilDepositCommissionConfig.class);
                    if (data.getSyncAllPlayer() != null && data.getLevel() != null && data.getSyncAllPlayer() && (data.getLevel() > 0 || data.getLevel().equals(-1))) {
                        data.setId(null);
                        data.setPlayerId(playerId);
                        if (data.getLevel().equals(-1)) {
                            data.setCommissionConfig(JSON.toJSONString(data));
                        } else if ((data.getLevel() - 1) > 0) {
                            data.setLevel(data.getLevel() - 1);
                            data.setCommissionConfig(JSON.toJSONString(data));
                        }
                        data.setSyncAllPlayer(false);
                        brazilDepositCommissionConfigMapper.insert(data);
                    }
                } catch (Exception e) {
                    log.error("充值分成配置异常------{}", e.getMessage());
                }
            }
        }
    }
}
