package com.game.business.game.dto;

import lombok.Data;
import java.util.List;

@Data
public class GameHomeHotGameOutDto {
    Integer gameBrand;
    Integer sort;
    String brandImg;

    List<GameOrBrandDtoOut> dtos;
}
