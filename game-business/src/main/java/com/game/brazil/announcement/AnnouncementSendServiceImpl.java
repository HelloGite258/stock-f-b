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
import org.jeecg.modules.system.mapper.brazil.area.mapper.BrazilAnnouncementSendMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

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


    @Override
    public List<PlayerNotice> getPlayEmailList() {
        return messageMapper.getPlayerMessage(ThreadLocalUserData.getUser().getPlayerId(), ThreadLocalUserData.getUser().getAgentId());
    }

    @Override
    public Integer getPlayNotReadEmailNum() {
        return messageMapper.getPlayerMessageUnReadNum(ThreadLocalUserData.getUser().getPlayerId(), ThreadLocalUserData.getUser().getAgentId());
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
        List<PlayerNotice> list = messageMapper.getAll(ThreadLocalUserData.getUser().getPlayerId(), ThreadLocalUserData.getUser().getAgentId());
        if (list != null && !list.isEmpty()) {
            list.forEach(item -> {
                editById(item.getId());
            });
        }
    }
}
