package com.game.business.announcement;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.business.announcement.dto.PlayerNotice;
import com.game.business.announcement.mapper.MessageMapper;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.StringUtils;
import com.game.utils.login.dto.PlayerRedisEntity;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerWalletInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerWalletInfoMapper;
import org.jeecg.modules.system.mapper.brazil.area.constants.BrazilConstants;
import org.jeecg.modules.system.mapper.brazil.area.dto.SysUserInDto;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.jeecg.modules.system.mapper.brazil.area.entity.SysAnnouncementSend;
import org.jeecg.modules.system.mapper.brazil.area.entity.SysMessage;
import org.jeecg.modules.system.mapper.brazil.area.entity.SysSmsCollectionRecord;
import org.jeecg.modules.system.mapper.brazil.area.mapper.BraziSysSmsCollectionRecordMapper;
import org.jeecg.modules.system.mapper.brazil.area.mapper.BrazilAgentInfoMapper;
import org.jeecg.modules.system.mapper.brazil.area.mapper.BrazilAnnouncementSendMapper;
import org.jeecg.modules.system.mapper.brazil.area.mapper.BrazilMessageMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

/**
 * @author 13676
 */
@Service
public class AnnouncementSendServiceImpl implements AnnouncementSendService {

    @Resource
    MessageMapper messageMapper;

    @Resource
    BrazilMessageMapper brazilMessageMapper;

    @Resource
    private BraziSysSmsCollectionRecordMapper braziSysSmsCollectionRecordMapper;

    @Resource
    private BrazilAgentInfoMapper brazilAgentInfoMapper;

    @Resource
    private BrazilPlayerWalletInfoMapper brazilPlayerWalletInfoMapper;

