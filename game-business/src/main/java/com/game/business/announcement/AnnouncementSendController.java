package com.game.business.announcement;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.game.business.announcement.dto.PlayerNotice;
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
    public ProResult<IPage<PlayerNotice>> getPlayEmailList(@ApiParam("页") Integer pageNo,
                                                           @ApiParam("数量") Integer pageSize,
                                                           @ApiParam("消息类型 1:通知公告2:系统消息3:普通邮件4:奖励邮件 不传获取所有") Integer type,
                                                           @ApiParam("是否已读 0 未读 1 已读") Integer readFlag) {
        return ProResult.success(announcementSendService.getPlayEmailList(pageNo, pageSize, type, readFlag));
    }

    @ApiOperation(value = "获取未读消息数量", notes = "获取未读消息数量")
    @GetMapping("getPlayNotReadEmailNum")
    public ProResult<Integer> getPlayNotReadEmailNum(@ApiParam("消息类型 1:通知公告2:系统消息3:普通邮件4:奖励邮件 不传获取所有")
                                                     @RequestParam(name = "type", required = false) Integer type) {
        return ProResult.success(announcementSendService.getPlayNotReadEmailNum(type));
    }

    @ApiOperation(value = "获取全部未读消息数量", notes = "获取全部未读消息数量 - 返回一个list 下标就是类型 0:所有 1:通知公告2:系统消息3:普通邮件4:奖励邮件")
    @GetMapping("getPlayNotReadNum")
    public ProResult<Map<Integer, Long>> getPlayNotReadNum() {
        return ProResult.success(announcementSendService.getPlayNotReadNum());
    }

    @ApiOperation(value = "奖励领取 邮件", notes = "奖励领取 邮件")
    @GetMapping("giftPackCollection")
    public ProResult<String> giftPackCollection(@ApiParam("邮件Id") String id) {
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        if (agentInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
        }
        announcementSendService.giftPackCollection(id, agentInfo.getId());
        return ProResult.success("OK");
    }

    @ApiOperation(value = "更新阅读状态", notes = "更新阅读状态")
    @PostMapping("editById")
    public ProResult<?> editById(@ApiParam("邮件ID") @RequestBody PlayerNotice playerNotice) {
        announcementSendService.editById(playerNotice.getId());
        return ProResult.success();
    }

}
