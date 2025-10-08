package com.game.brazil.config.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class GameRtpBlackLevelDto {
    BigDecimal rtpLevel=new BigDecimal(-1);
    Integer blackLevel=0;
}
