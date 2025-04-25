package com.game.business.welfareDeliveryLogs;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.game.business.welfareDeliveryLogs.dto.WelfareDeliveryLogsInDto;
import com.game.business.welfareDeliveryLogs.dto.WelfareDeliveryLogsOutDto;
import org.jeecg.modules.system.entity.brazil.BrazilWelfareDeliveryLogsEntity;

import java.math.BigDecimal;

public interface WelfareDeliveryLogsService {
    IPage<WelfareDeliveryLogsOutDto> getMyWelfareReceive(WelfareDeliveryLogsInDto welfareDeliveryLogsInDto);

    WelfareDeliveryLogsOutDto clickWelfareReceive(Long id);

    WelfareDeliveryLogsOutDto clickWelfareReceive(BrazilWelfareDeliveryLogsEntity brazilWelfareDeliveryLogsEntity, BigDecimal rate);

    void clickAllWelfareReceive(Integer type);

    /**
     * 判断玩家注册ip是否领取 以及该玩家的登录ip中 是否领取过
     * @param agentId
     * @param playerId
     * @param ip
     * @param carouseType
     */
    Boolean ipIsClick(Long agentId,Long playerId,String ip,Integer carouseType);
}
