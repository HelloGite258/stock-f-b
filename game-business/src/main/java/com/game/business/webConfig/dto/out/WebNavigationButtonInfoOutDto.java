package com.game.business.webConfig.dto.out;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class WebNavigationButtonInfoOutDto {
    @ApiModelProperty(value = "按钮名称")
    String btnName;
    @ApiModelProperty(value = "按钮icon")
    String btnIcon;
    @ApiModelProperty(value = "按钮icon-选中样式")
    String btnIconClick;
    @ApiModelProperty(value = "跳转地址")
    String btnLink;
    @ApiModelProperty(value = "按钮排序")
    Integer btnOrder;
    @ApiModelProperty(value = "角标文本")
    String tip;
}
