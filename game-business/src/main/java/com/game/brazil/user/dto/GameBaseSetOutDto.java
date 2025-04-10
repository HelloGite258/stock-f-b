package com.game.brazil.user.dto;

import com.game.brazil.game.dto.GiftOutDto;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class GameBaseSetOutDto {
    private List<GiftOutDto> image_pop = new ArrayList<>();
    private List<GiftOutDto> scroll = new ArrayList<>();
    private List<GiftOutDto> image_home = new ArrayList<>();
    private ImageOther image_other = new ImageOther();
    private BaseConfig base = new BaseConfig();
}
