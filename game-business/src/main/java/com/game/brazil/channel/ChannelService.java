package com.game.brazil.channel;

import com.game.brazil.channel.dto.ChannelUpInDto;
import com.game.brazil.channel.dto.ChannelOutDto;

import java.util.List;

public interface ChannelService {
    List<ChannelOutDto> addOrder();

    String topUp(Integer id, ChannelUpInDto channelInDto);

    String topUp2(Integer id, ChannelUpInDto channelInDto);
}
