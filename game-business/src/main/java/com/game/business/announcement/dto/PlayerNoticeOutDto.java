package com.game.business.announcement.dto;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

@Data
public class PlayerNoticeOutDto {

    Integer unreadNum;

    IPage<PlayerNotice> noticeList;

}
