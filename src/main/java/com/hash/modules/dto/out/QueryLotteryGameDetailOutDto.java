package com.hash.modules.dto.out;

import com.baomidou.mybatisplus.annotation.TableField;
import com.gj.util.annotation.remark.Remark;
import lombok.Data;

/**
 * @author Yu
 * date 2023-04-06 22:31
 * Version 1.0
 * @ClassName QueryLotteryGameDetailOutDto
 * @Description TODO
 */
@Data
public class QueryLotteryGameDetailOutDto {
    @Remark("游戏期数")
    private String batchNo;//游戏期数

    @Remark("钱包A地址")
    private String walletAddressA;

    @Remark("钱包B地址")
    private String walletAddressB;

    @Remark("开始时间")
    private Long startTimestamp;

    @Remark("结束时间（开奖时间）")
    private Long endTimestamp;

    @Remark("游戏状态")
    private Integer gameStatus;

    @Remark("上一期彩票开奖信息")
    private QueryLotteryGameDetailPreResultOutDto preResultOutDto;
}
