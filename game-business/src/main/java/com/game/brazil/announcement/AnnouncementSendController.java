package com.game.brazil.announcement;

import com.game.brazil.announcement.dto.PlayerNotice;
import com.game.common.annotation.token.PassToken;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;


@RestController
@RequestMapping("announcementSend")
@Api(tags = "获取消息列表")
public class AnnouncementSendController {

    @Resource
    private AnnouncementSendService announcementSendService;

    @ApiOperation(value = "获取消息列表", notes = "获取消息列表")
    @GetMapping("getPlayEmailList")
    public ProResult<List<PlayerNotice>> getPlayEmailList() {
        return ProResult.success(announcementSendService.getPlayEmailList());
    }

    @ApiOperation(value = "获取平台公告", notes = "获取平台公告")
    @PassToken
    @GetMapping("getPlatformAnnouncementList")
    public ProResult<List<PlayerNotice>> getPlatformAnnouncementList() {
        return ProResult.success(announcementSendService.getPlatformAnnouncementList());
    }

    @ApiOperation(value = "获取未读消息数量", notes = "获取未读消息数量")
    @GetMapping("getPlayNotReadEmailNum")
    public ProResult<Integer> getPlayNotReadEmailNum() {
        return ProResult.success(announcementSendService.getPlayNotReadEmailNum());
    }


    @ApiOperation(value = "更新阅读状态", notes = "更新阅读状态")
    @PostMapping("editById")
    public ProResult<?> editById(@RequestBody @Validated PlayerNotice playerNotice) {
        announcementSendService.editById(playerNotice.getId());
        return ProResult.success();
    }

    @ApiOperation(value = "全部已读", notes = "全部已读")
    @PostMapping("editAll")
    public ProResult<?> editById() {
        announcementSendService.editAll();
        return ProResult.success();
    }

}
