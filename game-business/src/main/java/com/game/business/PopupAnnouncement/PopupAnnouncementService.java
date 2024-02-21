package com.game.business.PopupAnnouncement;


import com.YLZ.game.entity.area.Announcement;

import java.util.List;

public interface PopupAnnouncementService {
    List<Announcement> popupAnnouncementConfig(Long agentId);
}
