package com.game.business.game.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.business.dto.CustomerListOutDto;
import com.game.business.dto.in.PlayerLoginInDto;
import com.game.business.dto.out.PlayerLoginOutDto;
import com.game.business.dto.out.QueryActityListOutDto;
import com.game.business.game.service.GameCommonService;
import com.game.err.NoAgentInfoException;
import com.game.err.ServiceException;
import com.game.utils.IpUtils;
import com.game.utils.PlayerLoginUtils;
import com.game.utils.TokenUtils;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.enums.CommonAuthErrorCode;
import org.jeecg.common.exception.CommonAuthException;
import org.jeecg.common.util.RedisUtil;
import org.jeecg.modules.brazil.area.service.BrazilAgentGameDomainService;
import org.jeecg.modules.brazil.base.constants.CodeContast;
import org.jeecg.modules.brazil.player.service.BrazilPlayerInfoService;
import org.jeecg.modules.brazil.player.service.BrazilPlayerLoginLogInfoService;
import org.jeecg.modules.system.brazil.area.entity.AgentInfo;
import org.jeecg.modules.system.dto.RegisterPlayerInDto;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerLoginLogInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

/**
 * @author Yu
 * date 2023-09-13 18:31
 * Version 1.0
 * @ClassName GameCommonServiceImpl
 * @Description TODO
 */
@Service
public class GameCommonServiceImpl implements GameCommonService {

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private BrazilPlayerInfoService brazilPlayerInfoService;

    @Resource
    private BrazilAgentGameDomainService brazilAgentGameDomainService;

    @Resource
    private BrazilPlayerLoginLogInfoService brazilPlayerLoginLogInfoService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void registerPlayer(RegisterPlayerInDto dto, HttpServletRequest servletRequest) {
        String domain=servletRequest.getHeader("Origin");
        AgentInfo agentInfo=brazilAgentGameDomainService.queryAgentInfoByDomain(domain);
        if (agentInfo==null){
            throw new CommonAuthException(CommonAuthErrorCode.ERROR1021);
        }
        dto.setAgentId(agentInfo.getId());
        brazilPlayerInfoService.registerPlayer(dto);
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
        BrazilPlayerInfo playerInfo = brazilPlayerInfoService.queryByVcustId(agentInfo.getId() + "_" + playerAccount);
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
        loginLog.setLoginTime(Date.valueOf(LocalDate.now()));
        loginLog.setLoginIp(IpUtils.getIpAddr(servletRequest));
        loginLog.setPlayerAccount(playerAccount);
        loginLog.setAgentId(playerInfo.getAgentId());
        loginLog.setLoginDomain(domain);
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
        BrazilPlayerInfo player = TokenUtils.verifyTokenAndGetPlayerInfo(servletRequest, brazilPlayerInfoService, redisUtil);
        PlayerLoginUtils.playerLoginOut(player, redisUtil);
    }

    @Override
    public PlayerLoginOutDto queryPlayerBaseInfo(HttpServletRequest servletRequest) {
        BrazilPlayerInfo playerInfo = TokenUtils.verifyTokenAndGetPlayerInfo(servletRequest, brazilPlayerInfoService, redisUtil);
        //返回对象
        PlayerLoginOutDto outDto = new PlayerLoginOutDto();
        outDto.setRealBalance(playerInfo.getMoney());
        outDto.setToken(TokenUtils.getTokenByRequest(servletRequest));
        outDto.setAccountId(playerInfo.getCustId());
        outDto.setStatus(playerInfo.getStatus());
        outDto.setReferralCode(playerInfo.getReferralId());
        return outDto;
    }

    @Override
    public List<CustomerListOutDto> getCustomerServiceContactInformation(HttpServletRequest servletRequest) {
        String domain = servletRequest.getHeader("Origin");
        AgentInfo agentInfo = brazilAgentGameDomainService.queryAgentInfoByDomain(domain);
        if (agentInfo == null) {
            throw new NoAgentInfoException("Agent Info error!");
        }
        return null;
    }

    @Override
    public List<String> queryGameCarouseList(HttpServletRequest servletRequest) {
        String domain = servletRequest.getHeader("Origin");
        AgentInfo agentInfo = brazilAgentGameDomainService.queryAgentInfoByDomain(domain);
        if (agentInfo == null) {
            throw new NoAgentInfoException("Agent Info error!");
        }
        return null;
    }

    @Override
    public List<QueryActityListOutDto> queryActityList(HttpServletRequest servletRequest) {
        String domain = servletRequest.getHeader("Origin");
        AgentInfo agentInfo = brazilAgentGameDomainService.queryAgentInfoByDomain(domain);
        if (agentInfo == null) {
            throw new NoAgentInfoException("Agent Info error!");
        }
        return null;
    }


}
