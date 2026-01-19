package com.game.brazil.announcement.mapper;

import com.game.brazil.announcement.dto.PlayerNotice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;


@Mapper
public interface MessageMapper {

    List<PlayerNotice> getPlayerMessage(@Param("playerId") Long playerId,
                                        @Param("agentId") Long agentId);


    Integer getPlayerMessageUnReadNum(@Param("playerId") Long playerId,
                                      @Param("agentId") Long agentId);

    List<PlayerNotice> getAll(@Param("playerId") Long playerId,
                               @Param("agentId") Long agentId);
}
