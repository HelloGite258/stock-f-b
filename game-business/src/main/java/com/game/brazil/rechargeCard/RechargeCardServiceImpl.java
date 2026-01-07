package com.game.brazil.rechargeCard;

import com.YLZ.game.constants.BaseConstants;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.brazil.rechargeCard.dto.CanUseCardDto;
import com.game.brazil.rechargeCard.dto.ExchangeOrderOutDto;
import com.game.brazil.rechargeCard.dto.SubmitCardInfoDto;
import com.game.brazil.wallet.BrazilPlayerWalletInfoService;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.util.HmacSha256Util;
import com.game.utils.RedisUtil;
import com.game.utils.login.dto.PlayerRedisEntity;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceOutDto;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerWalletInfo;
import org.jeecg.modules.system.entity.brazil.BrazilTranscationLogInfo;
import org.jeecg.modules.system.entity.chargring.ExchangeCardInfo;
import org.jeecg.modules.system.entity.chargring.RechargeCardInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerWalletInfoMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilTranscationLogInfoMapper;
import org.jeecg.modules.system.mapper.chargring.ExchangeCardInfoMapper;
import org.jeecg.modules.system.mapper.chargring.RechargeCardInfoMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
@Slf4j
public class RechargeCardServiceImpl implements RechargeCardService{

