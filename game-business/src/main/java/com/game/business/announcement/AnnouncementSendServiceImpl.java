package com.game.business.announcement;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.config.PlayerRedisEntity;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.StringUtils;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerWalletInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerWalletInfoMapper;
import org.jeecg.modules.system.mapper.brazil.area.constants.BrazilConstants;
import org.jeecg.modules.system.mapper.brazil.area.dto.SysAnnouncementInDto;
import org.jeecg.modules.system.mapper.brazil.area.dto.SysAnnouncementOutDto;
import org.jeecg.modules.system.mapper.brazil.area.dto.SysUserInDto;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.jeecg.modules.system.mapper.brazil.area.entity.SysAnnouncementSend;
import org.jeecg.modules.system.mapper.brazil.area.entity.SysMessage;
import org.jeecg.modules.system.mapper.brazil.area.entity.SysSmsCollectionRecord;
import org.jeecg.modules.system.mapper.brazil.area.mapper.BraziSysSmsCollectionRecordMapper;
import org.jeecg.modules.system.mapper.brazil.area.mapper.BrazilAgentInfoMapper;
import org.jeecg.modules.system.mapper.brazil.area.mapper.BrazilAnnouncementSendMapper;
import org.jeecg.modules.system.mapper.brazil.area.mapper.BrazilMessageMapper;
import org.jeecg.modules.system.mapper.brazil.area.util.ToolTimeutil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.ParseException;
import java.util.*;

@Service
public class AnnouncementSendServiceImpl implements AnnouncementSendService {

