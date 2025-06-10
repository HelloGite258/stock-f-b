package com.game.brazil.game.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jeecg.modules.system.entity.brazil.GameCategoryEntity;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HomeGameViewCategoryDto {
    String id;
    String name;
    String icon;
    public HomeGameViewCategoryDto(GameCategoryEntity data){
        this.setName(data.getCategoryName());
        this.setIcon(data.getCategoryImgOld());
    }
}
