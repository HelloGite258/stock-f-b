package com.game.brazil.player;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.brazil.player.dto.LeverDto;
import com.game.brazil.player.dto.PlayerInfo;
import com.game.brazil.player.dto.PlayerLeverDto;
import com.game.config.ThreadLocalUserData;
import com.game.utils.login.dto.PlayerRedisEntity;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerVipInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerVipInfoMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author 13676
 * @date 2025/4/6
 */
@Service
public class PlayerLeverServiceImpl implements PlayerLeverService {

    @Resource
    private BrazilPlayerVipInfoMapper brazilPlayerVipInfoMapper;

    @Override
    public PlayerLeverDto getVipLever() {
        PlayerLeverDto playerLeverDto = new PlayerLeverDto();
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        List<BrazilPlayerVipInfo> vipInfo = brazilPlayerVipInfoMapper.selectList(
                new LambdaQueryWrapper<BrazilPlayerVipInfo>()
                        .eq(BrazilPlayerVipInfo::getAgentId, player.getAgentId()));
        Integer vipLever;
        if (player.getPlayerInfo().getStatus() != null) {
            vipLever = player.getPlayerInfo().getStatus() + 1;
        } else {
            vipLever = 1;
        }
        vipInfo.forEach(item -> {
            LeverDto leverDto = new LeverDto();
            leverDto.setId(item.getId());
            leverDto.setVip_lever(item.getVipLevel());
            leverDto.setNeed_game(item.getLevelUpDepositAmount());
            leverDto.setWeek_send(item.getWeeklyAmount());
            leverDto.setMonth_send(item.getMonthlyAmount());
            if (item.getVipLevel().equals(vipLever)) {
                playerLeverDto.setNext_lever(leverDto);
            }
            playerLeverDto.getLever_list().add(leverDto);
        });
        playerLeverDto.setNeed_game(player.getPlayerInfo().getTotalwater());
        return playerLeverDto;
    }

    @Override
    public PlayerInfo getGameUser() {
        return null;
    }
}
