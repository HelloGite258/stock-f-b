package com.game.business.getActivities;

import org.jeecg.modules.system.entity.brazil.BrazilGameCarouseInfo;

/**
 * @author lw
 */
public interface GetActivitiesService {

    /**
     * 根据活动类型和代理获取活动
     *
     * @param activityType 活动类型
     * @param agentId      代理ID
     * @param type         判断类型
     * @return BrazilGameCarouseInfo 活动参实体类
     */
    BrazilGameCarouseInfo getSignInReward(Integer activityType, Long agentId, Integer type);
}
