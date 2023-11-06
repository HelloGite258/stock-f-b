package com.game.lottery;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author ZSH
 */
@Data
public class LotteryNodeFetchOutDto {
    private Long id;
    private String gameId;
    private String gameType;
    private Boolean availFlag;
    private JSONObject attachInfo;
    private String gameDetail;
    private String gameName;
    private String volatility;
    private BigDecimal rtp;
    private String lotteryStopTime;
    private String serverNowTime;
    private String iconPath;
    private String bgPath;
    private String color;
    private String maxWin;
    private String gameCode;
    private String gamePlatform;
    private String gameStatus;
    private Integer gameCategory;
}
