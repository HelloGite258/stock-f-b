package com.game.config;

import lombok.Data;
import org.jeecg.modules.system.dto.QueryPlayerPageListOutDto;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;

import java.time.LocalDateTime;

@Data
public class PlayerRedisEntity {
    private String accountId;
    private Long playerId;
    private String custId;
    private String vCustId;
    private LocalDateTime loginTime;
    private LocalDateTime lapseTime;
    private String ip;
    private String agent;
    private Long agentId;
    private String token;
    private Integer playerGroup;//玩家分组
    private String currency;//货币符号

    private QueryPlayerPageListOutDto playerInfo;
}
