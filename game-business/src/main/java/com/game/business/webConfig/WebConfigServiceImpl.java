package com.game.business.webConfig;

import com.YLZ.game.constants.CacheConstant;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.util.BeanUtil;
import com.game.business.webConfig.dto.out.MaintainConfigOutDto;
import com.game.business.webConfig.dto.out.WebConfigOutDto;
import com.game.business.webConfig.dto.out.WebNavigationButtonInfoOutDto;
import com.game.business.webConfig.mapper.WebConfigMapper;
import com.game.config.ThreadLocalUserData;
import com.game.utils.RedisUtil;
import org.jeecg.modules.system.entity.brazil.BrazilWebNavigationButtonInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilWebNavigationButtonInfoMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class WebConfigServiceImpl implements WebConfigService{

    @Resource
    private WebConfigMapper webConfigMapper;

    @Resource
    private BrazilWebNavigationButtonInfoMapper brazilWebNavigationButtonInfoMapper;

    @Resource
    private RedisUtil redisUtil;


    @Override
    @Cacheable(value = CacheConstant.API_WEB_CONFIG_CACHE,key="#agentId",unless = "#result == null or #result.size()==0 " )
    public Map<String,WebConfigOutDto> webConfigList(Long agentId) {
        List<WebConfigOutDto> list=webConfigMapper.webConfigList(agentId);
        Map<String,WebConfigOutDto> map=new HashMap<>();
        list.forEach(item->{
            map.put(item.getKey(),item);
        });
        List<WebNavigationButtonInfoOutDto> webNavigationButtonInfoOutDtoList=queryWebNavigationButtonInfo(agentId);
        String key="WEB_NAVIGATION_BUTTON";
        if(webNavigationButtonInfoOutDtoList!=null && webNavigationButtonInfoOutDtoList.size()>0){
            WebConfigOutDto dto=new WebConfigOutDto();
            dto.setKey(key);
            dto.setValue(JSONObject.toJSONString(webNavigationButtonInfoOutDtoList));
            dto.setConfigType(1);
            map.put(key,dto);
        }
        return map;
    }

    @Override
    public List<WebNavigationButtonInfoOutDto> queryWebNavigationButtonInfo(Long agentId) {
        //Long agentId= ThreadLocalUserData.getAgent().getSiteId();
        List<WebNavigationButtonInfoOutDto> outList=new ArrayList<>();
        Object obj=redisUtil.get(CacheConstant.BRAZIL_WEB_NAVIGATION_BUTTON_INFO+agentId);
        List<BrazilWebNavigationButtonInfo> list=null;
        if(obj!=null){
            list= JSONArray.parseArray(obj.toString(),BrazilWebNavigationButtonInfo.class);
        }else{
            BrazilWebNavigationButtonInfo data=new BrazilWebNavigationButtonInfo();
            data.setAgentId(agentId);
            list=brazilWebNavigationButtonInfoMapper.queryList(data);
            if(list!=null && list.size()>0){
                redisUtil.set(CacheConstant.BRAZIL_WEB_NAVIGATION_BUTTON_INFO+agentId, JSONObject.toJSONString(list));
            }
        }
        if(list!=null && list.size()>0){
            for (BrazilWebNavigationButtonInfo data : list) {
                if(data.getAvailable()){
                    WebNavigationButtonInfoOutDto dto=new WebNavigationButtonInfoOutDto();
                    BeanUtils.copyProperties(data,dto);
                    outList.add(dto);
                }
            }
        }
        return outList;
    }

    final  String maintainCacheKey="FB:MAINTAIN";

    @Override
    public MaintainConfigOutDto queryMaintainData() {
        Object object=redisUtil.get(maintainCacheKey);
        MaintainConfigOutDto data=new MaintainConfigOutDto();
        if(object!=null){
            data=JSONObject.parseObject(object.toString(),MaintainConfigOutDto.class);
        }
        return data;
    }

    @Override
    public void changeMaintainData(MaintainConfigOutDto data) {
        redisUtil.set(maintainCacheKey,JSONObject.toJSONString(data));
    }

}
