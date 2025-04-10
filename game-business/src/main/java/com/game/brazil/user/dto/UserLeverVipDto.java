package com.game.brazil.user.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class UserLeverVipDto {
    private List<UserInfoDto> history = new ArrayList();

    private BigDecimal total = BigDecimal.ZERO;
}
