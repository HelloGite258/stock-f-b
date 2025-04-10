package com.game.brazil.channel.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ChannelUpInDto {

    private Integer cpf;

    private BigDecimal money;

    private Long pay_type;

}
