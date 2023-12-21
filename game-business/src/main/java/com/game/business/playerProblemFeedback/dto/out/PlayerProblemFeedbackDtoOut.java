package com.game.business.playerProblemFeedback.dto.out;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author 13676
 * @date 2023/12/21
 */
@Data
public class PlayerProblemFeedbackDtoOut {

    @ApiModelProperty(value = "标题")
    private String title;

    @ApiModelProperty(value = "内容")
    private String content;

    @ApiModelProperty(value = "提交时间")
    private LocalDateTime submissionTime;

    @ApiModelProperty(value = "处理状态 1.待处理 2.已处理 3.无效")
    private Integer processingStatus;

    @ApiModelProperty(value = "处理时间")
    private LocalDateTime processingTime;
}
