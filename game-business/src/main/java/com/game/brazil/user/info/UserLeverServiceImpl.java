package com.game.brazil.user.info;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.game.brazil.user.dto.*;
import com.game.brazil.user.info.mapper.WithdrawalTypeMapper;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.*;
import com.game.utils.login.dto.PlayerRedisEntity;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.system.entity.brazil.*;
import org.jeecg.modules.system.mapper.brazil.*;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;

/**
 * @author 13676
 * @date 2025/4/6
 */
@Slf4j
@Service
public class UserLeverServiceImpl implements UserLeverService {

    @Resource
    private BrazilPlayerInfoMapper brazilPlayerInfoMapper;

    @Resource
    private BrazilPlayerAttachBankInfoMapper brazilPlayerAttachBankInfoMapper;

    @Resource
    private BrazilPlayerAttachVirtualInfoMapper brazilPlayerAttachVirtualInfoMapper;

    @Resource
    private BrazilVirtualPayInfoMapper brazilVirtualPayInfoMapper;

    @Resource
    private WithdrawalTypeMapper withdrawalTypeMapper;


    @Override
    public UserInfo getGameUser() {
        PlayerRedisEntity redisEntity = ThreadLocalUserData.getUser();
        BrazilPlayerInfo playerInfo = redisEntity.getPlayerInfo();
        UserInfo userInfo = new UserInfo();
        userInfo.setRegisterDate(playerInfo.getRegisterTime());
        userInfo.setAgent_id(redisEntity.getAgentId());
        userInfo.setId(redisEntity.getPlayerId());
        userInfo.setUser_name(redisEntity.getCustId());
        userInfo.setNow_deposit(playerInfo.getTotalin());
        userInfo.setMoney(playerInfo.getMoney());
        userInfo.setWithdrawalMoney(playerInfo.getWithdrawalMoney());
        userInfo.setWithdrawalFreeLimit(playerInfo.getWithdrawalFreeLimit() != null ? playerInfo.getWithdrawalFreeLimit() : BigDecimal.ZERO);
        userInfo.setPhone(playerInfo.getMobile());
        userInfo.setEmail(playerInfo.getMailAddress());
        userInfo.setTake_password(StringUtils.isNotBlank(playerInfo.getSecurityPassword()));
        userInfo.setDeposit_num(playerInfo.getDepositNum());
        userInfo.setUserType(playerInfo.getPlayerRole());
        userInfo.setPoints(BigDecimal.ZERO);
        return userInfo;
    }

    @Override
    public Object getTakeCard(Integer type, String bankType) {
        if (type.equals(1)) {
            BrazilPlayerAttachBankInfo brazilPlayerAttachBankInfo = brazilPlayerAttachBankInfoMapper.selectOne(new LambdaQueryWrapper<BrazilPlayerAttachBankInfo>()
                    .eq(BrazilPlayerAttachBankInfo::getPlayerId, ThreadLocalUserData.getUser().getPlayerId())
                    .eq(BrazilPlayerAttachBankInfo::getChannelType, bankType)
                    .eq(BrazilPlayerAttachBankInfo::getDefaultWithdrawal, true));
            return getTakeCard(brazilPlayerAttachBankInfo);
        } else if (type.equals(2)) {
            return getTakeCardDto(bankType);
        }
        return null;
    }

    @Override
    public Object getTakeUSDTCard(Integer type) {
        if (type.equals(1)) {
            BrazilPlayerAttachVirtualInfo brazilPlayerAttachBankInfo = brazilPlayerAttachVirtualInfoMapper.selectOne(new LambdaQueryWrapper<BrazilPlayerAttachVirtualInfo>()
                    .eq(BrazilPlayerAttachVirtualInfo::getPlayerId, ThreadLocalUserData.getUser().getPlayerId())
                    .eq(BrazilPlayerAttachVirtualInfo::getDefaultWithdrawal, true));
            return getTakeUsdtCard(brazilPlayerAttachBankInfo);
        } else if (type.equals(2)) {
            return getTakeUsdtCardDto();
        }
        return null;
    }

