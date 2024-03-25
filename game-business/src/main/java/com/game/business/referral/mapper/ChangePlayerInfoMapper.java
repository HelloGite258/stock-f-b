package com.game.business.referral.mapper;

import com.game.business.referral.dto.ChangePlayerOutDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

@Mapper
public interface ChangePlayerInfoMapper {

    ChangePlayerOutDto queryChangePlayerInfoCount(@Param("playerId") Long playerId, @Param("carouseType") Integer carouseType, @Param("referralPlayerBetNum") BigDecimal referralPlayerBetNum,@Param("sumDate") String sumDate);

    Integer invitePlayerValidCount(@Param("playerId") Long playerId, @Param("referralPlayerBetNum") BigDecimal referralPlayerBetNum, @Param("sumDate") String sumDate);


    /**
     * 邀请人数活动-是否已领取该奖励
     *
     * @param playerId
     * @param rewardLevel
     * @return
     */
    Integer isClickReward(@Param("playerId") Long playerId, @Param("carouseType") Integer carouseType, @Param("rewardLevel") Integer rewardLevel, @Param("statisticalDate") String statisticalDate);


    Integer isClickFroIp(@Param("carouseType") Integer carouseType, @Param("rewardLevel") Integer rewardLevel, @Param("ip") String ip, @Param("statisticalDate") String statisticalDate);

}
