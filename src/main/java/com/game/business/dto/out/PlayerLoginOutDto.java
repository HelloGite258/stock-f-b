package com.game.business.dto.out;

import com.gj.util.annotation.remark.Remark;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author Yu
 * @version 1.0
 * @since 2023-03-04 16:42
 */
@Data
public class PlayerLoginOutDto {

    private String accountId;

    private String token;

    /**
     * 支付密码状态
     */
    private String pwdStatus;

    String chainWalletAddress;//站内钱包地址

    String hashWalletAddress;//玩家钱包地址

    /**
     * 真金
     */
    private BigDecimal realBalance;

    /**
     * 彩金
     */
    private BigDecimal activityBalance;

    /**
     * 账号状态
     */
    private Integer status;


    @Remark("推广码标识")
    private String referralCode;
}
