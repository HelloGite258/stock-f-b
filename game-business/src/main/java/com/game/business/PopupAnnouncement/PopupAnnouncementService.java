package com.game.business.PopupAnnouncement;

import org.jeecg.modules.system.mapper.brazil.area.entity.Announcement;

import java.util.List;

public interface PopupAnnouncementService {
    List<Announcement> popupAnnouncementConfig(Long agentId);
}
