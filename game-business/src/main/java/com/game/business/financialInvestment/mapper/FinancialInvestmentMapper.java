package com.game.business.financialInvestment.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;

@Mapper
public interface FinancialInvestmentMapper {
    @Insert("insert into game_oc_financial_investment_log(agent_id,player_id,player_account,financial_id,collection_amount," +
            "collection_type,collection_ip,collection_time) " +
            "values (#{agentId},#{playerId},#{playerAccount},#{financialId},#{collectionAmount},#{collectionType},#{collectionIp},now())")
    void addPlayerCollectionRecord(@Param("agentId") Long agentId,
                                   @Param("playerId") Long playerId,
                                   @Param("playerAccount") String playerAccount,
                                   @Param("financialId") Long financialId,
                                   @Param("collectionAmount") BigDecimal collectionAmount,
                                   @Param("collectionType") Integer collectionType,
                                   @Param("collectionIp") String collectionIp);

    @Select("select count(1) from game_oc_financial_investment_log where " +
            "financial_id=#{financialId} and collection_type=#{collectionType}")
    Integer getPlayerCollectionRecord(@Param("financialId") Long financialId,
                                      @Param("collectionType") Integer collectionType);

    @Select("select count(1) from game_oc_financial_investment_log where " +
            "agent_id=#{agentId} and collection_type=#{collectionType} and collection_ip = #{collectionIp}")
    Integer getIpCollectionRecord(@Param("agentId") Long agentId,
                                  @Param("collectionType") Integer collectionType,
                                  @Param("collectionIp") String collectionIp);
}
