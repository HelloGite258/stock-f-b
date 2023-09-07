package com.game.business.dto.out;

import lombok.Data;

/**
 * @author Yu
 * @version 1.0
 * @since 2023-04-07 11:31
 */
@Data
public class QueryGameListOutDto {
    /**
     * 游戏名称
     */
    private String gameName;
    /**
     * 游戏描述
     */
    private String gameDescription;
    /**
     * 游戏图片
     */
    private String gameImg;
    /**
     * HASH钱包
     */
    private String hashAddress;
    /**
     * HASH钱包二维码
     */
    private String base64;
}
