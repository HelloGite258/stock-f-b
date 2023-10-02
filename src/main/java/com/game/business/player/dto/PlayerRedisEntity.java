package com.game.business.player.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PlayerRedisEntity {

    private String vCustId;
    private LocalDateTime loginTime;
    private LocalDateTime lapseTime;
    private String ip;
    private String agent;
    private Long agentId;
}
