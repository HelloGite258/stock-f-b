package com.game.brazil.announcement;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.game.brazil.announcement.dto.PlayerNotice;

import java.util.Map;

public interface AnnouncementSendService {

    void giftPackCollection(String id, Long agentId);

    IPage<PlayerNotice> getPlayEmailList(Integer pageNo, Integer pageSize, Integer type, Integer readFlag);

    Integer getPlayNotReadEmailNum(Integer type);

    void editById(String id);

    Map<Integer, Long> getPlayNotReadNum();
}
