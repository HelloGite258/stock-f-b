package com.game.brazil.son;

import com.game.brazil.son.dto.UserSonOutDto;
import com.game.brazil.son.dto.UserSonTypeOutDto;
import com.game.config.ThreadLocalUserData;
import com.game.utils.TimeQueryUtil;
import org.springframework.stereotype.Service;

@Service
public class UserSonServiceImpl implements UserSonService {

    @Override
    public UserSonOutDto getUserSon() {
        return new UserSonOutDto().setUser_id(ThreadLocalUserData.getUser().getPlayerId());
    }

    @Override
    public UserSonTypeOutDto getUserTypeSon(Integer type) {
        TimeQueryUtil.TimeQuery timeQuery = TimeQueryUtil.timeQuery(type);
        return new UserSonTypeOutDto();
    }
}
