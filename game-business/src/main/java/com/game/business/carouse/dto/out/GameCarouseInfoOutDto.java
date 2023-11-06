package com.game.business.carouse.dto.out;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class GameCarouseInfoOutDto {

    @ApiModelProperty(value = "数据id")
    private Long id;

    @ApiModelProperty(value = "活动名称")
    private String activityName;

    @ApiModelProperty(value = "活动类型")
    private Integer activityType;

    @ApiModelProperty(value = "图片地址")
    private String imgUrl;

    @ApiModelProperty(value = "说明-html文本")
    private String description;

    @ApiModelProperty(value = "活动配置参数")
    private String params;//参数
}
