package com.game.business.welfareDeliveryLogs;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.game.business.welfareDeliveryLogs.dto.WelfareDeliveryLogsInDto;
import com.game.business.welfareDeliveryLogs.dto.WelfareDeliveryLogsOutDto;

public interface WelfareDeliveryLogsService {
    IPage<WelfareDeliveryLogsOutDto> getMyWelfareReceive(WelfareDeliveryLogsInDto welfareDeliveryLogsInDto);

    WelfareDeliveryLogsOutDto clickWelfareReceive(Long id);

    void clickAllWelfareReceive(Integer type);
}
