package com.game.brazil.web;

import com.game.brazil.user.dto.*;
import com.game.config.ThreadLocalUserData;
import com.game.utils.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.system.entity.chargring.ChargringWebConfig;
import org.jeecg.modules.system.mapper.chargring.ChargringWebConfigMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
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
        ChargringWebConfig chargringWebConfig;
        Long siteId = ThreadLocalUserData.getAgent().getSiteId();
        String key = "CHARGRING_WEB_CONFIG_" + siteId;
        if (redisUtil.hasKey(key)) {
            chargringWebConfig = (ChargringWebConfig) redisUtil.get(key);
        } else {
            chargringWebConfig = chargringWebConfigMapper.selectById(siteId);
            if (chargringWebConfig != null) {
                redisUtil.set(key, chargringWebConfig);
            }
        }
        ChargringWebConfigOutDto chargringWebConfigOutDto = new ChargringWebConfigOutDto();
        if (chargringWebConfig != null) {
            if (chargringWebConfig.getWithdrawRate() != null) {
                chargringWebConfigOutDto.setWithdrawRate(chargringWebConfig.getWithdrawRate());
            }
            if (chargringWebConfig.getWithdrawNum() != null) {
                chargringWebConfigOutDto.setWithdrawNum(chargringWebConfig.getWithdrawNum());
            }
            if (chargringWebConfig.getMinAmount() != null) {
                chargringWebConfigOutDto.setMinAmount(chargringWebConfig.getMinAmount());
            }
            if (chargringWebConfig.getMaxAmount() != null) {
                chargringWebConfigOutDto.setMaxAmount(chargringWebConfig.getMaxAmount());
            }
            chargringWebConfigOutDto.setStartTime(chargringWebConfig.getStartTime());
            chargringWebConfigOutDto.setEndTime(chargringWebConfig.getEndTime());
            chargringWebConfigOutDto.setCustomer(chargringWebConfig.getCustomer());
        }
        return chargringWebConfigOutDto;
    }
}
