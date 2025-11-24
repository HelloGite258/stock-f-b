package com.game.brazil.game.dto;

import lombok.Data;

import java.util.List;

@Data
public class HomeGameViewBaseDto2 {
    //首页热门
    private List<HomeGameViewCategoryBaseDto2> list;
    //全部分类游戏
    private List<HomeGameViewCategoryBaseDto2> list2;
    //热门品牌
    private List<HomeGameViewBrandDto> list3;
}
