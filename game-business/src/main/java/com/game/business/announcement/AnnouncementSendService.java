package com.game.business.announcement;



import com.baomidou.mybatisplus.core.metadata.IPage;
import org.jeecg.modules.system.mapper.brazil.area.dto.SysAnnouncementOutDto;

import java.util.Map;

public interface AnnouncementSendService {

    void giftPackCollection(String id);

    Map getPlayEmailUnreadList(Integer pageNo, Integer pageSize,String esType);

    IPage<SysAnnouncementOutDto> getPlayEmailReadList(Integer pageNo, Integer pageSize, String esType);

    void editById(String id);
}
