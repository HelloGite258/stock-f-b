package com.game.brazil.son.dto;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class UserSonTypeOutDto {
    private Integer add_people = 0;
    private Integer commission = 0;
    private Integer first_add = 0;
    private Integer son1_add_money = 0;
    private Integer son_1 = 0;
    private Integer son_add_money_all = 0;
}
