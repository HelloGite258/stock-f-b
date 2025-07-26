//package com.game.business.PopupAnnouncement;
//
//import com.game.common.annotation.token.PassToken;
//import com.game.config.ThreadLocalUserData;
//import com.game.enums.ServiceErrorCode;
//import com.game.err.ServiceBaseException;
//import com.game.utils.formatting.ProResult;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
//import org.jeecg.modules.system.mapper.brazil.area.entity.Announcement;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import javax.annotation.Resource;
//import java.util.List;
//
//
//@RestController
//@RequestMapping("popupAnnouncement")
//@Api(tags = "弹窗公告")
//public class PopupAnnouncementController {
//
//    @Resource
//    private PopupAnnouncementService popupAnnouncementService;
//
//    @GetMapping("popupAnnouncementConfig")
//    @ApiOperation(value = "弹窗公告列表", notes = "弹窗公告列表")
//    @PassToken
//    public ProResult<List<Announcement>> popupAnnouncementConfig() {
//        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
//        if (agentInfo == null) {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
//        }
//        return ProResult.success(popupAnnouncementService.popupAnnouncementConfig(agentInfo.getId()));
//    }
//}
