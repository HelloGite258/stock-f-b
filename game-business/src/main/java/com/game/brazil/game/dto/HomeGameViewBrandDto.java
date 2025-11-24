package com.game.brazil.game.dto;

import lombok.Data;

@Data
public class HomeGameViewBrandDto {
    private Integer brandId;

    private String brandName;

    private String brandImg;

    private String brandIcon;

    private Boolean isMaintain;

    private Integer categoryId;
}
