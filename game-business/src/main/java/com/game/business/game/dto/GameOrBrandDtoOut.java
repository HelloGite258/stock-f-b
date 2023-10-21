package com.game.business.game.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jeecg.modules.system.entity.brazil.GameInfoEntity;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GameOrBrandDtoOut {

    //private Integer id;
    @ApiModelProperty(value = "游戏名称")
    private String name;

    @ApiModelProperty(value = "游戏编码")
    private String gameCode;

    @ApiModelProperty(value = "图片")
    private String image;

    @ApiModelProperty(value = "类型")
    private Integer type;

    @ApiModelProperty(value = "游戏数据id")
    private Integer gameRealId;

    @ApiModelProperty(value = "游戏第三方标识id")
    private Integer gameId;

    @ApiModelProperty(value = "游戏品牌")
    private Integer gameBrand;

    @ApiModelProperty(value = "游戏排序")
    private Integer gameOrder=0;

    public GameOrBrandDtoOut(GameInfoEntity data){
        this.setName(data.getGameName());
        this.setGameCode(data.getGameCode());
        this.setImage(data.getGameImg());
        this.setType(2);
        this.setGameRealId(data.getId());
        this.setGameId(data.getGameId());
        this.setGameBrand(data.getGameBrand());
    }
}
