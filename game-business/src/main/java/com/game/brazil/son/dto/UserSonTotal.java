package com.game.brazil.son.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class UserSonTotal {

    private Total total = new Total();

    private List<UserSonListDto> list = new ArrayList<>();

    @Data
    public class Total {
        //总存款
        private BigDecimal all_add = BigDecimal.ZERO;
        //首次存款的玩家总数
        private Integer first_add_all = 0;
        //直接充值
        private BigDecimal son1_add_money = BigDecimal.ZERO;
        //直接首冲
        private BigDecimal son1_first_add = BigDecimal.ZERO;
        //其他存款
        private BigDecimal son2_add_money = BigDecimal.ZERO;
        //其他首次充值
        private BigDecimal son2_first_add = BigDecimal.ZERO;
    }

    @Data
    @Accessors(chain = true)
    public static class UserSonListDto {
        //vip等级
        private Integer who_add_lever;
        //注册时间
        private String create_time;
        //注册时间
        private String login_time;
        //用户id
        private Long who_add_id;
        //佣金
        private BigDecimal commission;
        //充值金额
        private BigDecimal add_money;
        //是否首冲
        private Integer first_add;
        //下级数量
        private Integer child_count;
        //有效投注
        private BigDecimal betAmount;
    }
}
