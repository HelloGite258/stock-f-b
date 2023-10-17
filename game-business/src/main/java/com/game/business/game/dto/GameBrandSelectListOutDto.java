package com.game.business.game.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Yu
 * date 2023-10-16 12:04
 * Version 1.0
 * @ClassName GameBrandSelectListOutDto
 * @Description TODO
 */
@Data
public class GameBrandSelectListOutDto {
    @ApiModelProperty(value = "游戏品牌id")
    Integer brandId;
    @ApiModelProperty(value = "游戏品牌名称")
    String brandName;
}
