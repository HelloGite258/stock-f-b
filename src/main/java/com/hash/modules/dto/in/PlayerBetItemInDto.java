package com.hash.modules.dto.in;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * @author Yu
 * date 2023-03-24 14:47
 * Version 1.0
 * @ClassName PlayerBetItemInDto
 * @Description TODO
 */
@Data
public class PlayerBetItemInDto {
    @NotNull
    BigDecimal betAmount;//投注金额

    @NotNull
    Integer gameType;//投注游戏类型

    @NotNull
    Integer betNum;//投注项
}
