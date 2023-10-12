package com.game.business.banner.dto.out;


import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("game_oc_banner_chart_configuration")
public class BannerChartConfigOutDto {

    private String activityName;

    private String activityType;

    private String activityImg;
}
