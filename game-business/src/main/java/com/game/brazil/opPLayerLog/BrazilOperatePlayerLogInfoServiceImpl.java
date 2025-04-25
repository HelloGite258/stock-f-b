package com.game.brazil.opPLayerLog;

import org.apache.commons.lang3.StringUtils;
import org.jeecg.modules.system.entity.brazil.BrazilOperatePlayerLogInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilOperatePlayerLogInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class BrazilOperatePlayerLogInfoServiceImpl implements BrazilOperatePlayerLogInfoService{
    @Autowired
    BrazilOperatePlayerLogInfoMapper brazilOperatePlayerLogInfoMapper;
    @Override
    public void createOperatePlayerLog(Long playerId, String sysUserId, String operateNotes, Integer operateType) {
        BrazilOperatePlayerLogInfo data=new BrazilOperatePlayerLogInfo();
        data.setPlayerId(playerId);
        data.setSysUserId(sysUserId);
        data.setOpNotes(operateNotes);
        data.setOpType(operateType);
        data.setCreateTime(new Date());
        brazilOperatePlayerLogInfoMapper.insert(data);
    }
}
