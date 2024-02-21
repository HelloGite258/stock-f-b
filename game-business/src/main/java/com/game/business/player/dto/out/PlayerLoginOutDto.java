package com.game.business.player.dto.out;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;

import java.math.BigDecimal;

/**
 * @author Yu
 * @version 1.0
 * @since 2023-03-04 16:42
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlayerLoginOutDto {

    @ApiModelProperty(value = "玩家ID")
    Long playerId;

    @ApiModelProperty(value = "玩家真实姓名")
    private String realName;

    @ApiModelProperty(value = "玩家账号")
    private String accountId;

    @ApiModelProperty(value = "头像")
    private String portraitIndex;

    @ApiModelProperty(value = "有效token")
    private String token;
    /**
     * 真金
     */
    @ApiModelProperty(value = "真金")
    private BigDecimal realBalance;


    @ApiModelProperty(value = "推荐码")
    private String referralCode;

    /**
     * 身份
     */
    @ApiModelProperty(value = "身份、VIP等级")
    private Integer playerVipLevel;
    /**
     * VIP下一等级成长值
     */
    @ApiModelProperty(value = "VIP下一等级成长值")
    private BigDecimal levelUpGrowthValue;
    /**
     * 玩家当前实际成长值
     */
    @ApiModelProperty(value = "玩家当前实际成长值")
    private BigDecimal playerGrowthValue;
    /**
     * 百分比
     */
    @ApiModelProperty(value = "玩家当前成长百分比进度")
    private BigDecimal playerGrowPercentage;
    /**
     * 注册时间
     */
    @ApiModelProperty(value = "注册时间")
    private String registerTime;

    @ApiModelProperty(value = "是否绑定安全支付密码")
    private Boolean bindSecurityPassword;

    @ApiModelProperty(value = "货币标识")
    private String currencyCode;

    @ApiModelProperty(value = "货币符号")
    private String icon;

    @ApiModelProperty(value = "充值次数")
    private Integer depositNum;

    @ApiModelProperty(value = "手机号")
    private String mobile;

    @ApiModelProperty(value = "邮箱")
    private String email;

    @ApiModelProperty(value = "Telegram")
    private String telegram;

    @ApiModelProperty(value = "Facebook")
    private String facebook;

    @ApiModelProperty(value = "WhatsApp")
    private String whatsApp;

    @ApiModelProperty(value = "Instagram")
    private String instagram;

    @ApiModelProperty(value = "下载奖励领取状态")
    private Boolean downloadStatus = false;

    public PlayerLoginOutDto(BrazilPlayerInfo playerInfo) {
        this.setPlayerId(playerInfo.getId());
        this.setRealBalance(playerInfo.getMoney());
        this.setAccountId(playerInfo.getCustId());
        this.setPlayerVipLevel(playerInfo.getStatus());
        this.setReferralCode(playerInfo.getId().toString());
        this.setPlayerGrowthValue(playerInfo.getGrowthValue());
        this.setRegisterTime(playerInfo.getRegisterTime());
        this.setCurrencyCode(playerInfo.getCurrencyCode());
        this.setIcon(playerInfo.getCurrencyIcon());
        this.setDepositNum(playerInfo.getDepositNum());
        this.setRealName(playerInfo.getRealName());
        this.setBindSecurityPassword(org.apache.commons.lang3.StringUtils.isNotBlank(playerInfo.getSecurityPassword()));
        this.setMobile(playerInfo.getMobile());
        this.setEmail(playerInfo.getMailAddress());
        this.setTelegram(playerInfo.getTelegram());
        this.setFacebook(playerInfo.getFacebook());
        this.setWhatsApp(playerInfo.getWhatsApp());
        this.setInstagram(playerInfo.getInstagram());
        this.setPortraitIndex(playerInfo.getPortraitIndex());
    }
}
