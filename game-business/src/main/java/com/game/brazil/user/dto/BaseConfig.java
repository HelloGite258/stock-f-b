package com.game.brazil.user.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class BaseConfig {
    private String add_game;
    //充值快捷选择
    private String add_list;
    private String agent_cant_take_max;
    private String bo_zhu_commission;
    //货币LOGO
    private String coin_logo;
    private String commission_set;
    private String create_points;
    //Instagram
    private String ins_server;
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
    private String scroll_text;
    //首页客服链接
    private String support_link;
    //费率
    private String take_fee;
    //Telegram
    private String telegram_server;
    //VIP每日奖励
    private String vip_everyday_send;
}
