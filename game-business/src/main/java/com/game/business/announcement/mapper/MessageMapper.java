package com.game.business.announcement.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.business.announcement.dto.PlayerNotice;
import com.game.utils.TimeQueryUtil;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface MessageMapper {

    IPage<PlayerNotice> getPlayerMessage(Page<?> page, @Param("type") Integer type,
                                         @Param("searchDay") TimeQueryUtil.TimeQuery searchDay,
                                         @Param("readFlag") Integer readFlag,
                                         @Param("playerId") Long playerId,
                                         @Param("agentId") Long agentId);

    Integer getPlayerMessageUnReadNum(@Param("type") Integer type,
                                      @Param("searchDay") TimeQueryUtil.TimeQuery searchDay,
                                      @Param("playerId") Long playerId,
                                      @Param("agentId") Long agentId);

}
