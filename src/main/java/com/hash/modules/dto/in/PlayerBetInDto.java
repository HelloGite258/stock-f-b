package com.hash.modules.dto.in;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author Yu
 * date 2023-03-24 14:40
 * Version 1.0
 * @ClassName PlayerBetInDto
 * @Description TODO
 */
@Data
public class PlayerBetInDto {

    @NotNull
    Integer opAmountType;//操作金额类型（1-真金、2-彩金）

    @NotNull
    List<PlayerBetItemInDto> betItems;//投注集合


}
