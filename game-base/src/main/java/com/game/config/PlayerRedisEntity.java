package com.game.config;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PlayerRedisEntity {

    private Long playerId;
    private String custId;
    private String vCustId;
    private LocalDateTime loginTime;
    private LocalDateTime lapseTime;
    private String ip;
    private String agent;
    private Long agentId;
    private String token;
}
