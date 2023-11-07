package com.game.business.welfareDeliveryLogs;

import com.game.HashFbApiApplication;
import com.game.config.PlayerRedisEntity;
import com.game.config.ThreadLocalUserData;
import org.jeecg.modules.system.dto.QueryPlayerPageListOutDto;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerInfoMapper;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,classes = HashFbApiApplication.class)
public class WelfareDeliveryLogsServiceTest {

    @Resource
    private WelfareDeliveryLogsService welfareDeliveryLogsService;

    @Resource
    private BrazilPlayerInfoMapper brazilPlayerInfoMapper;
    @Test
    public void clickWelfareReceiveTest(){
        QueryPlayerPageListOutDto playerInfo = new QueryPlayerPageListOutDto();
        PlayerRedisEntity playerRedisEntity = new PlayerRedisEntity();
        playerRedisEntity.setPlayerId(581510L);
        playerRedisEntity.setIp("127.0.0.1");
        playerRedisEntity.setCurrency("BRI");
        playerRedisEntity.setAgentId(25L);
        playerRedisEntity.setCustId("cs_lw3");
        playerRedisEntity.setVCustId("25_cs_lw3");
        playerInfo.setStatus(0);
        playerRedisEntity.setPlayerInfo(playerInfo);
        AgentInfo agentInfo = new AgentInfo();
        agentInfo.setId(25L);
        ThreadLocalUserData.setAgent(agentInfo);
        ThreadLocalUserData.setUser(playerRedisEntity);
        welfareDeliveryLogsService.clickWelfareReceive(42L);
    }

}