    @Override
    public Boolean putTakeCard(String takePassword) {
        if (StringUtils.isNotBlank(takePassword)) {
            PlayerRedisEntity player = ThreadLocalUserData.getUser();
            BrazilPlayerInfo playerInfo = player.getPlayerInfo();
            String securityPassword = "account=" + playerInfo.getAccountId() + "&password=" + takePassword + "&salt" + playerInfo.getSalt();
            if (!MD5Util.MD5Encode(securityPassword, "utf8").equals(playerInfo.getSecurityPassword())) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1071);
            }
        }
        return true;
    }


    @Override
    public List<TakeUSDTCardDto> updateTakeUsdtCard(Long id) {
        brazilPlayerAttachVirtualInfoMapper.update(null, new LambdaUpdateWrapper<BrazilPlayerAttachVirtualInfo>().eq(BrazilPlayerAttachVirtualInfo::getId, id)
                .eq(BrazilPlayerAttachVirtualInfo::getPlayerId, ThreadLocalUserData.getUser().getPlayerId())
                .set(BrazilPlayerAttachVirtualInfo::getDefaultWithdrawal, true));

        brazilPlayerAttachVirtualInfoMapper.update(null, new LambdaUpdateWrapper<BrazilPlayerAttachVirtualInfo>().ne(BrazilPlayerAttachVirtualInfo::getId, id)
                .eq(BrazilPlayerAttachVirtualInfo::getPlayerId, ThreadLocalUserData.getUser().getPlayerId())
                .set(BrazilPlayerAttachVirtualInfo::getDefaultWithdrawal, false));
        return getTakeUsdtCardDto();
    }

    @Override
    public BigDecimal lockWithdrawAmount() {
        return brazilPlayerInfoMapper.lockWithdrawAmount(ThreadLocalUserData.getUser().getPlayerId());
    }

    @Override
    public List<VirtualPayOutDto> cardProtocolType() {
        List<BrazilVirtualPayInfo> list = brazilVirtualPayInfoMapper.selectList(new LambdaQueryWrapper<BrazilVirtualPayInfo>()
                .select(BrazilVirtualPayInfo::getVirtualProtocolType)
                .eq(BrazilVirtualPayInfo::getAgentId, ThreadLocalUserData.getAgent().getSiteId()));
        List<VirtualPayOutDto> virtualPayOutDtoS = new ArrayList<>();
        if (list != null && !list.isEmpty()) {
            list.forEach(virtualPayInfo -> {
                VirtualPayOutDto virtualPayOutDto = new VirtualPayOutDto();
                virtualPayOutDto.setType(virtualPayInfo.getVirtualProtocolType());
                virtualPayOutDtoS.add(virtualPayOutDto);
            });
        }
        return virtualPayOutDtoS;
    }

    @Override
    public Object getWithdrawalType() {
        return withdrawalTypeMapper.selectWithdrawalType();
    }


    @NotNull
    private List<TakeCardDto> getTakeCardDto(String bankType) {
        List<BrazilPlayerAttachBankInfo> brazilPlayerAttachBankInfos = brazilPlayerAttachBankInfoMapper.selectList(new LambdaQueryWrapper<BrazilPlayerAttachBankInfo>()
                .eq(BrazilPlayerAttachBankInfo::getPlayerId, ThreadLocalUserData.getUser().getPlayerId())
                .eq(BrazilPlayerAttachBankInfo::getChannelType, bankType)
                .orderByDesc(BrazilPlayerAttachBankInfo::getCreateTime));
        List<TakeCardDto> takeCardDtoList = new ArrayList<>();
        brazilPlayerAttachBankInfos.forEach(brazilPlayerAttachBankInfo -> {
            TakeCardDto takeCardDto = getTakeCard(brazilPlayerAttachBankInfo);
            takeCardDtoList.add(takeCardDto);
        });
        return takeCardDtoList;
    }

    private List<TakeUSDTCardDto> getTakeUsdtCardDto() {
        List<BrazilPlayerAttachVirtualInfo> brazilPlayerAttachBankInfos = brazilPlayerAttachVirtualInfoMapper.selectList(new LambdaQueryWrapper<BrazilPlayerAttachVirtualInfo>()
                .eq(BrazilPlayerAttachVirtualInfo::getPlayerId, ThreadLocalUserData.getUser().getPlayerId())
                .orderByDesc(BrazilPlayerAttachVirtualInfo::getDefaultWithdrawal));
        List<TakeUSDTCardDto> takeCardDtoList = new ArrayList<>();
        brazilPlayerAttachBankInfos.forEach(brazilPlayerAttachBankInfo -> {
            TakeUSDTCardDto takeCardDto = getTakeUsdtCard(brazilPlayerAttachBankInfo);
            takeCardDtoList.add(takeCardDto);
        });
        return takeCardDtoList;
    }

    private TakeCardDto getTakeCard(BrazilPlayerAttachBankInfo bankInfo) {
        if (bankInfo != null) {
            TakeCardDto takeCardDto = new TakeCardDto();
            takeCardDto.setId(bankInfo.getId());
            takeCardDto.setType(bankInfo.getChannelType());
            takeCardDto.setName(bankInfo.getRealName());
            String bankCode = bankInfo.getBankCode();
            // 匹配以 http/https 开头且以常见图片后缀结尾的字符串
            String imagePattern = "^https?://.*\\.(?i)(jpg|jpeg|png|gif|bmp|webp)$";
            boolean isImage = bankCode != null && bankCode.matches(imagePattern);
            if (isImage) {
                takeCardDto.setAccountNo(bankInfo.getBankCode());
                takeCardDto.setIsImage(true);
            } else {
                takeCardDto.setIsImage(false);
                takeCardDto.setAccountNo(bankInfo.getBankCode().substring(0, 4) + "****");
            }
            takeCardDto.setUser_id(bankInfo.getPlayerId());
            takeCardDto.setIsDefault(bankInfo.getDefaultWithdrawal());
            return takeCardDto;
        } else {
            return null;
        }
    }

    private TakeUSDTCardDto getTakeUsdtCard(BrazilPlayerAttachVirtualInfo bankInfo) {
        if (bankInfo != null) {
            TakeUSDTCardDto takeCardDto = new TakeUSDTCardDto();
            takeCardDto.setId(bankInfo.getId());
            takeCardDto.setRemark(bankInfo.getVirtualAccountName());
            String address = bankInfo.getAddress();
            if (address != null && address.length() > 12) {
                takeCardDto.setWallet(address.substring(0, 6) + "****" + address.substring(address.length() - 6));
            } else {
                takeCardDto.setWallet(address); // 长度不够则原样返回，避免异常
            }
            takeCardDto.setType(bankInfo.getVirtualProtocolType());
            takeCardDto.setUser_id(bankInfo.getPlayerId());
            takeCardDto.setIsDefault(bankInfo.getDefaultWithdrawal());
            return takeCardDto;
        } else {
            return null;
        }
    }

}
