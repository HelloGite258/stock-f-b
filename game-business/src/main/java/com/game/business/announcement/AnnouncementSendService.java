package com.game.business.announcement;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.game.business.announcement.dto.PlayerNotice;

import java.util.List;
import java.util.Map;

public interface AnnouncementSendService {

    void giftPackCollection(String id);

    IPage<PlayerNotice> getPlayEmailList(Integer pageNo, Integer pageSize, Integer type, Integer readFlag);

    Integer getPlayNotReadEmailNum(Integer type);

    void editById(String id);

    Map<Integer, Long> getPlayNotReadNum();
}
