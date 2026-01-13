package com.game.brazil.web;

import com.game.brazil.user.dto.*;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.RedisUtil;
import com.game.utils.login.dto.PlayerRedisEntity;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.system.entity.chargring.ChargringWebConfig;
import org.jeecg.modules.system.mapper.brazil.area.entity.CustomerServiceConfiguration;
import org.jeecg.modules.system.mapper.chargring.ChargringWebConfigMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;

@Service
@Slf4j
public class BaseWebConfigServiceImpl implements BaseWebConfigService {

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private ChargringWebConfigMapper chargringWebConfigMapper;

    @Override
    public ChargringWebConfigOutDto queryCsList() {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        ChargringWebConfig chargringWebConfig;

        String key = "CHARGRING_WEB_CONFIG_" + player.getAgentId();
        if (redisUtil.hasKey(key)) {
            chargringWebConfig = (ChargringWebConfig) redisUtil.get(key);
        } else {
            chargringWebConfig = chargringWebConfigMapper.selectById(player.getAgentId());
            if (chargringWebConfig != null) {
                redisUtil.set(key, chargringWebConfig);
            }
        }
        ChargringWebConfigOutDto chargringWebConfigOutDto = new ChargringWebConfigOutDto();
        if (chargringWebConfig != null) {
            chargringWebConfigOutDto.setWithdrawRate(chargringWebConfig.getWithdrawRate());
            chargringWebConfigOutDto.setMinAmount(chargringWebConfig.getMinAmount());
            chargringWebConfigOutDto.setCustomer(chargringWebConfig.getCustomer());
        }
        return chargringWebConfigOutDto;
    }
}
