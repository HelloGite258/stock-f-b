package com.game.brazil.son;

import com.game.brazil.son.dto.UserSonInDto;
import com.game.brazil.son.dto.UserSonOutDto;
import com.game.brazil.son.dto.UserSonTotal;
import com.game.brazil.son.dto.UserSonTypeOutDto;

public interface UserSonService {

    UserSonOutDto getUserSon();

    UserSonTypeOutDto getUserTypeSon(Integer type);

    UserSonTotal getUserTypeSon(Long id, UserSonInDto userSonInDto);

    void getAgentReward();
}
