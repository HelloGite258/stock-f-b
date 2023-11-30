package com.game.business.announcement;


import com.game.business.announcement.dto.PlayerNoticeOutDto;

import java.text.ParseException;

public interface AnnouncementSendService {

    void giftPackCollection(String id);

    PlayerNoticeOutDto getPlayEmailList(Integer pageNo, Integer pageSize, Integer type, Integer readFlag);

    void editById(String id);
}
