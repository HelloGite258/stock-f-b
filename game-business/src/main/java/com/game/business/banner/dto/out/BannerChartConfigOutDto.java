package com.game.business.banner.dto.out;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class BannerChartConfigOutDto {

    @ApiModelProperty(value = "banner名称-可不显示")
    private String bannerName;

    @ApiModelProperty(value = "banner跳转地址")
    private String bannerLink;

    @ApiModelProperty(value = "banner图片地址")
    private String bannerImg;
}
