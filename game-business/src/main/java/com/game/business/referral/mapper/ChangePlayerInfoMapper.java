package com.game.business.referral.mapper;

import com.game.business.referral.dto.ChangePlayerOutDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ChangePlayerInfoMapper {

    ChangePlayerOutDto queryChangePlayerInfoCount(@Param("playerId")Long playerId, @Param("carouseType")Integer carouseType);

    Integer invitePlayerValidCount(@Param("playerId")Long playerId);


    /**
     * 邀请人数活动-是否已领取该奖励
     * @param playerId
     * @param rewardLevel
     * @return
     */
    Integer isClickReward(@Param("playerId") Long playerId, @Param("carouseType") Integer carouseType, @Param("rewardLevel") Integer rewardLevel);


    Integer isClickFroIp( @Param("carouseType") Integer carouseType, @Param("rewardLevel") Integer rewardLevel,@Param("ip")String ip);

}
