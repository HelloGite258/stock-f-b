package com.game.brazil.channel;

import com.game.brazil.channel.dto.ChannelUpInDto;
import com.game.brazil.channel.dto.ChannelOutDto;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/user")
public class ChannelController {

    @Resource
    private ChannelService channelService;

    @GetMapping("/addOrder")
    @ApiOperation(value = "充值渠道", notes = "充值渠道")
    public ProResult<List<ChannelOutDto>> addOrder() {
        return ProResult.success(channelService.addOrder());
    }

    @PutMapping("/addOrder/{id}")
    @ApiOperation(value = "充值", notes = "充值")
    public ProResult<?> topUp(@PathVariable("id") Integer id, @RequestBody ChannelUpInDto channelInDto) {
        return ProResult.success(channelService.topUp(id, channelInDto));
    }

    @PutMapping("/addOrder2/{id}")
    @ApiOperation(value = "充值", notes = "充值")
    public ProResult<?> topUp2(@PathVariable("id") Integer id, @RequestBody ChannelUpInDto channelInDto) {
        return ProResult.success(channelService.topUp2(id, channelInDto));
    }

}

