package com.game.brazil.lever;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.brazil.user.dto.LeverDto;
import com.game.brazil.user.dto.UserInfoDto;
import com.game.brazil.user.dto.UserLeverDto;
import com.game.brazil.user.dto.UserLeverVipDto;
import com.game.brazil.user.mapper.UserLeverMapper;
import com.game.config.ThreadLocalUserData;
import com.game.utils.login.dto.PlayerRedisEntity;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerVipInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerVipInfoMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class BaseUserLeverServiceImpl implements BaseUserLeverService {

    @Resource
    private BrazilPlayerVipInfoMapper brazilPlayerVipInfoMapper;

    @Resource
    private UserLeverMapper userLeverMapper;

    @Override
    public UserLeverDto getVipLever() {
        UserLeverDto playerLeverDto = new UserLeverDto();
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
                playerLeverDto.setNeed_game(item.getLevelUpDepositAmount());
            }
            playerLeverDto.getLever_list().add(leverDto);
        });
        return playerLeverDto;

    }

    @Override
    public UserLeverVipDto getLever(Long userId) {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        List<UserInfoDto> userInfoDtoList = userLeverMapper.getLever(player.getPlayerId());
        UserLeverVipDto userLeverVipDto = new UserLeverVipDto();
        userLeverVipDto.setHistory(userInfoDtoList);
        userInfoDtoList.forEach(info -> {
            if (info.getMoney() != null) {
                userLeverVipDto.setTotal(userLeverVipDto.getTotal().add(info.getMoney()));
            }
        });
        return userLeverVipDto;
    }
}
