package com.game.business.announcement;


import com.baomidou.mybatisplus.core.metadata.IPage;
import org.jeecg.modules.system.mapper.brazil.area.dto.SysAnnouncementOutDto;

import java.text.ParseException;
import java.util.Map;

public interface AnnouncementSendService {

    void giftPackCollection(String id);

    Map getPlayEmailUnreadList(Integer pageNo, Integer pageSize, String esType, String startTime, String endTime) throws ParseException;

    IPage<SysAnnouncementOutDto> getPlayEmailReadList(Integer pageNo, Integer pageSize, String esType, String startTime, String endTime) throws ParseException;

    void editById(String id);
}
