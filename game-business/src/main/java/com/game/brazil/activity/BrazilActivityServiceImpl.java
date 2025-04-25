package com.game.brazil.activity;

import org.jeecg.modules.brazil.config.BrazilSystemConfigService;
import org.jeecg.modules.system.entity.brazil.BrazilSystemConfig;
import org.jeecg.modules.system.entity.brazil.BrazilTranscationLogInfo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class BrazilActivityServiceImpl implements BrazilActivityService{

    @Resource
    private SystemConfigService systemConfigService;

    @Override
    public void firstDepositReward(BrazilTranscationLogInfo transcationLogInfo) {
        //获取参数配置
        brazilSystemConfigService

    }
}
