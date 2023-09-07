package com.game.business.dto.in;

import lombok.Data;

/**
 * @author Yu
 * date 2023-05-19 14:52
 * Version 1.0
 * @ClassName QueryLotterGameLogInDto
 * @Description TODO
 */
@Data
public class QueryLotterGameLogInDto extends BasePageInDto{

    Integer searchDay;

    public Integer getSearchDay() {
        return searchDay==null?7:searchDay;
    }

    Integer playerId;
    Long searchTime;
}
