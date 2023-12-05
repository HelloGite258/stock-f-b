package com.game.business.game.dto;

import com.game.lottery.LotteryNodeFetchOutDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jeecg.modules.system.entity.brazil.AgentGameEntity;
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

    @ApiModelProperty(value = "游戏大分类")
    private Integer gameCategory;

    @ApiModelProperty(value = "彩票类型的彩票信息详情")
    private LotteryNodeFetchOutDto lotteryNodeFetchOutDto;

    @ApiModelProperty(value = "游戏数据id")
    private Integer gameRealId;

    @ApiModelProperty(value = "游戏第三方标识id")
    private String gameId;

    @ApiModelProperty(value = "游戏品牌")
    private Integer gameBrand;

    @ApiModelProperty(value = "游戏排序")
    private Long gameOrder = 0L;

    @ApiModelProperty(value = "是否热门")
    private Boolean isHot;

    public GameOrBrandDtoOut(GameInfoEntity data) {
        this.setName(data.getGameName());
        this.setGameCode(data.getGameCode());
        this.setImage(data.getGameImg());
        this.setType(2);
        this.setGameCategory(data.getGameCategory());
        this.setGameRealId(data.getId());
        this.setGameId(data.getGameId());
        this.setGameBrand(data.getGameBrand());
        this.setIsHot(data.getIsHot()==null?false:data.getIsHot());
    }
    public GameOrBrandDtoOut(AgentGameEntity data) {
        this.setName(data.getGameName());
        this.setGameCode(data.getGameCode());
        this.setImage(data.getGameImg());
        this.setType(2);
        this.setGameCategory(data.getGameCategory());
        this.setGameRealId(data.getId());
        this.setGameId(data.getGameId());
        this.setGameBrand(data.getGameBrand());
        this.setIsHot(data.getIsHot()==null?false:data.getIsHot());
    }
}