    @Resource
    private BrazilAnnouncementSendMapper brazilAnnouncementSendMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void giftPackCollection(String id, Long agentId) {
        PlayerRedisEntity playerRedisEntity = ThreadLocalUserData.getUser();
        SysMessage sysMessage = brazilMessageMapper.getGiftPackCollection(id);
        //判断是否为奖励邮件
        if (sysMessage == null || !BrazilConstants.ES_CATEGORY_REWARD_EMAIL.equals(sysMessage.getEsCategory())) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1003);
        }
        //是否为当前代理下奖励邮件
        if (!sysMessage.getAgentId().equals(playerRedisEntity.getAgentId())) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1030);
        }
        //是否为指定用户奖励邮件
        if (BrazilConstants.RECEIVER_TYPE_APPOINT.equals(sysMessage.getEsReceiverType()) && !sysMessage.getEsAccountId().equals(playerRedisEntity.getPlayerId().toString())) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1030);
        }
        //判断是否已经领取
        SysSmsCollectionRecord sysSmsCollectionRecord = braziSysSmsCollectionRecordMapper.selectOne(new LambdaQueryWrapper<SysSmsCollectionRecord>()
                .eq(SysSmsCollectionRecord::getSmsId, id)
                .eq(SysSmsCollectionRecord::getTargetAgentInfoId, String.valueOf(playerRedisEntity.getPlayerId())));

        if (sysSmsCollectionRecord != null && BrazilConstants.ES_CLAIM_STATUS_UNCLAIMED.equals(sysSmsCollectionRecord.getClaimStatus())) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1004);
        } else {
            sysSmsCollectionRecord = new SysSmsCollectionRecord();
        }
        //同Ip领取判断
        Long recordCount = braziSysSmsCollectionRecordMapper.selectCount(new LambdaQueryWrapper<SysSmsCollectionRecord>()
                .eq(SysSmsCollectionRecord::getSmsId, id)
                .eq(SysSmsCollectionRecord::getAgentId, agentId)
                .eq(SysSmsCollectionRecord::getClaimStatus, BrazilConstants.ES_CLAIM_STATUS_UNCLAIMED)
                .eq(SysSmsCollectionRecord::getClickIp, ThreadLocalUserData.getUserIp()));
        String remark = null;
        //发件人
        sysSmsCollectionRecord.setAccountName(sysMessage.getEsPublisher());
        sysSmsCollectionRecord.setAccountId(sysMessage.getEsPublisherId());
        //代理信息
        sysSmsCollectionRecord.setAgentId(playerRedisEntity.getAgentId());
        sysSmsCollectionRecord.setAgentName(playerRedisEntity.getAgentAccount());
        //领取人
        sysSmsCollectionRecord.setTargetAccount(playerRedisEntity.getCustId());
        sysSmsCollectionRecord.setTargetAgentInfoId(String.valueOf(playerRedisEntity.getPlayerId()));
        //邮件ID
        sysSmsCollectionRecord.setSmsId(sysMessage.getId());
        //领取时间
        sysSmsCollectionRecord.setOperateTime(new Date());
        //领取IP
        sysSmsCollectionRecord.setClickIp(ThreadLocalUserData.getUserIp());
        //获取发送人用户信息
        SysUserInDto sysUserInDto = brazilAgentInfoMapper.selectUserById(sysMessage.getEsPublisherId());
        BigDecimal rewardBonus = sysMessage.getRewardBonus();
        sysSmsCollectionRecord.setOperateAmount(rewardBonus);
        //领取状态
        sysSmsCollectionRecord.setClaimStatus(BrazilConstants.ES_CLAIM_STATUS_RECEIVED);
        if (recordCount > 0) {
            remark = String.format("Same ip %s is click!", ThreadLocalUserData.getUserIp());
            sysSmsCollectionRecord.setRemark(remark);
        } else {
            //发送账户为代理
            if (BrazilConstants.SYS_USER_TYPE_AGENT.equals(sysUserInDto.getUserType())) {
                //更新发件人账户余额
                this.updateAgentInfoFor(sysMessage.getEsPublisherId(), rewardBonus, sysSmsCollectionRecord);
                //领取人账户余额
                this.updateAgentInfo(playerRedisEntity.getPlayerId(), rewardBonus, sysSmsCollectionRecord);
            }
            //发送账户为管理员
            if (BrazilConstants.SYS_USER_TYPE_ADMIN.equals(sysUserInDto.getUserType())) {
                //目标账户
                this.updateAgentInfo(playerRedisEntity.getPlayerId(), rewardBonus, sysSmsCollectionRecord);
            }
        }
        //添加邮件领取日志
        if (sysSmsCollectionRecord.getId() != null) {
            braziSysSmsCollectionRecordMapper.updateById(sysSmsCollectionRecord);
        } else {
            braziSysSmsCollectionRecordMapper.insert(sysSmsCollectionRecord);
        }
    }

    @Override
    public IPage<PlayerNotice> getPlayEmailList(Integer pageNo, Integer pageSize, Integer type, Integer readFlag) {
        return messageMapper.getPlayerMessage(new Page<>(pageNo, pageSize), type, readFlag, ThreadLocalUserData.getUser().getPlayerId(), ThreadLocalUserData.getAgent().getId());
    }

    @Override
    public Integer getPlayNotReadEmailNum(Integer type) {
        return messageMapper.getPlayerMessageUnReadNum(type, ThreadLocalUserData.getUser().getPlayerId(), ThreadLocalUserData.getAgent().getId());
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

    @Override
    public Map<Integer, Long> getPlayNotReadNum() {
        return messageMapper.getPlayerMessageTotalUnReadNum(ThreadLocalUserData.getUser().getPlayerId(), ThreadLocalUserData.getAgent().getId());
    }

    /**
     * 更新邮件发送人账户余额
     *
     * @param esPublisherId          发邮人
     * @param rewardBonus            操作金额
     * @param sysSmsCollectionRecord 领取记录
     */
    private void updateAgentInfoFor(String esPublisherId, BigDecimal rewardBonus, SysSmsCollectionRecord sysSmsCollectionRecord) {
        //代理账户
        AgentInfo targetInfo = brazilAgentInfoMapper.getAgentInfoFor(esPublisherId);
        if (rewardBonus.compareTo(targetInfo.getBalance()) > 0) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1002);
        }
        //领取前余额
        BigDecimal operatorBeforeBalance = targetInfo.getBalance();
        //领取后余额
        BigDecimal operatorBalance = operatorBeforeBalance.subtract(rewardBonus);
        sysSmsCollectionRecord.setOperaterBeforeBalance(operatorBeforeBalance);
        sysSmsCollectionRecord.setOperateAmount(operatorBalance);
        targetInfo.setBalance(operatorBalance);
        //更新目标账户
        brazilAgentInfoMapper.updateById(targetInfo);
    }

    /**
     * 更新目标账户余额
     *
     * @param playerId               领取人
     * @param rewardBonus            操作金额
     * @param sysSmsCollectionRecord 领取记录
     */
    private void updateAgentInfo(Long playerId, BigDecimal rewardBonus, SysSmsCollectionRecord sysSmsCollectionRecord) {
        //当前登入用户余额
        BrazilPlayerWalletInfo brazilPlayerWalletInfo = brazilPlayerWalletInfoMapper.selectOne(new LambdaQueryWrapper<BrazilPlayerWalletInfo>()
                .eq(BrazilPlayerWalletInfo::getPlayerId, playerId));
        //领取前余额
        BigDecimal targetBeforeBalance = brazilPlayerWalletInfo.getMoney();
        //领取后余额
        BigDecimal targetBalance = targetBeforeBalance.add(rewardBonus);
        sysSmsCollectionRecord.setTargetBeforeBalance(targetBeforeBalance);
        sysSmsCollectionRecord.setTargetBalance(targetBalance);
        sysSmsCollectionRecord.setClaimStatus(BrazilConstants.ES_CLAIM_STATUS_UNCLAIMED);
        brazilPlayerWalletInfo.setMoney(targetBalance);
        //更新目标账户
        brazilPlayerWalletInfoMapper.updateById(brazilPlayerWalletInfo);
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
