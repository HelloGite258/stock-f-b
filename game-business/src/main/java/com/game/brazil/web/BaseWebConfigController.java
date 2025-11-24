package com.game.brazil.web;

import com.game.brazil.game.dto.HomeGameViewBaseDto;
import com.game.brazil.user.dto.GameBaseSetOutDto;
import com.game.brazil.user.dto.MusicDto;
import com.game.brazil.user.dto.NoticeDto;
import com.game.brazil.user.dto.VipBottom;
import com.game.common.annotation.token.PassOrigin;
import com.game.common.annotation.token.PassToken;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/user")
public class BaseWebConfigController {

    @Resource
    private BaseWebConfigService webConfigService;

    @PassToken
    @GetMapping("/gameBaseSet")
    @ApiOperation(value = "活动弹窗", notes = "活动弹窗")
    public ProResult<GameBaseSetOutDto> getGameBaseSet() {
        return ProResult.success(webConfigService.getGameBaseSet());
    }

    @PassToken
    @PostMapping("/gameView")
    @ApiOperation(value = "首页游戏布局", notes = "首页游戏布局")
    public ProResult<?> gameView() {
        return ProResult.success(webConfigService.gameView(null));
    }

    @PassToken
    @PostMapping("/gameView2")
    @ApiOperation(value = "首页游戏布局", notes = "首页游戏布局")
    public ProResult<?> gameView2() {
        return ProResult.success(webConfigService.gameView2());
    }

    @PassToken
    @GetMapping("/gameViewOffice")
    @ApiOperation(value = "首页游戏布局-后台", notes = "首页游戏布局-后台")
    @PassOrigin
    public HomeGameViewBaseDto gameViewOffice(@RequestParam Long siteId) {
        return webConfigService.gameView(siteId);
    }

    @PassToken
    @PostMapping("/gameBaseSet")
    @ApiOperation(value = "公告", notes = "公告")
    public ProResult<List<NoticeDto>> postGameBaseSet() {
        return ProResult.success(webConfigService.postGameBaseSet());
    }

    @GetMapping("/gameBaseSet/vipBottom")
    @ApiOperation(value = "VIP底部", notes = "VIP底部")
    public ProResult<List<VipBottom>> getVipBottom() {
        return ProResult.success(webConfigService.getVipBottom());
    }

    @PassToken
    @GetMapping("/music")
    @ApiOperation(value = "播放音乐", notes = "播放音乐")
    public ProResult<List<MusicDto>> getMusic() {
        List<MusicDto> list = new ArrayList<>();
        MusicDto music = new MusicDto();
        music.setId(1L);
        music.setName("Mariah Carey - Without You");
        music.setFile("temp/MariahCarey-Witc69e710c2467f18f2d539d1f10f9f396bef715cf.mp3");
        music.setWeigh(1);
        list.add(music);

        music = new MusicDto();
        music.setId(2L);
        music.setName("Nicky Jam _ Will Smith _ Era Istrefi - Live It Up (Official Song 2018 FIFA World Cup Russia)");
        music.setFile("temp/NickyJam_WillSm72d5618f51489a5787aa73937995b54ecad8c130.mp3");
        music.setWeigh(2);
        list.add(music);

        music = new MusicDto();
        music.setId(3L);
        music.setName("Sexy Love");
        music.setFile("temp/SexyLove6abb61f8add140c8b2c0fc1919c7060061606a94.mp3");
        music.setWeigh(3);
        list.add(music);

        music = new MusicDto();
        music.setId(4L);
        music.setName("Shakira - 6.Waka Waka");
        music.setFile("temp/Shakira-6.WakaW6bd5a13e31f50cb084037190f08d498bd79faf48.mp3");
        music.setWeigh(4);
        list.add(music);
        return ProResult.success(list);
    }
}
