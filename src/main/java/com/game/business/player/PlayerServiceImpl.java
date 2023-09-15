package com.game.business.player;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.business.player.dto.in.PlayerLoginInDto;
import com.game.business.player.dto.out.PlayerLoginOutDto;
import com.game.err.NoAgentInfoException;
import com.game.err.NoLoginException;
import com.game.err.ServiceException;
import com.game.utils.*;
import org.jeecg.modules.brazil.area.service.BrazilAgentGameDomainService;
import org.jeecg.modules.brazil.base.constants.CodeContast;
import org.jeecg.modules.brazil.player.service.BrazilPlayerAttachBankInfoService;
import org.jeecg.modules.brazil.player.service.BrazilPlayerLoginLogInfoService;
import org.jeecg.modules.brazil.player.service.BrazilPlayerReferralInfoService;
import org.jeecg.modules.brazil.player.service.BrazilPlayerWalletInfoService;
import org.jeecg.modules.system.brazil.area.entity.AgentInfo;
import org.jeecg.modules.system.dto.RegisterPlayerInDto;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerAttachBankInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerLoginLogInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerReferralInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerInfoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Yu
 * @version 1.0
 * @since 2023-09-13 18:31
 */
@Service
public class PlayerServiceImpl implements PlayerService {

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private BrazilPlayerInfoMapper brazilPlayerInfoMapper;

    @Resource
    private BrazilPlayerWalletInfoService brazilPlayerWalletInfoService;

    @Resource
    private BrazilPlayerAttachBankInfoService brazilPlayerAttachBankInfoService;

    @Resource
    private BrazilPlayerReferralInfoService brazilPlayerReferralInfoService;

    @Resource
    private BrazilAgentGameDomainService brazilAgentGameDomainService;

