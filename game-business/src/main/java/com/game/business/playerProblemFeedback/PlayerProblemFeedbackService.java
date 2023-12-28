package com.game.business.playerProblemFeedback;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.game.business.playerProblemFeedback.dto.in.PlayerProblemFeedbackInOut;
import com.game.business.playerProblemFeedback.dto.out.PlayerProblemFeedbackDtoOut;

/**
 * @author 13676
 * @date 2023/12/21
 */
public interface PlayerProblemFeedbackService {
    /**
     * 玩家反馈提交
     *
     * @param playerProblemFeedbackInOut 提交实体类
     */
    void playerProblemSubmit(PlayerProblemFeedbackInOut playerProblemFeedbackInOut);


    /**
     * 玩家反馈提交列表
     *
     * @param pageNo   页
     * @param pageSize 码
     * @param searchDay 查询类型
     * @return 玩家提交列表
     */
    IPage<PlayerProblemFeedbackDtoOut> playerProblemTabulation(Integer pageNo, Integer pageSize, Integer searchDay);
}
