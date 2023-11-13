package com.game.business.getActivities;

import org.jeecg.modules.system.entity.brazil.BrazilGameCarouseInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilGameCarouseInfoMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 活动信息获取
 *
 * @author lw 2023-11-13
 */
@Service
public class GetActivitiesServiceImpl implements GetActivitiesService {

    @Resource
    private BrazilGameCarouseInfoMapper brazilGameCarouseInfoMapper;


    @Override
    public BrazilGameCarouseInfo getSignInReward(Integer activityType, Long agentId) {
        return brazilGameCarouseInfoMapper.queryInviteNumCarouse(activityType, agentId);
    }
}
