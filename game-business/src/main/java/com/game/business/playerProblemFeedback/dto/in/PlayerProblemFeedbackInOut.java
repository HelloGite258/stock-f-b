package com.game.business.playerProblemFeedback.dto.in;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;

/**
 * @author 13676
 * @date 2023/12/21
 */
@Data
public class PlayerProblemFeedbackInOut {

    @ApiModelProperty(value = "标题")
    @NotEmpty(message = "Cannot be empty")
    private String title;

    @ApiModelProperty(value = "内容")
    @NotEmpty(message = "Cannot be empty")
    private String content;
}
