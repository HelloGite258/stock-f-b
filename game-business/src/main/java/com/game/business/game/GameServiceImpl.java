package com.game.business.game;

import com.alibaba.fastjson.JSONObject;
import com.game.business.game.dto.GameBrandSelectListOutDto;
import com.game.business.game.dto.GameOrBrandDtoOut;
import com.game.business.game.dto.GetGameLinkInDto;
import com.game.business.game.dto.GetPgGameLinkReqDto;
import com.game.business.game.mapper.GameAgentGameMapper;
import com.game.business.game.mapper.GameCategoryGameMapper;
import com.game.common.constant.CacheConstant;
import com.game.common.constant.StaticConstant;
import com.game.config.PlayerRedisEntity;
import com.game.config.ThreadLocalUserData;
import com.game.err.ServiceException;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.jeecg.modules.brazil.base.constants.BaseConstants;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.jeecg.modules.system.entity.brazil.GameCategoryEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @author zsh
 */
@Service
@Slf4j
public class GameServiceImpl implements GameService {

    @Resource
    GameCategoryGameMapper gameCategoryGameMapper;

    @Resource
    GameAgentGameMapper gameAgentGameMapper;
    @Value("${game.pgBaseUrl}")
    String pgBsaeUrl;

/*    @Autowired(required = false) // 这个可以解决idea报错
    @Qualifier("restTemplateOfServe") // 表示根据名称来找bean
    private RestTemplate restTemplateOfServe;*/

    @Override
    public List<GameCategoryEntity> getGameCategoryList() {
        AgentInfo agent = ThreadLocalUserData.getAgent();
        return gameCategoryGameMapper.getGameCategoryList(agent.getId());
    }

    @Override
    public List<GameOrBrandDtoOut> getBrandList(Integer categoryId) {
        AgentInfo agent = ThreadLocalUserData.getAgent();
        return gameAgentGameMapper.getBrandList(agent.getId(), categoryId);
    }

    @Override
    public List<GameOrBrandDtoOut> getGameList(Integer categoryId, Integer brandId) {
        AgentInfo agent = ThreadLocalUserData.getAgent();
        return gameAgentGameMapper.getAgentGameList(agent.getId(), categoryId, brandId);
    }

    @Override
    public String getGameLink(GetGameLinkInDto dto, HttpServletRequest servletRequest) {
        PlayerRedisEntity player=ThreadLocalUserData.getUser();
        String url;
        switch (dto.getGameBrand()){
            case 2://获取pg游戏链接
                String reqUrl=pgBsaeUrl+"/url/getPgUrl";
                OkHttpClient.Builder builder =
                        new OkHttpClient.Builder()
                                .callTimeout(300, TimeUnit.SECONDS);
                GetPgGameLinkReqDto reqDto=new GetPgGameLinkReqDto();
                reqDto.setPlayerId(player.getPlayerId());
                reqDto.setAid(player.getAgentId());
                reqDto.setGameCode(dto.getGameCode());
                reqDto.setLanguage(dto.getLanguage());
                RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"),JSONObject.toJSONString(reqDto));
                Request request = new Request.Builder()
                        .url(reqUrl)
                        .addHeader(StaticConstant.X_ACCESS_TOKEN,servletRequest.getHeader("X-T"))
                        .post(body)
                        .build();
                OkHttpClient client = builder.build();
                JSONObject result;
                try (Response response = client.newCall(request).execute()) {
                    String str = Objects.requireNonNull(response.body()).string();
                    result=JSONObject.parseObject(str);
                } catch(IOException e){
                    log.error(e.getMessage(),e);
                    throw new ServiceException("System error!");
                }
                if(!result.getBoolean("success")){
                    throw new ServiceException(result.getString("message"));
                }
                url=result.getJSONObject("result").getString("pgUrl");
                break;
            default:
                throw new ServiceException("Invaild game!");
        }
        return url;
    }

    @Override
    @Cacheable(value = CacheConstant.API_GAME_BRAND_SELECT_LIST_CACHE,key="1")
    public List<GameBrandSelectListOutDto> queryBrandSelectList() {
        return gameAgentGameMapper.queryBrandSelectList();
    }
}
