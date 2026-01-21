package com.game.brazil.announcement;

import com.game.brazil.announcement.dto.PlayerNotice;

import java.util.List;

public interface AnnouncementSendService {

    List<PlayerNotice> getPlayEmailList();

    Integer getPlayNotReadEmailNum();

    void editById(String id);

    void editAll();

    List<PlayerNotice> getPlatformAnnouncementList();
}
