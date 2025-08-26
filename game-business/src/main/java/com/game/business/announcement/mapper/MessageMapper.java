package com.game.business.announcement.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.business.announcement.dto.PlayerNotice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

@Mapper
public interface MessageMapper {

    IPage<PlayerNotice> getPlayerMessage(Page<?> page, @Param("type") Integer type,
                                         @Param("readFlag") Integer readFlag,
                                         @Param("playerId") Long playerId,
                                         @Param("agentId") Long agentId);

    IPage<PlayerNotice> getAgentMessage(Page<?> page, @Param("type") Integer type,
                                         @Param("agentId") Long agentId);

    Integer getPlayerMessageUnReadNum(@Param("type") Integer type,
                                      @Param("playerId") Long playerId,
                                      @Param("agentId") Long agentId);

    Map<Integer, Long> getPlayerMessageTotalUnReadNum(@Param("playerId") Long playerId,
                                                      @Param("agentId") Long agentId);

}
