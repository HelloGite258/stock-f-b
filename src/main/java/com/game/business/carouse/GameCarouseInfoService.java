package com.game.business.carouse;

import com.game.business.carouse.dto.out.GameCarouseInfoOutDto;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

public interface GameCarouseInfoService {
    List<GameCarouseInfoOutDto> gameCarouseInfoList(HttpServletRequest servletRequest);

    GameCarouseInfoOutDto gameCarouseInfoById(Long id);
}
