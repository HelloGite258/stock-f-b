package com.game.utils.login.dto;

import lombok.Data;
import org.jeecg.modules.system.dto.QueryPlayerPageListOutDto;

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
    private String agentAccount;//代理账号
    private String agentName;//代理名称
    private String token;
    private Integer playerGroup;//玩家分组
    private String currency;//货币符号

    private QueryPlayerPageListOutDto playerInfo;

    private LoginDeviceInfo deviceInfo;
}
