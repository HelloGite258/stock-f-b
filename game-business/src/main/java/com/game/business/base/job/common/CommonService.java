package com.game.business.base.job.common;

import com.game.business.transaction.dto.QueryDwDetailInfoOutDto;

public interface CommonService {

    void pushOrder(QueryDwDetailInfoOutDto dto);

    void processOrderBatch(QueryDwDetailInfoOutDto dto);
}
