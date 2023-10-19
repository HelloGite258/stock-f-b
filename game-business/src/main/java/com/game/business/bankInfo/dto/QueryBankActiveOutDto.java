package com.game.business.bankInfo.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author Yu
 * date 2023-10-19 11:44
 * Version 1.0
 * @ClassName QueryBankActiveOutDto
 * @Description TODO
 */
@Data
public class QueryBankActiveOutDto {
    @TableField("数据id")
    private Long id;
    @ApiModelProperty("银行名称")
    private String bankName;
}
