package com.game.brazil.announcement.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

/**
 * @author 13676
 */
@Data
public class PlayerNotice {
    @NotBlank(message = "公告ID不可为空")
    private String id;
    @ApiModelProperty("通告类型 1:通知公告2:系统消息3:普通邮件")
    private String type;
    @ApiModelProperty("发送时间")
    private String time;
    @ApiModelProperty("消息标题")
    private String title;
    @ApiModelProperty("消息内容")
    private String summary;
    @ApiModelProperty("false 未读 true 已读")
    private Boolean read;
}
