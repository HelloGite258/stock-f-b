package com.game.business.carouse;

import com.game.business.carouse.dto.out.GameCarouseInfoOutDto;

import java.util.List;

public interface GameCarouseInfoService {
    List<GameCarouseInfoOutDto> gameCarouseInfoList(Long agentId);

}
