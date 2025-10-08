package com.game.brazil.deduct;

import com.YLZ.game.constants.BaseConstants;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.system.entity.brazil.BrazilDeductConfig;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerReferralInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilDeductConfigMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerInfoMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerReferralInfoMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Random;

@Slf4j
@Service
public class DeductConfigServiceImpl implements DeductConfigService {
    @Resource
    BrazilDeductConfigMapper brazilDeductConfigMapper;
    @Resource
    BrazilPlayerInfoMapper brazilPlayerInfoMapper;
    @Resource
    BrazilPlayerReferralInfoMapper brazilPlayerReferralInfoMapper;

    @Override
    public Boolean processDeductConfigByRegister(Long agentId, Long agentWorkerId, Long playerId) {
        //掉绑配置查询--先查玩家的
        BrazilDeductConfig playerDeductConfig = brazilDeductConfigMapper.selectOne(
                new LambdaQueryWrapper<BrazilDeductConfig>()
                        .eq(BrazilDeductConfig::getAgentId, agentId)
                        .eq(BrazilDeductConfig::getPlayerId, playerId)
        );
        Integer modelType = 0;
        Integer registerConfig = 0;
        Integer registerNum = 0;
        Integer registerDeduction = 0;
        if (playerDeductConfig != null && playerDeductConfig.getModelType() != 0 && playerDeductConfig.getRegisterConfig() != 0) {
            modelType = 2;
            registerConfig = playerDeductConfig.getRegisterConfig();
            registerNum = playerDeductConfig.getRegisterNum();
            registerDeduction = playerDeductConfig.getRegisterDeduction();
        } else if (agentWorkerId != null) {
            //先查询业务员的
            BrazilDeductConfig agentWorkerDeductConfig = brazilDeductConfigMapper.selectOne(
                    new LambdaQueryWrapper<BrazilDeductConfig>()
                            .eq(BrazilDeductConfig::getAgentId, agentId)
                            .eq(BrazilDeductConfig::getAgentWorkerId, agentWorkerId)
                            .isNull(BrazilDeductConfig::getPlayerId));
            if (agentWorkerDeductConfig != null && agentWorkerDeductConfig.getModelType() != 0 && agentWorkerDeductConfig.getRegisterConfig() != 0) {
                modelType = 2;
                registerConfig = agentWorkerDeductConfig.getRegisterConfig();
                registerNum = agentWorkerDeductConfig.getRegisterNum();
                registerDeduction = agentWorkerDeductConfig.getRegisterDeduction();
            }
        } else {
            //为空则查询代理的
            BrazilDeductConfig agentDeductConfig = brazilDeductConfigMapper.selectOne(
                    new LambdaQueryWrapper<BrazilDeductConfig>()
                            .eq(BrazilDeductConfig::getAgentId, agentId)
                            .isNull(BrazilDeductConfig::getPlayerId)
                            .isNull(BrazilDeductConfig::getAgentWorkerId)
                            .last(" limit 1 "));
            if (agentDeductConfig != null && agentDeductConfig.getModelType() != 0 && agentDeductConfig.getRegisterConfig() != 0) {
                modelType = agentDeductConfig.getModelType();
                registerConfig = agentDeductConfig.getRegisterConfig();
                registerNum = agentDeductConfig.getRegisterNum();
                registerDeduction = agentDeductConfig.getRegisterDeduction();
            }
        }

        //进行判断
        if (modelType != 0 && registerConfig != 0) {
            Long count = 0l;
            if (modelType == 1) {//渠道模式
                //获取渠道总注册人数-不包含测试玩家
                count = brazilPlayerInfoMapper.selectCount(
                        new LambdaQueryWrapper<BrazilPlayerInfo>()
                                .eq(BrazilPlayerInfo::getAgentId, agentId)
                                .ne(BrazilPlayerInfo::getPlayerRole, BaseConstants.PLAYER_ROLE_TEST)
                );
            } else if (modelType == 2) {//个人模式
                //获取该玩家的下级数量
                count = brazilPlayerReferralInfoMapper.selectCount(
                        new LambdaQueryWrapper<BrazilPlayerReferralInfo>()
                                .eq(BrazilPlayerReferralInfo::getParentPlayerId, playerId)
                );
            }
            //注册人数达标时 进行判断处理
            if (count >= registerNum) {
                if (registerConfig == 1) {//间隔模式-每多少人 暗扣一个
                    //取余数-余数为0 暗扣
                    if (count > 0) {
                        Long yuNum = count % (registerDeduction + 1);
                        return yuNum == 0;
                    }
                } else if (registerConfig == 2) {//比例模式
                    //取100随机数-小于设置比例 为 暗扣
                    Random random = new Random();
                    int number = random.nextInt(100);
                    return number <= registerDeduction;
                }
            }
        }

        return false;
    }

    @Override
    public void addDeductConfigByRegister(BrazilPlayerInfo parentPlayer, Long playerId) {
        BrazilDeductConfig playerDeductConfig = brazilDeductConfigMapper.selectOne(
                new LambdaQueryWrapper<BrazilDeductConfig>()
                        .eq(BrazilDeductConfig::getAgentId, parentPlayer.getAgentId())
                        .eq(BrazilDeductConfig::getPlayerId, parentPlayer.getId())
        );
        if (playerDeductConfig != null && playerDeductConfig.getSyncAllPlayer()) {
            BrazilDeductConfig config = new BrazilDeductConfig();
            BeanUtils.copyProperties(playerDeductConfig, config);
            config.setId(null);
            config.setPlayerId(playerId);
            brazilDeductConfigMapper.insert(config);
        }
    }

    public static void main(String[] args) {
        Integer registerDeduction = 3;
        Long count = 55l;
        Long yuNum = count % registerDeduction;
        log.info((yuNum == 1) + "");
    }
}
