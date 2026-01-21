package com.game.brazil.announcement;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.brazil.announcement.dto.PlayerNotice;
import com.game.brazil.announcement.mapper.MessageMapper;
import com.game.config.ThreadLocalUserData;
import com.game.utils.StringUtils;
import com.game.utils.login.dto.PlayerRedisEntity;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.system.entity.sys.SysAnnouncementSend;
import org.jeecg.modules.system.mapper.brazil.area.constants.BrazilConstants;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.jeecg.modules.system.mapper.brazil.area.mapper.BrazilAgentInfoMapper;
import org.jeecg.modules.system.mapper.brazil.area.mapper.BrazilAnnouncementSendMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;

/**
 * @author 13676
 */
@Service
@Slf4j
public class AnnouncementSendServiceImpl implements AnnouncementSendService {

    @Resource
    private MessageMapper messageMapper;


    @Resource
    private BrazilAnnouncementSendMapper brazilAnnouncementSendMapper;

    @Autowired
    private BrazilAgentInfoMapper brazilAgentInfoMapper;


    @Override
    public List<PlayerNotice> getPlayEmailList() {
        PlayerRedisEntity playerRedis = ThreadLocalUserData.getUser();
        List<Long> agentIds = getAgentIdList(playerRedis.getAgentId());
        return messageMapper.getPlayerMessage(playerRedis.getPlayerId(), agentIds);
    }

    @Override
    public Integer getPlayNotReadEmailNum() {
        PlayerRedisEntity playerRedis = ThreadLocalUserData.getUser();
        List<Long> agentIds = getAgentIdList(playerRedis.getAgentId());
        return messageMapper.getPlayerMessageUnReadNum(playerRedis.getPlayerId(), agentIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editById(String id) {
        if (StringUtils.isNotEmpty(id)) {
            PlayerRedisEntity playerRedisEntity = ThreadLocalUserData.getUser();
            SysAnnouncementSend sysAnnouncementSend = brazilAnnouncementSendMapper.selectOne(new LambdaQueryWrapper<SysAnnouncementSend>()
                    .eq(SysAnnouncementSend::getPlayerId, playerRedisEntity.getPlayerId())
                    .eq(SysAnnouncementSend::getAntId, id));
            if (sysAnnouncementSend != null) {
                if (!BrazilConstants.READ_FLAG_READ.equals(sysAnnouncementSend.getReadFlag())) {
                    sysAnnouncementSend.setReadFlag(BrazilConstants.READ_FLAG_READ);
                    sysAnnouncementSend.setReadTime(new Date());
                    brazilAnnouncementSendMapper.updateById(sysAnnouncementSend);
                }
            } else {
                sysAnnouncementSend = new SysAnnouncementSend();
                sysAnnouncementSend.setAntId(id);
                sysAnnouncementSend.setPlayerId(playerRedisEntity.getPlayerId());
                sysAnnouncementSend.setReadFlag(BrazilConstants.READ_FLAG_READ);
                sysAnnouncementSend.setReadTime(new Date());
                brazilAnnouncementSendMapper.insert(sysAnnouncementSend);
            }
        }
    }

    @Override
    public void editAll() {
        PlayerRedisEntity playerRedis = ThreadLocalUserData.getUser();
        List<Long> agentIds = getAgentIdList(playerRedis.getAgentId());
        List<PlayerNotice> list = messageMapper.getAll(playerRedis.getPlayerId(), agentIds);
        if (list != null && !list.isEmpty()) {
            list.forEach(item -> {
                editById(item.getId());
            });
        }
    }

    @Override
    public List<PlayerNotice> getPlatformAnnouncementList() {
        List<Long> agentIds = getAgentIdList(ThreadLocalUserData.getAgent().getId());
        return messageMapper.getPlatformAnnouncementList(agentIds);
    }

    private List<Long> getAgentIdList(Long agentId) {
        List<Long> agentIdList = new ArrayList<>();
        AgentInfo agentInfo = brazilAgentInfoMapper.selectById(agentId);
        getAllChId(agentIdList, agentInfo);
        return agentIdList;
    }

    private void getAllChId(List<Long> agentIdList, AgentInfo agentInfo) {
        if (agentInfo != null) {
            agentIdList.add(agentInfo.getId());
            if (agentInfo.getAgentLevel() != null && agentInfo.getAgentLevel() > 1 && agentInfo.getParentId() != null && !Objects.equals(agentInfo.getParentId(), agentInfo.getId())) {
                getChildList(agentIdList, agentInfo.getParentId());
            }
        }
    }

    private void getChildList(List<Long> agentIdList, Long agentId) {
        AgentInfo agentInfo = this.brazilAgentInfoMapper.selectById(agentId);
        getAllChId(agentIdList, agentInfo);
    }
}
