package com.game.brazil.user.mapper;

import com.game.brazil.user.dto.UserInfoDto;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserLeverMapper {
    @Select("select statistical_time as create_time,reward_level as lever,operate_amount as money,welfare_type as type " +
            "from game_oc_welfare_distribution_log where player_id=#{playerId} and welfare_type=6 order by id desc ")
    @Results({@Result(property = "create_time", column = "create_time")})
    List<UserInfoDto> getLever(@Param("playerId") Long playerId);
}
