package com.game.brazil.opPLayerLog;

public interface BrazilOperatePlayerLogInfoService {
    /**
     * 创建操作玩家数据log
     * @param playerId    为空标识操作所有用户（被操作者ID）
     * @param sysUserId       为空本接口自动获取（操作者ID）
     * @param operateNotes      可为空（备注信息）
     * @param operateType       不可为空（操作类型-赋值静态类IdaCommonConstant的信息）
     */
    void createOperatePlayerLog(Long playerId, String sysUserId, String operateNotes, Integer operateType);

}
