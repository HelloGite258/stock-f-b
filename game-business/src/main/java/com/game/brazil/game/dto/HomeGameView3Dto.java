package com.game.brazil.game.dto;

import com.alibaba.fastjson.JSONArray;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jeecg.modules.system.entity.brazil.GameCategoryEntity;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HomeGameView3Dto {
    String type;
    Object images;
    String name;
    String logo;
    Integer value;
    List<HomeGameView3DetailDto> list;
    public HomeGameView3Dto(GameCategoryEntity data){
        this.setType(data.getCategoryName());
        this.setName(data.getCategoryName());
        this.setLogo(data.getCategoryImgOld());
        this.setValue(getWebCategoryValue(data.getId()));
        this.setList(JSONArray.parseArray(data.getHomeBrands(),HomeGameView3DetailDto.class));
    }

    public Integer getWebCategoryValue(Integer categoryId){
        switch (categoryId){
            case 2:
                return 1;
            case 3:
                return 2;
            case 4:
                return 5;
            case 5:
                return 6;
            case 6:
                return 4;
            default:
                return 1;
        }
    }
}
