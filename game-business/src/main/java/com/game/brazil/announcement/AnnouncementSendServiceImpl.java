package com.game.brazil.announcement;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.brazil.announcement.dto.PlayerNotice;
import com.game.brazil.announcement.mapper.MessageMapper;
import com.game.config.ThreadLocalUserData;
import com.game.utils.StringUtils;
import com.game.utils.login.dto.PlayerRedisEntity;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.system.mapper.brazil.area.constants.BrazilConstants;
import org.jeecg.modules.system.mapper.brazil.area.entity.SysAnnouncementSend;
import org.jeecg.modules.system.mapper.brazil.area.mapper.BrazilAnnouncementSendMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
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
            Boolean readFlagReturn = this.sysAnnouncementSendDetermine(id, String.valueOf(playerRedisEntity.getPlayerId()));
            if (readFlagReturn) {
                SysAnnouncementSend sysAnnouncementSend = new SysAnnouncementSend();
                sysAnnouncementSend.setUserId(String.valueOf(playerRedisEntity.getPlayerId()));
                sysAnnouncementSend.setAnntId(id);
                sysAnnouncementSend.setReadFlag(BrazilConstants.READ_FLAG_READ);
                brazilAnnouncementSendMapper.editById(sysAnnouncementSend);
            }
        }
    }


    /**
     * 判断消息在用户通告阅读标记表中是否存在
     */
    private Boolean sysAnnouncementSendDetermine(String id, String userId) {
        LambdaQueryWrapper<SysAnnouncementSend> query = new LambdaQueryWrapper<>();
        query.eq(SysAnnouncementSend::getAnntId, id);
        query.eq(SysAnnouncementSend::getUserId, userId);
        SysAnnouncementSend announcementSend = brazilAnnouncementSendMapper.selectOne(query);
        if (null == announcementSend) {
            this.sysAnnouncementSendAdd(id, userId);
            return false;
        }
        return true;
    }

    /**
     * 将消息添加到阅读标记表中
     *
     * @param id     邮件Id
     * @param userId 用户Id
     */
    private void sysAnnouncementSendAdd(String id, String userId) {
        SysAnnouncementSend announcementSend = new SysAnnouncementSend();
        announcementSend.setAnntId(id);
        announcementSend.setUserId(userId);
        announcementSend.setReadFlag(BrazilConstants.READ_FLAG_READ);
        brazilAnnouncementSendMapper.insert(announcementSend);
    }
}
