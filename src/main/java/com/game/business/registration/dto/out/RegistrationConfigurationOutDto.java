package com.game.business.registration.dto.out;

import lombok.Data;

@Data
public class RegistrationConfigurationOutDto {

    private String name;

    private Boolean displayOrNot;

    private Boolean isItMandatory;
}