    @Resource
    RedisUtil redisUtil;
    @Resource
    RechargeCardInfoMapper rechargeCardInfoMapper;
    @Resource
    BrazilTranscationLogInfoMapper brazilTranscationLogInfoMapper;
    @Resource
    ExchangeCardInfoMapper exchangeCardInfoMapper;
    @Resource
    private BrazilPlayerWalletInfoService playerWalletInfoService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitCardInfo(List<SubmitCardInfoDto> dtoList, HttpServletRequest request) {
        Long playerId= ThreadLocalUserData.getUser().getPlayerId();
        String taskExcuteCacheKey = "RECHARGE:PROCESS:submitCardInfo:" + playerId;
        String taskExcuteCacheVal = "Locking...";
        Boolean isLock = false;
        try {
            //redis加锁-5分钟
            isLock = redisUtil.tryLock(taskExcuteCacheKey, taskExcuteCacheVal, 300);
            log.info(Thread.currentThread().getName() + ":" + isLock);
            if (!isLock) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1043);
            }
            if(dtoList.isEmpty()){
                throw new ServiceBaseException(ServiceErrorCode.ERROR1117);
            }
            //生成兑换交易单号
            String orderId=generate("PE");
            List<CanUseCardDto> canuseList=new ArrayList<>();
            List<SubmitCardInfoDto> nouseList=new ArrayList<>();
            BigDecimal totalRecharge=BigDecimal.ZERO;
            Date reqDate=new Date();
            //循环处理校验卡密信息
            for (int i = 0; i < dtoList.size(); i++) {
                SubmitCardInfoDto item=dtoList.get(i);
                RechargeCardInfo rechargeCardInfo=rechargeCardInfoMapper.selectOne(
                        new LambdaQueryWrapper<RechargeCardInfo>()
                                .eq(RechargeCardInfo::getCardNo,item.getCardNo())
                                .eq(RechargeCardInfo::getAgentId,ThreadLocalUserData.getUser().getAgentId())
                                .last(" for update ")
                );
                //不为空、且 状态要为0
                if(rechargeCardInfo!=null && rechargeCardInfo.getCardStatus()==0){
                    //校验密码
                    String sign=HmacSha256Util.hmacSha256Base64ByUser(item.getCardPwd(),item.getCardNo());
                    if(sign.equals(rechargeCardInfo.getCardPwdHash())){
                        rechargeCardInfo.setPlayerId(ThreadLocalUserData.getUser().getPlayerId());
                        rechargeCardInfo.setUseIp(ThreadLocalUserData.getUser().getIp());
                        rechargeCardInfo.setUseTime(reqDate);
                        rechargeCardInfo.setOrderId(orderId);
                        rechargeCardInfo.setCardStatus(1);
                        rechargeCardInfoMapper.updateById(rechargeCardInfo);
                        CanUseCardDto canUseCardDto=new CanUseCardDto();
                        canUseCardDto.setCardNo(item.getCardNo());
                        canUseCardDto.setCardPwd(item.getCardPwd());
                        canUseCardDto.setPrice(rechargeCardInfo.getPrice());
                        canuseList.add(canUseCardDto);
                        totalRecharge=totalRecharge.add(rechargeCardInfo.getPrice());
                    }else{
                        nouseList.add(item);
                    }
                }else{
                    nouseList.add(item);
                }
            }
            PlayerRedisEntity player=ThreadLocalUserData.getUser();
            //生成兑换记录
            ExchangeCardInfo exchangeCardInfo=new ExchangeCardInfo();
            exchangeCardInfo.setAgentId(player.getAgentId());
            exchangeCardInfo.setPlayerId(player.getPlayerId());
            exchangeCardInfo.setOrderId(orderId);
            exchangeCardInfo.setCreateTime(reqDate);
            exchangeCardInfo.setUseIp(player.getIp());
            exchangeCardInfo.setTotalPrice(totalRecharge);
            exchangeCardInfo.setSubmitInfo(JSONObject.toJSONString(dtoList));
            if(!canuseList.isEmpty()){
                exchangeCardInfo.setCanuseInfo(JSONObject.toJSONString(canuseList));
            }
            if(!nouseList.isEmpty()){
                exchangeCardInfo.setNouseInfo(JSONObject.toJSONString(nouseList));
            }
            exchangeCardInfoMapper.insert(exchangeCardInfo);
            //判断有效金额大于0
            if(totalRecharge.compareTo(BigDecimal.ZERO)==1){

                OpPlayerBalanceInDto opPlayerBalanceInDto = new OpPlayerBalanceInDto();
                opPlayerBalanceInDto.setTransactionId(orderId);
                opPlayerBalanceInDto.setPlayerId(player.getPlayerId());
                opPlayerBalanceInDto.setAgentId(player.getAgentId());
                opPlayerBalanceInDto.setOpAmount(totalRecharge);
                opPlayerBalanceInDto.setOperateType(BaseConstants.WALLET_LOG_OPERATE_DEPOSIT);
                opPlayerBalanceInDto.setOperateSource("卡密充值");
                OpPlayerBalanceOutDto outDto = playerWalletInfoService.opPlayerWithdrawalMoney(opPlayerBalanceInDto);

                //生成充值订单
                BrazilTranscationLogInfo log=new BrazilTranscationLogInfo();
                log.setOperateTime(reqDate);
                log.setPlayerId(player.getPlayerId());
                log.setAgentId(player.getAgentId());
                log.setPlayerAccount(player.getCustId());
                log.setCurrency(player.getCurrency());
                log.setOrderType(BaseConstants.DW_COMMON_DEPOSIT);
                log.setOperateStatus(BaseConstants.COMMON_ORDER_STATUS_SUCCESS);
                log.setOperateAfterBalance(outDto.getAfterBalance());
                log.setOperateBeforeBalance(outDto.getBeforeBalance());
                log.setChannelType("卡密充值");
                log.setTransactionId(orderId);
                log.setOperateAmount(totalRecharge);
                log.setOperateRealAmount(totalRecharge);
                log.setOperatorTime(reqDate);
                log.setOperatorAccount("卡密充值");
                brazilTranscationLogInfoMapper.insert(log);
            }

        } catch (ServiceBaseException e) {
            log.error(e.getMessage(), e);
            throw new ServiceBaseException(e.getErrorId(),e.getMessage());
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new ServiceBaseException(e.getMessage());
        } finally {
            if (isLock) {
                //解锁
                redisUtil.unlock(taskExcuteCacheKey, taskExcuteCacheVal);
            }
        }
    }

    @Override
    public IPage<ExchangeOrderOutDto> queryPageList(Page<ExchangeCardInfo> page) {
        LambdaQueryWrapper<ExchangeCardInfo> queryWrapper=new LambdaQueryWrapper<ExchangeCardInfo>();
        queryWrapper.eq(ExchangeCardInfo::getPlayerId,ThreadLocalUserData.getUser().getPlayerId());
        queryWrapper.orderByDesc(ExchangeCardInfo::getCreateTime);

        IPage<ExchangeCardInfo> pageList= exchangeCardInfoMapper.selectPage( page,queryWrapper );
        // 2. 转换为 DTO 分页
        Page<ExchangeOrderOutDto> resultPage = new Page<>();
        resultPage.setCurrent(pageList.getCurrent());
        resultPage.setSize(pageList.getSize());
        resultPage.setTotal(pageList.getTotal());

        List<ExchangeOrderOutDto> records = pageList.getRecords().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());

        resultPage.setRecords(records);

        return resultPage;
    }
    private ExchangeOrderOutDto convertToDto(ExchangeCardInfo entity) {
        ExchangeOrderOutDto dto = new ExchangeOrderOutDto();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    public static List<String> toLineList(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }

        return Arrays.stream(text.split("\\r?\\n"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyMMddHHmmssSSS");

    /**
     * 生成批次号
     * @param prefix 固定前缀，如 RC / CARD / BATCH
     */
    public static String generate(String prefix) {
        String time = LocalDateTime.now().format(FORMATTER);
        int random = ThreadLocalRandom.current().nextInt(100, 1000); // 3位

        return prefix + time + random;
    }
}
