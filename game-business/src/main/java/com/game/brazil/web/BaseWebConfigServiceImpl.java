package com.game.brazil.web;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.brazil.game.dto.*;
import com.game.brazil.user.dto.*;
import com.game.config.ThreadLocalUserData;
import com.game.utils.login.dto.PlayerRedisEntity;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.system.mapper.brazil.area.entity.CustomerServiceConfiguration;
import org.jeecg.modules.system.mapper.brazil.area.mapper.BrazilCustomerServiceConfigurationMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

@Service
@Slf4j
public class BaseWebConfigServiceImpl implements BaseWebConfigService {

    @Resource
    private BrazilCustomerServiceConfigurationMapper brazilCustomerServiceConfigurationMapper;

    @Override
    public Map<String, CustomerServiceConfiguration> queryCsList() {
        //先查主站的-主站存在 用主站的
        Long defaultAgentId = ThreadLocalUserData.getAgent().getDefaultAgentId();
        Long siteId = ThreadLocalUserData.getAgent().getSiteId();
        Map<String, CustomerServiceConfiguration> defaultMap = new HashMap<>();
        List<CustomerServiceConfiguration> defalutList = brazilCustomerServiceConfigurationMapper.selectList(
                new LambdaQueryWrapper<CustomerServiceConfiguration>()
                        .eq(CustomerServiceConfiguration::getAgentId, defaultAgentId)
                        .eq(CustomerServiceConfiguration::getSiteId, siteId)
                        .isNull(CustomerServiceConfiguration::getWorkerId)
        );
        for (CustomerServiceConfiguration customerServiceConfiguration : defalutList) {
            defaultMap.put(customerServiceConfiguration.getCustomerType(), customerServiceConfiguration);
        }

        Long workerId = ThreadLocalUserData.getHWorkerId();
        Long agentId = ThreadLocalUserData.getHAgentId() != null ? ThreadLocalUserData.getHAgentId() : ThreadLocalUserData.getAgent().getDefaultAgentId();
        try {
            PlayerRedisEntity playerRedisEntity = ThreadLocalUserData.getUser();
            workerId = playerRedisEntity.getPlayerInfo().getWorkerId();
            agentId = playerRedisEntity.getPlayerInfo().getAgentId();
        } catch (Exception e) {
            //未登录获取不到
        }
        LambdaQueryWrapper<CustomerServiceConfiguration> lambdaQueryWrapper = new LambdaQueryWrapper();
        lambdaQueryWrapper.eq(CustomerServiceConfiguration::getAgentId, agentId);
        lambdaQueryWrapper.eq(CustomerServiceConfiguration::getSiteId, siteId);
        if (workerId != null) {
            lambdaQueryWrapper.eq(CustomerServiceConfiguration::getWorkerId, workerId);
        } else {
            lambdaQueryWrapper.isNull(CustomerServiceConfiguration::getWorkerId);
        }
        lambdaQueryWrapper.orderByDesc(CustomerServiceConfiguration::getId);
        //客服链接获取
        List<CustomerServiceConfiguration> configurationList = brazilCustomerServiceConfigurationMapper.selectList(
                lambdaQueryWrapper
        );
        Map<String, CustomerServiceConfiguration> dataMap = new HashMap<>();
        for (CustomerServiceConfiguration customerServiceConfiguration : configurationList) {
            dataMap.put(customerServiceConfiguration.getCustomerType(), customerServiceConfiguration);
        }
        Map<String, CustomerServiceConfiguration> returnMap = new HashMap<>();
        List<String> keys = new ArrayList<>(Arrays.asList("Telegram", "Instagram", "WhatsApp", "Facebook", "LiveChat"));
        for (String key : keys) {
            CustomerServiceConfiguration data = defaultMap.containsKey(key) ? defaultMap.get(key) : dataMap.get(key);
            returnMap.put(key, data);
        }

        return returnMap;
    }
}
