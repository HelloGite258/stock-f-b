package com.game.business.welfareDeliveryLogs;

import com.YLZ.game.entity.brazil.BrazilWelfareDeliveryLogsEntity;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.game.business.welfareDeliveryLogs.dto.WelfareDeliveryLogsInDto;
import com.game.business.welfareDeliveryLogs.dto.WelfareDeliveryLogsOutDto;

import java.math.BigDecimal;

public interface WelfareDeliveryLogsService {
    IPage<WelfareDeliveryLogsOutDto> getMyWelfareReceive(WelfareDeliveryLogsInDto welfareDeliveryLogsInDto);

    WelfareDeliveryLogsOutDto clickWelfareReceive(Long id);

    WelfareDeliveryLogsOutDto clickWelfareReceive(BrazilWelfareDeliveryLogsEntity brazilWelfareDeliveryLogsEntity, BigDecimal rate);

    void clickAllWelfareReceive(Integer type);
}
