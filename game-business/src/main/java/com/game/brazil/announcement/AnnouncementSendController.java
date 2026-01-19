package com.game.brazil.announcement;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.game.brazil.announcement.dto.PlayerNotice;
import com.game.common.annotation.token.PassToken;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("announcementSend")
@Api(tags = "获取消息列表")
public class AnnouncementSendController {

    @Resource
    private AnnouncementSendService announcementSendService;

    @ApiOperation(value = "获取消息列表", notes = "获取消息列表")
    @GetMapping("getPlayEmailList")
    @PassToken
    public ProResult<List<PlayerNotice>> getPlayEmailList() {
        return ProResult.success(announcementSendService.getPlayEmailList());
    }

    @ApiOperation(value = "获取未读消息数量", notes = "获取未读消息数量")
    @GetMapping("getPlayNotReadEmailNum")
    public ProResult<Integer> getPlayNotReadEmailNum() {
        return ProResult.success(announcementSendService.getPlayNotReadEmailNum());
    }


    @ApiOperation(value = "更新阅读状态", notes = "更新阅读状态")
    @PostMapping("editById")
    public ProResult<?> editById(@ApiParam("邮件ID") @RequestBody PlayerNotice playerNotice) {
        announcementSendService.editById(playerNotice.getId());
        return ProResult.success();
    }

}
