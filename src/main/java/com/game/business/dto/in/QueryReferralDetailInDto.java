package com.game.business.dto.in;

import lombok.Data;

/**
 * @author Yu
 * date 2023-05-27 17:11
 * Version 1.0
 * @ClassName QueryReferralDetailInDto
 * @Description TODO
 */
@Data
public class QueryReferralDetailInDto {

    Integer searchDay;

    public Integer getSearchDay() {
        return searchDay==null?1:searchDay;
    }

    Integer playerId;
    Long searchTime;
}
