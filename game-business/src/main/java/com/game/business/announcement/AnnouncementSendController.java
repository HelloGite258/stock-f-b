package com.game.business.announcement;

import com.game.business.announcement.dto.PlayerNoticeOutDto;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;


@RestController
@RequestMapping("announcementSend")
@Api(tags = "获取消息列表")
public class AnnouncementSendController {

    @Resource
    private AnnouncementSendService announcementSendService;

    @ApiOperation(value = "获取邮件列表", notes = "获取邮件列表")
    @GetMapping("getPlayEmailList")
    public ProResult<PlayerNoticeOutDto> getPlayEmailList(@ApiParam("页") Integer pageNo, @ApiParam("数量") Integer pageSize,
                                                           @ApiParam("类型 ")  Integer type,
                                                           @ApiParam("数量")  Integer readFlag) {
        return ProResult.success(announcementSendService.getPlayEmailList(pageNo, pageSize, type, readFlag));
    }

    @ApiOperation(value = "奖励领取 邮件", notes = "奖励领取 邮件")
    @GetMapping("giftPackCollection")
    public ProResult<String> giftPackCollection(@ApiParam("邮件Id") String id) {
        announcementSendService.giftPackCollection(id);
        return ProResult.success("OK");
    }

    @ApiOperation(value = "更新阅读状态", notes = "更新阅读状态")
    @GetMapping("editById")
    public ProResult<?> editById(@ApiParam("邮件ID") String id) {
        announcementSendService.editById(id);
        return ProResult.success();
    }

}
