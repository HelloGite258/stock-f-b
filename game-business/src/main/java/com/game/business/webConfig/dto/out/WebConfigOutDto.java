package com.game.business.webConfig.dto.out;

import lombok.Data;

@Data
public class WebConfigOutDto {

    private String key;

    private String value;

    private Integer configType;//配置类型-部分配置不显示在前端

}
