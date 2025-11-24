package com.game.brazil.game.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain=true)
public class HomeGameViewCategoryBaseDto2 {
    private Integer categoryId;

    private String name;

    private String icon;

    private List<HomeGameViewBrandDto> brandList;
}
