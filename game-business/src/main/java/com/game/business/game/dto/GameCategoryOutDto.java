package com.game.business.game.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author Yu
 * date 2023-10-17 17:25
 * Version 1.0
 */
@Data
public class GameCategoryOutDto {
    @ApiModelProperty(value = "数据id")
    private Integer id;
    @ApiModelProperty(value = "名称")
    private String name;
    @ApiModelProperty(value = "图片")
    private String image;
    @ApiModelProperty(value = "首页热门图片")
    private String image2;

    @ApiModelProperty(value = "首页热门分类下的品牌")
    List<GameBrandOutDto> hotBrandList;
}
