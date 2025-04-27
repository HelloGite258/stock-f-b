package com.game.brazil.game;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.brazil.game.dto.GameInfoDto;
import com.game.brazil.game.dto.GiftOutDto;
import com.game.brazil.game.dto.UserInviteConfigDto;
import com.game.brazil.game.dto.UserInviteParamConfigDto;
import com.game.business.carouse.mapper.GameCarouseInfoMapper;
import com.game.business.game.brand.GameBrandService;
import com.game.business.referral.ChangePlayerInfoService;
import com.game.business.referral.dto.InviteConfigDto;
import com.game.common.constant.StaticConstant;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.err.ServiceException;
import com.game.utils.StringUtils;
import com.game.utils.login.dto.PlayerRedisEntity;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.system.entity.brazil.BrazilGameCarouseInfo;
import org.jeecg.modules.system.entity.brazil.GameInfoSwitchingEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.*;

@Slf4j
@Service
public class UserGameServiceImpl implements UserGameService {

    @Value("${game.brGameBaseUrl}")
    private String brGameBaseUrl;

    @Resource
    private GameBrandService gameBrandService;

    @Resource
    private GameCarouseInfoMapper gameCarouseInfoMapper;

    @Resource
    private ChangePlayerInfoService changePlayerInfoService;

    @Autowired(required = false) // 这个可以解决idea报错
    @Qualifier("restTemplateOfServe") // 表示根据名称来找bean
    private RestTemplate restTemplateOfServe;

    @Override
    public List<GameInfoDto> getGameSlotList() {
        //获取列表
        return gameBrandService.getBrBrandList(ThreadLocalUserData.getAgent().getId());
    }

    @Override
    public List<GameInfoDto> getGameTypeList(String playType) {
        if (playType.equals("Slots")) {
            return getGameSlotList();
        } else {
            return gameBrandService.getBrBrandList(ThreadLocalUserData.getAgent().getId(), playType);
        }
    }

    @Override
    public List<GiftOutDto> getGift() {
        List<GiftOutDto> list = new ArrayList<>();
        List<BrazilGameCarouseInfo> bannerChartConfigs = gameCarouseInfoMapper.selectList(new LambdaQueryWrapper<BrazilGameCarouseInfo>()
                .eq(BrazilGameCarouseInfo::getAgentId, ThreadLocalUserData.getAgent().getId())
                .eq(BrazilGameCarouseInfo::getAvailable, true)
                .orderByAsc(BrazilGameCarouseInfo::getSort));
        if (bannerChartConfigs != null && !bannerChartConfigs.isEmpty()) {
            for (BrazilGameCarouseInfo bar : bannerChartConfigs) {
                GiftOutDto gift = new GiftOutDto();
                gift.setId(Long.valueOf(bar.getActivityType()));
                gift.setImage(bar.getImgUrl());
                gift.setTitle(bar.getActivityName());
                gift.setUrl(bar.getDescription());
                gift.setWeigh(bar.getSort());
                list.add(gift);
            }
        }
        return list;
    }

    @Override
    public String gameUrl(GameInfoDto gameInfoDto) throws UnknownHostException {
        //禁止游戏判断
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        if (player.getPlayerInfo().getGameStatus()) {
            throw new ServiceException("You have been banned from the game!");
        }
        GameInfoSwitchingEntity gameInfoSwitchingEntity = gameBrandService.queryGameSwitchingInfo(ThreadLocalUserData.getAgent().getId(),
                gameInfoDto.getGame_code(),
                gameInfoDto.getId());
        if (gameInfoSwitchingEntity != null) {
            gameInfoDto.setGame_code(gameInfoSwitchingEntity.getGameId());
        }
        return getGameUrl(gameInfoDto);
    }

    @Override
    public UserInviteConfigDto getInvite() {
        UserInviteConfigDto userInviteConfigDto = new UserInviteConfigDto();
        InviteConfigDto inviteConfigDto = changePlayerInfoService.queryInviteCarouseConfigList();

        if (inviteConfigDto != null) {
            userInviteConfigDto.setDepositSum(inviteConfigDto.getDepositSum());

            userInviteConfigDto.setTotalSum(inviteConfigDto.getTotalSum());
            inviteConfigDto.getRewardList().forEach(rewardDto -> {
                UserInviteParamConfigDto userInviteParamConfigDto = new UserInviteParamConfigDto();
                userInviteParamConfigDto.setId(rewardDto.getInviteNum());
                userInviteParamConfigDto.setOpen(rewardDto.getRewardStatus());
                userInviteParamConfigDto.setPrize(rewardDto.getRewardMoney());
                userInviteParamConfigDto.setNum(rewardDto.getInviteNum());
                userInviteConfigDto.getData().add(userInviteParamConfigDto);
            });
        }
        return userInviteConfigDto;
    }

    @Override
    public void getInvite(Integer inviteNum, HttpServletRequest request) {
        changePlayerInfoService.getInviteCarouseReward(inviteNum, request);
    }

    private String getGameUrl(GameInfoDto dto) throws UnknownHostException {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        JSONObject reqDto = new JSONObject();
        reqDto.put("gameId", dto.getGame_code());
        if (!ThreadLocalUserData.getUserIp().equals("0:0:0:0:0:0:0:1")) {
            reqDto.put("ip", ThreadLocalUserData.getUserIp());
        } else {
            reqDto.put("ip", InetAddress.getLocalHost().getHostAddress());
        }
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add(StaticConstant.X_ACCESS_TOKEN, player.getToken());
        //添加
        HttpEntity entity = new HttpEntity(reqDto, httpHeaders);
        ResponseEntity<JSONObject> response = restTemplateOfServe.postForEntity(brGameBaseUrl + "/br/getGameLink", entity, JSONObject.class);
        JSONObject result = response.getBody();
        if (!result.getBoolean("success")) {
            throw new ServiceException(result.getString("message"));
        }
        if (StringUtils.isEmpty(result.getString("result"))) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1108);
        }
        return result.getString("result");
    }

}