    @Resource
    private BrazilMessageMapper brazilMessageMapper;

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
    public void giftPackCollection(String id) {
        PlayerRedisEntity playerRedisEntity = ThreadLocalUserData.getUser();
        SysMessage sysMessage = brazilMessageMapper.getGiftPackCollection(id);
        //判断是否为奖励邮件
        if (sysMessage == null || !BrazilConstants.ES_CATEGORY_REWARD_EMAIL.equals(sysMessage.getEsCategory())) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1003);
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
        //发件人
        sysSmsCollectionRecord.setAccountName(sysMessage.getEsPublisher());
        sysSmsCollectionRecord.setAgentId(sysMessage.getEsPublisherId());
        //领取人
        sysSmsCollectionRecord.setTargetAccount(playerRedisEntity.getCustId());
        sysSmsCollectionRecord.setTargetAgentInfoId(String.valueOf(playerRedisEntity.getPlayerId()));
        //邮件ID
        sysSmsCollectionRecord.setSmsId(sysMessage.getId());
        //领取时间
        sysSmsCollectionRecord.setOperateTime(new Date());
        //获取发送人用户信息
        SysUserInDto sysUserInDto = brazilAgentInfoMapper.selectUserById(sysMessage.getEsPublisherId());
        BigDecimal rewardBonus = sysMessage.getRewardBonus();
        sysSmsCollectionRecord.setOperateAmount(rewardBonus);
        //领取状态
        sysSmsCollectionRecord.setClaimStatus(BrazilConstants.ES_CLAIM_STATUS_RECEIVED);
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
        if (sysSmsCollectionRecord.getId() != null) {
            braziSysSmsCollectionRecordMapper.updateById(sysSmsCollectionRecord);
        } else {
            braziSysSmsCollectionRecordMapper.insert(sysSmsCollectionRecord);
        }
    }

    @Override
    public Map getPlayEmailUnreadList(Integer pageNo, Integer pageSize, String esType, String startTime, String endTime) throws ParseException {
        Map map = new HashMap(0);
        SysAnnouncementInDto sysAnnouncementInDto = setSysAnnouncementInDto(esType, BrazilConstants.READ_FLAG_UNREAD, startTime, endTime);
        Page<SysAnnouncementOutDto> page = new Page<>(pageNo, pageSize);
        //未读
        IPage<SysAnnouncementOutDto> sysMessageList = brazilMessageMapper.getPlayAnnouncementSendList(page, sysAnnouncementInDto);
        //未读数量
        map.put("unreadNum", sysMessageList.getTotal());
        map.put("unreadEmail", sysMessageList);
        return map;
    }

    @Override
    public IPage<SysAnnouncementOutDto> getPlayEmailReadList(Integer pageNo, Integer pageSize, String esType, String startTime, String endTime) throws ParseException {
        SysAnnouncementInDto sysAnnouncementInDto = setSysAnnouncementInDto(esType, BrazilConstants.READ_FLAG_READ, startTime, endTime);
        Page<SysAnnouncementOutDto> page = new Page<>(pageNo, pageSize);
        //已读
        sysAnnouncementInDto.setReadFlag(BrazilConstants.READ_FLAG_READ);
        IPage<SysAnnouncementOutDto> sysMessageIPage = brazilMessageMapper.getPlayAnnouncementSendList(page, sysAnnouncementInDto);
        return sysMessageIPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editById(String id) {
        if (StringUtils.isNotEmpty(id)) {
            PlayerRedisEntity playerRedisEntity = ThreadLocalUserData.getUser();
            Boolean readFlagReturn = this.sysAnnouncementSendDetermine(id, String.valueOf(playerRedisEntity.getPlayerId()), BrazilConstants.READ_FLAG_READ);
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
     * 设置基础查询参数
     *
     * @param esType
     * @return
     */
    private SysAnnouncementInDto setSysAnnouncementInDto(String esType, String readFlag, String startTime, String endTime) throws ParseException {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        endTime = ToolTimeutil.getEndTime(endTime);
        startTime = ToolTimeutil.getStartTime(startTime);
        List<String> esTypeList = new ArrayList<>();
        esTypeList.add(esType);
        SysAnnouncementInDto sysAnnouncementInDto = new SysAnnouncementInDto();
        //发送类型:为玩家
        sysAnnouncementInDto.setTransmissionType(BrazilConstants.TRANSMISSION_TYPE_PLAYER);
        //发送类型:为全部用户的
        sysAnnouncementInDto.setEsReceiverType(BrazilConstants.RECEIVER_TYPE_WHOLE);
        //发送状态为发送的
        sysAnnouncementInDto.setEsSendStatus(BrazilConstants.ES_SEND_STATUS_SENDING);
        //接收人为当前玩家的
        sysAnnouncementInDto.setEsAccountId(String.valueOf(ThreadLocalUserData.getUser().getPlayerId()));
        //推送方式为邮件
        sysAnnouncementInDto.setEsTypeList(esTypeList);
        //发送时间开始时间
        sysAnnouncementInDto.setStartTime(startTime+" 00:00:00");
        //发送时间结束时间
        sysAnnouncementInDto.setEndTime(endTime+" 23:59:59");
        //读取状态
        sysAnnouncementInDto.setReadFlag(readFlag);
        //代理ID
        sysAnnouncementInDto.setAgentPkid(player.getAgentId());
        return sysAnnouncementInDto;
    }

    /**
     * 更新邮件发送人账户余额
     *
     * @param esPublisherId
     * @param rewardBonus
     * @param sysSmsCollectionRecord
     */
    private void updateAgentInfoFor(String esPublisherId, BigDecimal rewardBonus, SysSmsCollectionRecord sysSmsCollectionRecord) {
        //代理账户
        AgentInfo targetInfo = brazilAgentInfoMapper.getAgentInfoFor(esPublisherId);
        if (rewardBonus.compareTo(targetInfo.getBalance()) == 1) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1002);
        }
        //领取前余额
        BigDecimal operaterBeforeBalance = targetInfo.getBalance();
        //领取后余额
        BigDecimal operaterBalance = operaterBeforeBalance.subtract(rewardBonus);
        sysSmsCollectionRecord.setOperaterBeforeBalance(operaterBeforeBalance);
        sysSmsCollectionRecord.setOperateAmount(operaterBalance);
        targetInfo.setBalance(operaterBalance);
        //更新目标账户
        brazilAgentInfoMapper.updateById(targetInfo);
    }

    /**
     * 更新目标账户余额
     *
     * @param playerId
     * @param rewardBonus
     * @param sysSmsCollectionRecord
     */
    private void updateAgentInfo(Long playerId, BigDecimal rewardBonus, SysSmsCollectionRecord sysSmsCollectionRecord) {
        //当前登入代理余额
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
    private Boolean sysAnnouncementSendDetermine(String id, String userId, String readFlag) {
        LambdaQueryWrapper<SysAnnouncementSend> query = new LambdaQueryWrapper<>();
        query.eq(SysAnnouncementSend::getAnntId, id);
        query.eq(SysAnnouncementSend::getUserId, userId);
        SysAnnouncementSend announcementSend = brazilAnnouncementSendMapper.selectOne(query);
        if (null == announcementSend) {
            this.sysAnnouncementSendAdd(id, userId, readFlag);
            return false;
        }
        return true;
    }

    /**
     * 将消息添加到阅读标记表中
     *
     * @param id
     * @param userId
     * @param readFlag
     */
    private void sysAnnouncementSendAdd(String id, String userId, String readFlag) {
        SysAnnouncementSend announcementSend = new SysAnnouncementSend();
        announcementSend.setAnntId(id);
        announcementSend.setUserId(userId);
        announcementSend.setReadFlag(readFlag);
        brazilAnnouncementSendMapper.insert(announcementSend);
    }
}
