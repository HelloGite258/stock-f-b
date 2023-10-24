package com.game.business.announcement;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.jeecg.modules.system.mapper.brazil.area.constants.BrazilConstants;
import org.jeecg.modules.system.mapper.brazil.area.dto.SysAnnouncementOutDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.text.ParseException;


@RestController
@RequestMapping("announcementSend")
@Api(tags = "获取消息列表")
public class AnnouncementSendController {

    @Resource
    private AnnouncementSendService announcementSendService;

    @ApiOperation(value = "获取未读邮件", notes = "获取邮件")
    @GetMapping("getPlayEmailUnreadList")
    public ProResult<?> getPlayEmailUnreadList(@ApiParam("页") Integer pageNo, @ApiParam("数量") Integer pageSize, String startTime, String endTime) throws ParseException {
        return ProResult.success(announcementSendService.getPlayEmailUnreadList(pageNo, pageSize, BrazilConstants.ES_TYPE_EMAIL, startTime, endTime));
    }

    @ApiOperation(value = "获取已读邮件", notes = "获取邮件")
    @GetMapping("getPlayEmailReadList")
    public ProResult<IPage<SysAnnouncementOutDto>> getPlayEmailReadList(@ApiParam("页") Integer pageNo, @ApiParam("数量") Integer pageSize, String startTime, String endTime) throws ParseException {
        return ProResult.success(announcementSendService.getPlayEmailReadList(pageNo, pageSize, BrazilConstants.ES_TYPE_EMAIL, startTime, endTime));
    }

    @ApiOperation(value = "获取未读系统消息", notes = "获取系统消息")
    @GetMapping("getPlayUnreadSystemList")
    public ProResult<?> getPlayUnreadSystemList(@ApiParam("页") Integer pageNo, @ApiParam("数量") Integer pageSize, String startTime, String endTime) throws ParseException {
        return ProResult.success(announcementSendService.getPlayEmailUnreadList(pageNo, pageSize, BrazilConstants.ES_TYPE_SYSTEM, startTime, endTime));
    }

    @ApiOperation(value = "获取已读系统消息", notes = "获取系统消息")
    @GetMapping("getPlayReadSystemList")
    public ProResult<IPage<SysAnnouncementOutDto>> getPlayReadSystemList(@ApiParam("页") Integer pageNo, @ApiParam("数量") Integer pageSize, String startTime, String endTime) throws ParseException {
        return ProResult.success(announcementSendService.getPlayEmailReadList(pageNo, pageSize, BrazilConstants.ES_TYPE_SYSTEM, startTime, endTime));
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
