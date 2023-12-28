package com.game.business.playerProblemFeedback.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.business.playerProblemFeedback.dto.in.PlayerProblemFeedbackInOut;
import com.game.business.playerProblemFeedback.dto.out.PlayerProblemFeedbackDtoOut;
import com.game.utils.TimeQueryUtil;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * @author 13676
 * @date 2023/12/21
 */
@Mapper
public interface PlayerProblemFeedbackMapper {

    /**
     * 玩家反馈添加
     *
     * @param playerProblemFeedbackInOut 提交实体类
     * @param playerId                   玩家ID
     * @param costId                     玩家用户名
     * @param agentId                    代理ID
     * @param agentAccount               代理用户名
     */
    @Insert("insert into game_oc_player_problem_feedback(title,content,submission_time,processing_status," +
            "player_id,agent_id,player_account,agent_account) values(#{data.title},#{data.content},sysdate(),1,#{playerId},#{agentId},#{costId},#{agentAccount})")
    void playerProblemSubmit(@Param("data") PlayerProblemFeedbackInOut playerProblemFeedbackInOut,
                             @Param("playerId") Long playerId,
                             @Param("costId") String costId,
                             @Param("agentId") Long agentId,
                             @Param("agentAccount") String agentAccount);

    /**
     * 玩家反馈列表查询
     *
     * @param page      分页
     * @param playerId  玩家Id
     * @param agentId   代理
     * @param timeQuery 查询日期
     * @return 玩家反馈列表集合
     */
    @Select("select title,content,submission_time,processing_status,processing_time from game_oc_player_problem_feedback " +
            "where player_id = #{playerId} and agent_id = #{agentId} " +
            "and submission_time between concat(#{timeQuery.startTime}, ' 00:00:00') and concat(#{timeQuery.endTime}, ' 23:59:59')")
    IPage<PlayerProblemFeedbackDtoOut> playerProblemTabulation(Page<PlayerProblemFeedbackDtoOut> page, @Param("playerId") Long playerId, @Param("agentId") Long agentId, @Param("timeQuery") TimeQueryUtil.TimeQuery timeQuery);

    /**
     * 玩家反馈当日提交数量
     *
     * @param playerId  玩家Id
     * @param agentId   代理
     * @param timeQuery 查询日期
     * @return 玩家反馈当日提交数量
     */
    @Select("select count(1) from game_oc_player_problem_feedback " +
            "where player_id = #{playerId} and agent_id = #{agentId} " +
            "and submission_time between concat(#{timeQuery.startTime}, ' 00:00:00') and concat(#{timeQuery.endTime}, ' 23:59:59')")
    Long playerProblemCount(@Param("playerId") Long playerId, @Param("agentId") Long agentId, @Param("timeQuery") TimeQueryUtil.TimeQuery timeQuery);
}
