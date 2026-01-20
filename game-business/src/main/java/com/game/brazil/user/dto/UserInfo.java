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
    private String user_name;
    private Boolean take_password;
    private BigDecimal money;
    private BigDecimal withdrawalMoney;
    private BigDecimal withdrawalFreeLimit;
    private BigDecimal now_deposit;
    private Integer deposit_num;
    private Integer userType;
    private String registerDate;
    private BigDecimal points;
    private String phone;
    private String email;

}
