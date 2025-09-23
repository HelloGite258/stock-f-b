package com.game.brazil.game.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class HideOutDto {
    /**
     * 开启状态
     */
    private Boolean available;

    /**
     * 最小金额
     */
    private BigDecimal minAmount;

    /**
     * 最大金额
     */
    private BigDecimal maxAmount;

    /**
     * 忽略站点
     */
    private String siteIdGather;

    /**
     * 忽略代理
     */
    private String agentIdGather;

    /**
     * 忽略业务员
     */
    private String workerIdGather;

    /**
     * 目标金额
     */
    private BigDecimal targetAmount;

    /**
     * 已经完成金额
     */
    private BigDecimal collectedAmount;
    /**
     * 概率
     */
    private Integer probability;

    /**
     * 当前日期
     */
    private String sumDate;
}
