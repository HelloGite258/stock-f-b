package com.game.brazil.user.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class BaseConfig {
    //奖池图片
    //private String jackpot;
    String currency;
    //充值快捷选择
    private String add_list;
    //充值快捷选择-奖励
    private String add_reward_list;
    //充值快捷选择-首充奖励
    private String add_reward_firstDepoist_list;
    //货币LOGO
    private String coin_logo;
    //最高存款
    private BigDecimal max_add;
    //最高取款
    private BigDecimal max_take;
    //最低存款
    private BigDecimal min_add;
    //最低取款
    private BigDecimal min_take;
    //花费积分可参加赠品活动
    private String points_luck;
    //首页公告喇叭
    //private String scroll_text;
    //首页客服链接
    private String support_link;
    //Telegram
    private String telegram_server;
    //Instagram
    private String ins_server;
    private String whatsapp_server;
    private String fb_server;
    private String livechat_server;
}
