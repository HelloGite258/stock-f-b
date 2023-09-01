package com.hash.modules.dto.out;

import lombok.Data;
import lombok.NonNull;

import java.math.BigDecimal;

/**
 * @author Yu
 * date 2023-03-24 15:19
 * Version 1.0
 * @ClassName PlayerBetOutDto
 * @Description TODO
 */
@Data
public class PlayerBetOutDto {

    BigDecimal realBalance;//真金余额

    BigDecimal activityBalance;//彩金余额

    Long timestamp;//处理时间

}
