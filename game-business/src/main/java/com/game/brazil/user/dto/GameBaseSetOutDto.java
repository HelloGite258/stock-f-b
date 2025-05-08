package com.game.brazil.user.dto;

import com.game.brazil.game.dto.GiftOutDto;
import com.game.brazil.game.dto.HomeCategoryDto;
import com.game.business.webConfig.dto.out.WebNavigationButtonInfoOutDto;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class GameBaseSetOutDto {
    //弹窗公告
    private List<GiftOutDto> image_pop = new ArrayList<>();
    //Banner轮播图
    private List<GiftOutDto> scroll = new ArrayList<>();
    private List<GiftOutDto> image_home = new ArrayList<>();
    private List<WebNavigationButtonInfoOutDto> button_home = new ArrayList<>();
    private List<HomeCategoryDto> category_home=new ArrayList<>();
    private ImageOther image_other = new ImageOther();
    private BaseConfig base = new BaseConfig();
}
