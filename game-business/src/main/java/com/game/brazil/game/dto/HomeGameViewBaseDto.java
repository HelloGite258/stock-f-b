package com.game.brazil.game.dto;

import lombok.Data;

import java.util.List;

@Data
public class HomeGameViewBaseDto {
    Integer type;
    List gameList;
    //首页分类列表
    List<HomeGameViewCategoryDto> categorys;
}
