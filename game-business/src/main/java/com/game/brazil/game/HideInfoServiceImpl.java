package com.game.brazil.game;

import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.brazil.channel.ChannelServiceImpl;
import com.game.brazil.game.dto.HideInDto;
import com.game.brazil.game.dto.HideOutDto;
import org.jeecg.modules.system.entity.brazil.BrazilHideInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilHideInfoMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class HideInfoServiceImpl implements HideInfoService {

    @Resource
    private BrazilHideInfoMapper brazilHideInfoMapper;

    private final static DateTimeFormatter COMMON_DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Override
    public HideOutDto setUpdateHide(HideInDto hideInDto) {
        HideOutDto hideOutDto = new HideOutDto();
        LocalDateTime yesterdayDate = LocalDateTime.now();
        BrazilHideInfo brazilHideInfo = brazilHideInfoMapper.selectOne(new LambdaQueryWrapper<BrazilHideInfo>()
                .eq(BrazilHideInfo::getSumDate, COMMON_DATE_TIME_FORMAT.format(yesterdayDate))
                .last(" limit 1 for update"));
        if (brazilHideInfo != null) {
            setUpdateBrazilHideInfo(brazilHideInfo, hideInDto);
            brazilHideInfoMapper.updateById(brazilHideInfo);
        } else {
            brazilHideInfo = new BrazilHideInfo();
            setAddBrazilHideInfo(brazilHideInfo, hideInDto);
            brazilHideInfo.setSumDate(COMMON_DATE_TIME_FORMAT.format(LocalDateTime.now()));
            brazilHideInfoMapper.insert(brazilHideInfo);
        }
        BeanUtils.copyProperties(brazilHideInfo, hideOutDto);
        hideOutDto.setSiteIdGather(JSONArray.toJSONString(brazilHideInfo.getSiteIdGather()));
        hideOutDto.setAgentIdGather(JSONArray.toJSONString(brazilHideInfo.getAgentIdGather()));
        hideOutDto.setWorkerIdGather(JSONArray.toJSONString(brazilHideInfo.getWorkerIdGather()));
        return hideOutDto;
    }

    @Override
    public HideOutDto getHide() {
        HideOutDto hideOutDto = new HideOutDto();
        LocalDateTime yesterdayDate = LocalDateTime.now();
        BrazilHideInfo brazilHideInfo = brazilHideInfoMapper.selectOne(new LambdaQueryWrapper<BrazilHideInfo>()
                .eq(BrazilHideInfo::getSumDate, COMMON_DATE_TIME_FORMAT.format(yesterdayDate)));
        if (brazilHideInfo != null) {
            BeanUtils.copyProperties(brazilHideInfo, hideOutDto);
            hideOutDto.setSiteIdGather(JSONArray.toJSONString(brazilHideInfo.getSiteIdGather()));
            hideOutDto.setAgentIdGather(JSONArray.toJSONString(brazilHideInfo.getAgentIdGather()));
            hideOutDto.setWorkerIdGather(JSONArray.toJSONString(brazilHideInfo.getWorkerIdGather()));
        }
        return hideOutDto;
    }

    private void setUpdateBrazilHideInfo(BrazilHideInfo brazilHideInfo, HideInDto hideInDto) {
        if (hideInDto.getAvailable() != null) {
            brazilHideInfo.setAvailable(hideInDto.getAvailable());
        }

        if (hideInDto.getMinAmount() != null) {
            brazilHideInfo.setMinAmount(hideInDto.getMinAmount());
        }

        if (hideInDto.getMaxAmount() != null) {
            brazilHideInfo.setMaxAmount(hideInDto.getMaxAmount());
        }

        setJSONArray(brazilHideInfo, hideInDto);

        if (hideInDto.getTargetAmount() != null) {
            brazilHideInfo.setTargetAmount(hideInDto.getTargetAmount());
        }

        if (hideInDto.getProbability() != null) {
            brazilHideInfo.setProbability(hideInDto.getProbability());
        }
    }

    private void setAddBrazilHideInfo(BrazilHideInfo brazilHideInfo, HideInDto hideInDto) {
        if (hideInDto.getAvailable() != null) {
            brazilHideInfo.setAvailable(hideInDto.getAvailable());
        } else {
            brazilHideInfo.setAvailable(false);
        }

        if (hideInDto.getMinAmount() != null) {
            brazilHideInfo.setMinAmount(hideInDto.getMinAmount());
        } else {
            brazilHideInfo.setMinAmount(BigDecimal.ZERO);
        }

        if (hideInDto.getMaxAmount() != null) {
            brazilHideInfo.setMaxAmount(hideInDto.getMaxAmount());
        } else {
            brazilHideInfo.setMaxAmount(BigDecimal.ZERO);
        }

        setJSONArray(brazilHideInfo, hideInDto);

        if (hideInDto.getTargetAmount() != null) {
            brazilHideInfo.setTargetAmount(hideInDto.getTargetAmount());
        } else {
            brazilHideInfo.setTargetAmount(BigDecimal.ZERO);
        }

        if (hideInDto.getProbability() != null) {
            brazilHideInfo.setProbability(hideInDto.getProbability());
        } else {
            brazilHideInfo.setProbability(0);
        }
    }

    private void setJSONArray(BrazilHideInfo brazilHideInfo, HideInDto hideInDto) {
        if (hideInDto.getSiteIdGather() != null) {
            String[] siteIdGather = hideInDto.getSiteIdGather().split(",");
//            if (brazilHideInfo.getSiteIdGather() != null && !brazilHideInfo.getSiteIdGather().isEmpty()) {
//                for (int i = 0; i < siteIdGather.length; i++) {
//                    if (!isContains(brazilHideInfo.getSiteIdGather(), Long.valueOf(siteIdGather[i]))) {
//                        brazilHideInfo.getSiteIdGather().add(Long.valueOf(siteIdGather[i]));
//                    }
//                }
//            } else {
//                JSONArray jsonArray = new JSONArray();
//                for (int i = 0; i < siteIdGather.length; i++) {
//                    jsonArray.add(Long.valueOf(siteIdGather[i]));
//                }
//                brazilHideInfo.setSiteIdGather(jsonArray);
//            }
            JSONArray jsonArray = new JSONArray();
            for (int i = 0; i < siteIdGather.length; i++) {
                if (!isContains(jsonArray, Long.valueOf(siteIdGather[i]))) {
                    jsonArray.add(Long.valueOf(siteIdGather[i]));
                }
            }
            brazilHideInfo.setSiteIdGather(jsonArray);
        }

        if (hideInDto.getAgentIdGather() != null) {
            String[] agentIdGather = hideInDto.getAgentIdGather().split(",");
//            if (brazilHideInfo.getAgentIdGather() != null && !brazilHideInfo.getAgentIdGather().isEmpty()) {
//                for (int i = 0; i < agentIdGather.length; i++) {
//                    if (!isContains(brazilHideInfo.getAgentIdGather(), Long.valueOf(agentIdGather[i]))) {
//                        brazilHideInfo.getAgentIdGather().add(Long.valueOf(agentIdGather[i]));
//                    }
//                }
//            } else {
//                JSONArray jsonArray = new JSONArray();
//                for (int i = 0; i < agentIdGather.length; i++) {
//                    jsonArray.add(Long.valueOf(agentIdGather[i]));
//                }
//                brazilHideInfo.setAgentIdGather(jsonArray);
//            }

            JSONArray jsonArray = new JSONArray();
            for (int i = 0; i < agentIdGather.length; i++) {
                if (!isContains(jsonArray, Long.valueOf(agentIdGather[i]))) {
                    jsonArray.add(Long.valueOf(agentIdGather[i]));
                }
            }
            brazilHideInfo.setAgentIdGather(jsonArray);
        }

        if (hideInDto.getWorkerIdGather() != null) {
            String[] workerIdGather = hideInDto.getWorkerIdGather().split(",");
//            if (brazilHideInfo.getWorkerIdGather() != null && !brazilHideInfo.getWorkerIdGather().isEmpty()) {
//                for (int i = 0; i < workerIdGather.length; i++) {
//                    if (!isContains(brazilHideInfo.getWorkerIdGather(), Long.valueOf(workerIdGather[i]))) {
//                        brazilHideInfo.getWorkerIdGather().add(Long.valueOf(workerIdGather[i]));
//                    }
//                }
//            } else {
//                JSONArray jsonArray = new JSONArray();
//                for (int i = 0; i < workerIdGather.length; i++) {
//                    jsonArray.add(Long.valueOf(workerIdGather[i]));
//                }
//                brazilHideInfo.setWorkerIdGather(jsonArray);
//            }

            JSONArray jsonArray = new JSONArray();
            for (int i = 0; i < workerIdGather.length; i++) {
                if (!isContains(jsonArray, Long.valueOf(workerIdGather[i]))) {
                    jsonArray.add(Long.valueOf(workerIdGather[i]));
                }
            }
            brazilHideInfo.setWorkerIdGather(jsonArray);
        }
    }

    public static boolean isContains(JSONArray jsonArray, Long id) {
        return ChannelServiceImpl.isContains(jsonArray, id);
    }

}
