package com.game.business.carouse.dto.out;

import com.game.business.dayDeposit.dto.DayDepositOutDto;
import lombok.Data;

import java.util.List;

@Data
public class DayDepositQueryOutDto {
    Boolean available;

    List<DayDepositOutDto> list;
}
