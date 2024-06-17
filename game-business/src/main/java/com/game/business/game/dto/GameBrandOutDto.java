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
public class GameBrandOutDto {
    @ApiModelProperty(value = "数据id")
    private Integer id;
    @ApiModelProperty(value = "名称")
    private String name;
    @ApiModelProperty(value = "图片")
    private String image;
    @ApiModelProperty(value = "图标")
    private String icon;
    @ApiModelProperty(value = "类型")
    private Integer type;
    @ApiModelProperty(value = "排序")
    private Integer brandOrder;

    @ApiModelProperty(value = "游戏类型")
    private String gameCategory;

    @ApiModelProperty(value = "是否热门")
    private Boolean isHot;
}
