package com.game.business.welfareDeliveryLogs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.business.welfareDeliveryLogs.dto.WelfareDeliveryLogsInDto;
import com.game.business.welfareDeliveryLogs.dto.WelfareDeliveryLogsOutDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.system.entity.brazil.BrazilWelfareDeliveryLogsEntity;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface WelfareDeliveryLogsMapper extends BaseMapper<BrazilWelfareDeliveryLogsEntity> {

    IPage<WelfareDeliveryLogsOutDto> getMyWelfareReceive(@Param("objectPage") Page<Object> objectPage,
                                                         @Param("data") WelfareDeliveryLogsInDto welfareDeliveryLogsInDto,
                                                         @Param("playerId") Long playerId,@Param("startTime") String startTime,@Param("endTime") String endTime);

    /**
     * 查询玩家指定活动的领取记录list2
     * @param playerId
     * @param welfareType
     * @return
     */
    List<BrazilWelfareDeliveryLogsEntity> queryInviteWelfareList(Long playerId,Integer welfareType);



    List<BrazilWelfareDeliveryLogsEntity> queryInviteBaoxiangList(Long playerId,Integer welfareType);



    /**
     * 查询玩家指定活动的未领取记录list
     * @param playerId
     * @param welfareType
     * @param status
     * @return
     */
    List<Long> queryInviteWelfareStatusList(Long playerId,Integer welfareType,Integer status);

    /**
     * 查询是否领取过该活动奖励
     * @param playerId
     * @param welfareType
     * @param amount
     * @return
     */
    Integer queryClickRewardCount(Long playerId, Integer welfareType, BigDecimal amount);

}
