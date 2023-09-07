package com.game.business.dto.in;

import lombok.Data;

/**
 * @author Yu
 * date 2023-05-23 18:21
 * Version 1.0
 * @ClassName QueryHashGameLogInDto
 * @Description TODO
 */
@Data
public class QueryHashGameLogInDto extends BasePageInDto{

    Integer searchDay;

    public Integer getSearchDay() {
        return searchDay==null?7:searchDay;
    }

    Integer playerId;
    Long searchTime;
}
