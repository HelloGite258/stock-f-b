package com.game.business.welfareDeliveryLogs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.business.welfareDeliveryLogs.dto.WelfareDeliveryLogsInDto;
import com.game.business.welfareDeliveryLogs.dto.WelfareDeliveryLogsOutDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.system.entity.brazil.BrazilWelfareDeliveryLogsEntity;

import java.util.List;

@Mapper
public interface WelfareDeliveryLogsMapper extends BaseMapper<BrazilWelfareDeliveryLogsEntity> {

    IPage<WelfareDeliveryLogsOutDto> getMyWelfareReceive(@Param("objectPage") Page<Object> objectPage,
                                                         @Param("data") WelfareDeliveryLogsInDto welfareDeliveryLogsInDto,
                                                         @Param("playerId") Long playerId,@Param("startTime") String startTime,@Param("endTime") String endTime);

    /**
     * 查询玩家指定活动的领取记录list
     * @param playerId
     * @param welfareType
     * @return
     */
    List<BrazilWelfareDeliveryLogsEntity> queryInviteWelfareList(Long playerId,Integer welfareType,String statisticalDate);


    /**
     * 查询玩家指定活动的未领取记录list
     * @param playerId
     * @param welfareType
     * @param status
     * @return
     */
    List<Long> queryInviteWelfareStatusList(Long playerId,Integer welfareType,Integer status);

}
