package com.game.brazil.user.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author 13676
 * @date 2025/4/6
 */
@Data
public class UserInfo {
    private Long id;
    private Long agent_id;
    private BigDecimal money;
    private BigDecimal now_game;
    private BigDecimal now_deposit;

    private Integer vip_lever;
    private String user_name;
    private Integer points;
    private Integer take_password;
    private Integer deposit_num;
    private Integer userType;

    private BigDecimal take_game;

    String currency;//货币

}