    @Resource
    private BrazilPlayerLoginLogInfoService brazilPlayerLoginLogInfoService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void registerPlayer(RegisterPlayerInDto dto, HttpServletRequest servletRequest) {
        String domain = servletRequest.getHeader("Origin");
        AgentInfo agentInfo = brazilAgentGameDomainService.queryAgentInfoByDomain(domain);
        if (agentInfo == null) {
            throw new NoLoginException("");
        }
        dto.setAgentId(agentInfo.getId());
        registerPlayer(dto);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PlayerLoginOutDto playerLogin(PlayerLoginInDto dto, HttpServletRequest servletRequest) {
        String domain = servletRequest.getHeader("Origin");
        AgentInfo agentInfo = brazilAgentGameDomainService.queryAgentInfoByDomain(domain);
        if (agentInfo == null) {
            throw new NoAgentInfoException("Agent Info error!");
        }
        //代理账号状态校验
        PlayerLoginUtils.verifyAgentStatus(agentInfo);
        //获取玩家
        String playerAccount = dto.getAccount().replaceAll(" ", "").toLowerCase(Locale.ROOT);
        BrazilPlayerInfo playerInfo = queryByVcustId(agentInfo.getId() + "_" + playerAccount);
        if (playerInfo == null) {
            throw new ServiceException("username Or Password Is Incorrect");
        }
        //密码校验
        String password = CodeContast.getMd5ByPassword(playerInfo.getSalt(), dto.getPassword());
        if (!password.equals(playerInfo.getPassword())) {
            throw new ServiceException("username Or Password Is Incorrect");
        }
        //玩家账号状态校验
        PlayerLoginUtils.verifyPlayerStatus(playerInfo);
        //记录玩家登录信息
        BrazilPlayerLoginLogInfo loginLog = new BrazilPlayerLoginLogInfo();
        loginLog.setPlayerId(playerInfo.getId());
        loginLog.setLoginTime(LocalDateTime.now());
        loginLog.setLoginIp(IpUtils.getIpAddr(servletRequest));
        loginLog.setPlayerAccount(playerAccount);
        loginLog.setAgentId(playerInfo.getAgentId());
//        loginLog.setLoginDomain(domain);
        brazilPlayerLoginLogInfoService.save(loginLog);
        //生成玩家token
        String token = PlayerLoginUtils.attachPlayerInfo(playerInfo, redisUtil);
        //返回对象
        PlayerLoginOutDto outDto = new PlayerLoginOutDto();
        outDto.setRealBalance(playerInfo.getMoney());
        outDto.setToken(token);
        outDto.setAccountId(playerInfo.getCustId());
        outDto.setStatus(playerInfo.getStatus());
        outDto.setReferralCode(playerInfo.getReferralId());
        return outDto;
    }

    @Override
    public void playerLoginOut(HttpServletRequest servletRequest) {
        BrazilPlayerInfo player = TokenUtils.verifyTokenAndGetPlayerInfo(servletRequest, this, redisUtil);
        PlayerLoginUtils.playerLoginOut(player, redisUtil);
    }

    @Override
    public PlayerLoginOutDto queryPlayerBaseInfo(HttpServletRequest servletRequest) {
        BrazilPlayerInfo playerInfo = TokenUtils.verifyTokenAndGetPlayerInfo(servletRequest, this, redisUtil);
        //返回对象
        PlayerLoginOutDto outDto = new PlayerLoginOutDto();
        outDto.setRealBalance(playerInfo.getMoney());
        outDto.setToken(TokenUtils.getTokenByRequest(servletRequest));
        outDto.setAccountId(playerInfo.getCustId());
        outDto.setStatus(playerInfo.getStatus());
        outDto.setReferralCode(playerInfo.getReferralId());
        return outDto;
    }


    @Transactional(rollbackFor = Exception.class)
    public void registerPlayer(RegisterPlayerInDto dto) {
        //用户账号转小写、去除空格
        dto.setPlayerAccount(dto.getPlayerAccount().replaceAll(" ", "").toLowerCase(Locale.ROOT));
        //判断玩家账号是否重复
        checkPlayerAccount(dto.getPlayerAccount(), dto.getAgentId());
        //TODO 生成玩家账号
        BrazilPlayerInfo playerInfoData = new BrazilPlayerInfo();
        playerInfoData.setAccountId(CodeContast.getUserAccountCode(""));
        String salt = StringUtils.randomGen(8);
        playerInfoData.setSalt(salt);
        playerInfoData.setPassword(CodeContast.getMd5ByPassword(salt, dto.getPassword()));
        playerInfoData.setCurrencyId(0l);
        playerInfoData.setAreaId(0l);
        playerInfoData.setAgentId(dto.getAgentId());
        String playerAccount = dto.getPlayerAccount();
        playerInfoData.setCustId(playerAccount);
        playerInfoData.setReferralId(playerAccount);
        playerInfoData.setLockFlag(0);
        playerInfoData.setDelFlag(0);
        brazilPlayerInfoMapper.insert(playerInfoData);
        //TODO 生成玩家钱包数据
        brazilPlayerWalletInfoService.createPlayerWallet(playerInfoData.getId(), BigDecimal.ZERO);
        //TODO 生成银行卡信息
        String bankCode = dto.getBankCode().replaceAll(" ", "");
        //判重
        long bankCodeCount = brazilPlayerAttachBankInfoService.count(
                new LambdaQueryWrapper<BrazilPlayerAttachBankInfo>()
                        .eq(BrazilPlayerAttachBankInfo::getBankCode, bankCode)
        );
        if (bankCodeCount > 0) {
            throw new ServiceException("Bank account already exists!");
        }
        BrazilPlayerAttachBankInfo bankInfo = new BrazilPlayerAttachBankInfo();
        bankInfo.setPlayerId(playerInfoData.getId());
        bankInfo.setBankAddress(dto.getBankAddress());
        bankInfo.setBankCode(dto.getBankCode());
        bankInfo.setBankName(dto.getBankName());
        bankInfo.setRealName(dto.getRealName());
        brazilPlayerAttachBankInfoService.save(bankInfo);
        //TODO 生成转介信息
        if (StringUtils.isNotBlank(dto.getReferralCode())) {
            //判断转介账号是否是自己
            String referralCode = dto.getReferralCode().replaceAll(" ", "").toLowerCase(Locale.ROOT);
            if (referralCode.equals(playerAccount)) {
                throw new ServiceException("The referral code is invalid!");
            }
            //获取推荐人信息
            BrazilPlayerInfo parentPlayer = brazilPlayerInfoMapper.selectOne(
                    new LambdaQueryWrapper<BrazilPlayerInfo>()
                            .eq(BrazilPlayerInfo::getVCustId, dto.getAgentId() + "_" + referralCode)
            );
            if (parentPlayer == null) {
                throw new ServiceException("The referral code is invalid!");
            }
            BrazilPlayerReferralInfo referralInfo = new BrazilPlayerReferralInfo();
            referralInfo.setPlayerId(playerInfoData.getId());
            referralInfo.setParentPlayerId(parentPlayer.getId());
            referralInfo.setParentPlayerAccount(parentPlayer.getCustId());
            brazilPlayerReferralInfoService.save(referralInfo);
        }
    }

    public BrazilPlayerInfo queryByVcustId(String vcustId) {
        return brazilPlayerInfoMapper.queryByVcustId(vcustId);
    }

    public void checkPlayerAccount(String playerAccount, Long agentId) {
        //用户名正则表达式-大小写英文、数字、下划线
        Pattern pattern = Pattern.compile("^[a-zA-Z0-9_]+$");
        Matcher matcher = pattern.matcher(playerAccount);
        boolean usernameVaild = matcher.matches();
        if (!usernameVaild) {
            throw new ServiceException("Account only support uppercase or lowercase English, numbers, and underscores!");
        }
        //判断用户名是否已注册
        Long count = brazilPlayerInfoMapper.selectCount(
                new LambdaQueryWrapper<BrazilPlayerInfo>()
                        .eq(BrazilPlayerInfo::getCustId, playerAccount)
                        .eq(BrazilPlayerInfo::getAgentId, agentId)
        );
        if (count > 0) {
            throw new ServiceException("This account already exists!");
        }
    }
}
