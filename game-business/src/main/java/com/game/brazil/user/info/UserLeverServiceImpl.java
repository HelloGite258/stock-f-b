package com.game.brazil.user.info;

import com.YLZ.game.constants.BaseConstants;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.game.brazil.opPLayerLog.BrazilOperatePlayerLogInfoService;
import com.game.brazil.user.dto.*;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.*;
import com.game.utils.login.dto.PlayerRedisEntity;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.system.dto.QueryPlayerPageListOutDto;
import org.jeecg.modules.system.entity.brazil.*;
import org.jeecg.modules.system.mapper.brazil.*;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentGameDomainName;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.jeecg.modules.system.mapper.brazil.area.mapper.BrazilAgentInfoMapper;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;

import static com.game.common.constant.StaticConstant.*;

/**
 * @author 13676
 * @date 2025/4/6
 */
@Slf4j
@Service
public class UserLeverServiceImpl implements UserLeverService {

    @Resource
    private BrazilPlayerLoginLogInfoMapper brazilPlayerLoginLogInfoMapper;

    @Resource
    private BrazilPlayerInfoMapper brazilPlayerInfoMapper;

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private BrazilPlayerAttachBankInfoMapper brazilPlayerAttachBankInfoMapper;

    @Resource
    private BrazilPlayerWalletInfoMapper brazilPlayerWalletInfoMapper;

    @Resource
    private BrazilPlayerReferralInfoMapper brazilPlayerReferralInfoMapper;

    @Resource
    private BrazilOperatePlayerLogInfoService brazilOperatePlayerLogInfoService;

    @Resource
    private BrazilAgentGameDomainNameBaseMapper brazilAgentGameDomainNameBaseMapper;

    @Resource
    private BrazilAgentInfoMapper brazilAgentInfoMapper;

    @Resource
    private BrazilPlayerAttachVirtualInfoMapper brazilPlayerAttachVirtualInfoMapper;

    @Resource
    private BrazilVirtualPayInfoMapper brazilVirtualPayInfoMapper;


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
        userInfo.setPhone(playerInfo.getMobile());
        userInfo.setEmail(playerInfo.getMailAddress());
        userInfo.setTake_password(StringUtils.isNotBlank(playerInfo.getSecurityPassword()));
        userInfo.setDeposit_num(playerInfo.getDepositNum());
        userInfo.setUserType(playerInfo.getPlayerRole());
        userInfo.setPoints(BigDecimal.ZERO);
        return userInfo;
    }

    @Override
    public UserLoginOutDto login(UserLoginDto dto) {
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        Long siteId = ThreadLocalUserData.getAgent().getSiteId();
        // 代理账号状态校验
        UserLoginUtils.verifyAgentStatus(agentInfo);
        String playerAccount = null;
        BrazilPlayerInfo playerInfo = null;
        //判断输入的账号是否纯数字-纯数字使用 手机号 尝试登录-如果出现重复直接返回失败
        if (org.apache.commons.lang3.StringUtils.isNumeric(dto.getUser_name())) {

            List<QueryPlayerPageListOutDto> list = brazilPlayerInfoMapper.queryByPhone(siteId, dto.getUser_name());
            if (list != null && list.size() == 1) {
                playerInfo = list.get(0);
            }
        }
        //使用账号拼接登录
        if (playerInfo == null) {
            //获取玩家
            playerAccount = dto.getUser_name().replaceAll(" ", "").toLowerCase(Locale.ROOT);
            String account = agentInfo.getSiteId() + "_" + playerAccount;
            playerInfo = brazilPlayerInfoMapper.queryByVcustId(account);
        }

        if (playerInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1019);
        }
        //玩家账号状态校验
        UserLoginUtils.verifyPlayerStatus(playerInfo);
        //密码错误限制玩家登录
        String loginErrorLockKey = PLAYER_LOGIN_ERROR_LOCK_CACHE + playerInfo.getId();
        if (redisUtil.hasKey(loginErrorLockKey)) {
            //15分钟后在尝试登录
            throw new ServiceBaseException(ServiceErrorCode.ERROR1113);
        }
        String loginErrorKey = PLAYER_LOGIN_ERROR_NUM_CACHE + playerInfo.getId();
        Object object = redisUtil.get(loginErrorKey);
        Integer loginErrorNum = 0;
        if (object != null) {
            loginErrorNum = (Integer) object;
        }
        String url = "password=" + dto.getPassword() + "&salt" + playerInfo.getSalt();
        //密码校验
        String password = MD5Util.MD5Encode(url, "utf8");
        if (!password.equals(playerInfo.getPassword())) {
            loginErrorNum++;
            //密码输入错误-设置缓存 错误次数达到-封禁或限制登录15分钟
            if (loginErrorNum >= 5) {
                //账号锁定
                brazilPlayerInfoMapper.lockPlayer(true, playerInfo.getId());
                //增加操作日志
                //添加玩家操作日志
                String opNotes = String.format("密码连续错误输入5次，自动封禁");
                brazilOperatePlayerLogInfoService.createOperatePlayerLog(
                        playerInfo.getId(),
                        "系统",
                        opNotes,
                        BaseConstants.OP_PLAYER_LOG_CHANGE_STATE);
                //冷静15分钟
                redisUtil.set(loginErrorLockKey, 1, 900);
            }
            //设置登录失败次数
            redisUtil.set(PLAYER_LOGIN_ERROR_NUM_CACHE, loginErrorNum, 600);
            throw new ServiceBaseException(ServiceErrorCode.ERROR1013);
        }
        //记录玩家登录信息
        BrazilPlayerLoginLogInfo loginLog = new BrazilPlayerLoginLogInfo();
        loginLog.setPlayerId(playerInfo.getId());
        loginLog.setLoginTime(LocalDateTime.now());
        loginLog.setLoginIp(ThreadLocalUserData.getUserIp());
        loginLog.setPlayerAccount(playerAccount);
        loginLog.setAgentId(playerInfo.getAgentId());
        //生成玩家token
        String token = UserLoginUtils.attachPlayerInfo(playerInfo, redisUtil, brazilPlayerInfoMapper);
        //返回对象
        UserLoginOutDto outDto = new UserLoginOutDto();
        outDto.setToken(token);
        loginLog.setLoginDomain(ThreadLocalUserData.getUserOrigin());
        brazilPlayerLoginLogInfoMapper.insert(loginLog);
        //更新玩家最后登录信息
        brazilPlayerInfoMapper.updatePlayerLastLoginInfo(playerInfo.getId(), new Date(), ThreadLocalUserData.getUserIp(), loginLog.getDeviceId(), ThreadLocalUserData.getUserOrigin());
        return outDto;
    }

    @Override
    public UserLoginOutDto loginByToken(String token) {
        if (StringUtils.isBlank(token)) {
            throw new ServiceBaseException("token is empty!");
        }
        String key = "FAST_LOGIN:TOKEN:" + token;
        Object object = redisUtil.get(key);
        if (object == null) {
            throw new ServiceBaseException("token is invaild!");
        }
        log.info("快捷登录玩家id：{}", object);
        BrazilPlayerInfo playerInfo = brazilPlayerInfoMapper.selectById(object.toString());
        if (playerInfo == null) {
            throw new ServiceBaseException("Player is not exist!");
        }
        //判断域名是否属于
        if (!playerInfo.getSiteId().equals(ThreadLocalUserData.getAgent().getSiteId())) {
            throw new ServiceBaseException("Player is not match!");
        }
        //玩家账号状态校验
        UserLoginUtils.verifyPlayerStatus(playerInfo);
        //登录成功-删除token
        redisUtil.del(key);
        //记录玩家登录信息
        BrazilPlayerLoginLogInfo loginLog = new BrazilPlayerLoginLogInfo();
        loginLog.setPlayerId(playerInfo.getId());
        loginLog.setLoginTime(LocalDateTime.now());
        loginLog.setLoginIp(ThreadLocalUserData.getUserIp());
        loginLog.setPlayerAccount(playerInfo.getCustId());
        loginLog.setAgentId(playerInfo.getAgentId());
        //生成玩家token
        String authToken = UserLoginUtils.attachPlayerInfo(playerInfo, redisUtil, brazilPlayerInfoMapper);
        //返回对象
        UserLoginOutDto outDto = new UserLoginOutDto();
        outDto.setToken(authToken);
        loginLog.setLoginDomain(ThreadLocalUserData.getUserOrigin());
        brazilPlayerLoginLogInfoMapper.insert(loginLog);
        //更新玩家最后登录信息
        brazilPlayerInfoMapper.updatePlayerLastLoginInfo(playerInfo.getId(), new Date(), ThreadLocalUserData.getUserIp(), loginLog.getDeviceId(), ThreadLocalUserData.getUserOrigin());
        return outDto;
    }


    @Override
    public void bindSecurityPwd(UserSecurityPwdInDto userSecurityPwdInDto) {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        BrazilPlayerInfo playerInfo = player.getPlayerInfo();
        if (playerInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1019);
        }
        if (StringUtils.isNotBlank(playerInfo.getSecurityPassword())) {
            if (StringUtils.isEmpty(userSecurityPwdInDto.getOld_password())) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1034);
            }
            String url = "account=" + playerInfo.getAccountId() + "&password=" + userSecurityPwdInDto.getOld_password() + "&salt" + playerInfo.getSalt();
            if (!playerInfo.getSecurityPassword().equals(MD5Util.MD5Encode(url, "utf8"))) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1034);
            }
        }
        String url = "account=" + playerInfo.getAccountId() + "&password=" + userSecurityPwdInDto.getTake_password() + "&salt" + playerInfo.getSalt();
        playerInfo.setSecurityPassword(MD5Util.MD5Encode(url, "utf8"));
        brazilPlayerInfoMapper.updateById(playerInfo);
    }

    @Override
    public Object getTakeCard(Integer type) {
        if (type.equals(1)) {
            BrazilPlayerAttachBankInfo brazilPlayerAttachBankInfo = brazilPlayerAttachBankInfoMapper.selectOne(new LambdaQueryWrapper<BrazilPlayerAttachBankInfo>()
                    .eq(BrazilPlayerAttachBankInfo::getPlayerId, ThreadLocalUserData.getUser().getPlayerId())
                    .eq(BrazilPlayerAttachBankInfo::getDefaultWithdrawal, true));
            return getTakeCard(brazilPlayerAttachBankInfo);
        } else if (type.equals(2)) {
            return getTakeCardDto();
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
    public void postTakeCard(TakeCardAddInDto takeCardAddInDto) {
        Long count = brazilPlayerAttachBankInfoMapper.selectCount(new LambdaQueryWrapper<BrazilPlayerAttachBankInfo>()
                .eq(BrazilPlayerAttachBankInfo::getPlayerId, ThreadLocalUserData.getUser().getPlayerId()));

        if (count > 0) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1115);
        }
        String card = takeCardAddInDto.getCard().replaceAll(" ", "");
        Long bankCount = brazilPlayerAttachBankInfoMapper.getBankIdByBankNoCount(card, ThreadLocalUserData.getUser().getAgentId());

        if (bankCount > 0) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1017);
        }

        BrazilPlayerAttachBankInfo bankInfo = new BrazilPlayerAttachBankInfo();
        bankInfo.setAgentId(ThreadLocalUserData.getUser().getAgentId());
        bankInfo.setPlayerId(ThreadLocalUserData.getUser().getPlayerId());
        bankInfo.setBankName(takeCardAddInDto.getType());
        bankInfo.setBankCode(card);
        bankInfo.setRealName(takeCardAddInDto.getName());
        bankInfo.setDefaultWithdrawal(true);
        brazilPlayerAttachBankInfoMapper.insert(bankInfo);
    }

    @Override
    public void postTakeUSDTCard(TakeUsdtCardAddInDto dto) {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        BrazilPlayerInfo playerInfo = player.getPlayerInfo();
        if (playerInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1019);
        }
        Long count = brazilPlayerAttachVirtualInfoMapper.selectCount(new LambdaQueryWrapper<BrazilPlayerAttachVirtualInfo>()
                .eq(BrazilPlayerAttachVirtualInfo::getPlayerId, ThreadLocalUserData.getUser().getPlayerId()));

        if (count > 0) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1115);
        }
        BrazilPlayerAttachVirtualInfo virtualInfo = new BrazilPlayerAttachVirtualInfo();
        virtualInfo.setVirtualProtocolType(dto.getType());
        virtualInfo.setAddress(dto.getAccountNo().replaceAll(" ", ""));
        virtualInfo.setAgentId(playerInfo.getAgentId());
        virtualInfo.setPlayerId(playerInfo.getId());
        virtualInfo.setDefaultWithdrawal(true);
        //根据代理查询是否存在相同地址
        if (brazilPlayerAttachVirtualInfoMapper.selectCount(new LambdaQueryWrapper<BrazilPlayerAttachVirtualInfo>()
                .eq(BrazilPlayerAttachVirtualInfo::getAgentId, virtualInfo.getAgentId())
                .eq(BrazilPlayerAttachVirtualInfo::getAddress, virtualInfo.getAddress())) > 0) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1018);
        }
        brazilPlayerAttachVirtualInfoMapper.insert(virtualInfo);
    }

    @Override
    public List<TakeCardDto> deleteTakeCard(Long id) {
        brazilPlayerAttachBankInfoMapper.update(null, new LambdaUpdateWrapper<BrazilPlayerAttachBankInfo>().eq(BrazilPlayerAttachBankInfo::getId, id)
                .eq(BrazilPlayerAttachBankInfo::getPlayerId, ThreadLocalUserData.getUser().getPlayerId())
                .set(BrazilPlayerAttachBankInfo::getDefaultWithdrawal, true));

        brazilPlayerAttachBankInfoMapper.update(null, new LambdaUpdateWrapper<BrazilPlayerAttachBankInfo>().ne(BrazilPlayerAttachBankInfo::getId, id)
                .eq(BrazilPlayerAttachBankInfo::getPlayerId, ThreadLocalUserData.getUser().getPlayerId())
                .set(BrazilPlayerAttachBankInfo::getDefaultWithdrawal, false));
        return getTakeCardDto();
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
    public void getUserPersonData(UserPersonInDto userPersonInDto) {
        // 用户账号去除空格
        userPersonInDto.setUsername(userPersonInDto.getUsername().replaceAll(" ", ""));
        // 判断玩家账号是否重复
        checkPlayerAccountByExist(userPersonInDto.getUsername(), ThreadLocalUserData.getAgent().getSiteId(),ThreadLocalUserData.getUser().getPlayerId());
        //判断手机号是否重复
        Long count = brazilPlayerInfoMapper.selectCount(
                new LambdaQueryWrapper<BrazilPlayerInfo>()
                        .eq(BrazilPlayerInfo::getMobile, userPersonInDto.getPhone())
                        .ne(BrazilPlayerInfo::getId, ThreadLocalUserData.getUser().getPlayerId())
        );
        if (count > 0) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1114);
        }
        brazilPlayerInfoMapper.update(null, new LambdaUpdateWrapper<BrazilPlayerInfo>()
                .eq(BrazilPlayerInfo::getId, ThreadLocalUserData.getUser().getPlayerId())
                .set(BrazilPlayerInfo::getMailAddress, userPersonInDto.getEmail())
                .set(BrazilPlayerInfo::getCustId, userPersonInDto.getUsername())
                .set(BrazilPlayerInfo::getMobile, userPersonInDto.getPhone()));
    }

    @Override
    public void getUserPersonData(UserPersonPutInDto userPersonInDto) {
        BrazilPlayerInfo playerInfo = brazilPlayerInfoMapper.selectById(ThreadLocalUserData.getUser().getPlayerId());
        String password = "password=" + userPersonInDto.getOld_password() + "&salt" + playerInfo.getSalt();
        if (!MD5Util.MD5Encode(password, "utf8").equals(playerInfo.getPassword())) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR4015);
        }
        if (userPersonInDto.getNew_password().length() < 6) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR4016);
        }
        if (!userPersonInDto.getNew_password().equals(userPersonInDto.getConfirm_password())) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1107);
        }
        String takePassword = "password=" + userPersonInDto.getNew_password() + "&salt" + playerInfo.getSalt();
        playerInfo.setPassword(MD5Util.MD5Encode(takePassword, "utf8"));
        brazilPlayerInfoMapper.updateById(playerInfo);
    }

    private Long getCacheId(String... keys) {
        for (String key : keys) {
            Object val = redisUtil.get(key);
            Long id = safeParseLong(val);
            if (id != null) {
                return id;
            }
        }
        return null;
    }

    private Long safeParseLong(Object obj) {
        if (obj == null) return null;
        try {
            return Long.valueOf(obj.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserLoginOutDto regis(UserRegisDto dto) {
        if (!dto.getPassword().equals(dto.getPassword2())) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1107);
        }
        if (dto.getPassword().length() < 6) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR4016);
        }
        //设置代理信息
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        if (agentInfo.getSiteId() == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
        }
        //获取站点信息
        AgentGameDomainName agentGameDomainName = brazilAgentGameDomainNameBaseMapper.selectById(agentInfo.getSiteId());
        if (agentGameDomainName == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1110);
        }
        Long siteId = ThreadLocalUserData.getAgent().getSiteId();
        Long agentId = null;
        String ip = ThreadLocalUserData.getUserIp();

        //从缓存拿到 设置的怕邀请码
        String key = "FB:REGIS:" + ip;
        String keyAgent = "FB:REGIS_AGENT:" + ip;

        String key2 = "FB:REGIS:" + siteId + ":" + ip;
        String keyAgent2 = "FB:REGIS_AGENT:" + siteId + ":" + ip;

        Long cacheParentId = getCacheId(key2, key);
        Long cacheAgentId = getCacheId(keyAgent2, keyAgent);
        //头部参数拿-会比ip取保险
        if (ThreadLocalUserData.getHAgentId() != null) cacheAgentId = ThreadLocalUserData.getHAgentId();

        //必填邀请码开启
        if (agentGameDomainName.getMustInviteStatus() != null && agentGameDomainName.getMustInviteStatus()) {
            //如果都为空  进行判断
            if ((dto.getFather1() == null || dto.getFather1() == 0)
                    && StringUtils.isBlank(dto.getInviteCode()) && cacheParentId == null && cacheAgentId == null) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1111);
            }
        }

        //设置玩家邀请码
        if (StringUtils.isBlank(dto.getInviteCode()) && cacheParentId != null
                && (dto.getFather1() == null || dto.getFather1() == 0)) {
            dto.setFather1(cacheParentId);
        }

        //设置代理邀请码
        if ((dto.getFather1() == null || dto.getFather1() == 0)) {
            if (StringUtils.isNotBlank(dto.getInviteCode())) {
                agentId = getAgentId(dto.getInviteCode());
            } else if (cacheAgentId != null) {
                agentId = getAgentId(cacheAgentId.toString());
            }
        }
        //代理账号状态校验
        PlayerLoginUtils.verifyAgentStatus(agentInfo);
        //判断上级账号是否存在
        BrazilPlayerInfo parentPlayer = null;
        //如果邀请码为空-则获取redis缓存 判断是否存在第一次进入时的邀请码
        if (dto.getFather1() != null && dto.getFather1() != 0) {
            // 判断转介账号是否是自己
            Long referralCode = dto.getFather1();
            //获取推荐人信息
            parentPlayer = brazilPlayerInfoMapper.selectOne(
                    new LambdaQueryWrapper<BrazilPlayerInfo>()
                            .eq(BrazilPlayerInfo::getId, referralCode));
            if (parentPlayer == null) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1010);
            }
            //判断站点是否统一
            if (!parentPlayer.getSiteId().equals(siteId)) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1010);
            }
        }

        if (StringUtils.isNotBlank(dto.getInviteCode()) && agentId == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1010);
        }

        // 用户账号去除空格
        dto.setUser_name(dto.getUser_name().replaceAll(" ", ""));
        // 判断玩家账号是否重复
        checkPlayerAccount(dto.getUser_name(), agentInfo.getSiteId());
        //判断手机号是否重复
        Long count = brazilPlayerInfoMapper.selectCount(
                new LambdaQueryWrapper<BrazilPlayerInfo>()
                        .eq(BrazilPlayerInfo::getMobile, dto.getMobile())
        );
        if (count > 0) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1114);
        }
        // 生成玩家账号
        BrazilPlayerInfo playerInfoData = new BrazilPlayerInfo();
        playerInfoData.setAccountId((agentInfo.getAreaCode() + UUID.randomUUID().toString().replaceAll("-", "")).substring(0, 10).toLowerCase(Locale.ROOT));
        String salt = StringUtils.randomGen(8);
        playerInfoData.setSalt(salt);
        String url = "password=" + dto.getPassword() + "&salt" + salt;
        playerInfoData.setPassword(MD5Util.MD5Encode(url, "utf8"));
        //设置玩家货币
        playerInfoData.setCurrencyId(agentInfo.getCurrency());
        playerInfoData.setCurrencyCode(agentInfo.getCurrencyCode());
        playerInfoData.setAreaId(agentInfo.getAreaId());
        playerInfoData.setAreaCode(agentInfo.getAreaCode());
        playerInfoData.setSiteId(agentInfo.getSiteId());
        playerInfoData.setRegisterIp(ThreadLocalUserData.getUserIp());
        playerInfoData.setLastLoginIp(ThreadLocalUserData.getUserIp());
        playerInfoData.setLastLoginTime(new Date());

        String playerAccount = dto.getUser_name();
        playerInfoData.setCustId(playerAccount);
        playerInfoData.setReferralId(playerAccount);
        playerInfoData.setLockFlag(0);
        playerInfoData.setDelFlag(0);
        playerInfoData.setMobile(dto.getMobile());
        //获取上级
        if (parentPlayer != null) {
            playerInfoData.setAgentId(parentPlayer.getAgentId());
        } else if (agentId != null) {
            playerInfoData.setAgentId(agentId);
        } else {
            playerInfoData.setAgentId(agentInfo.getDefaultAgentId() == null ? agentInfo.getId() : agentInfo.getDefaultAgentId());
        }
        brazilPlayerInfoMapper.insert(playerInfoData);
        // 生成玩家钱包数据
        BrazilPlayerWalletInfo data = new BrazilPlayerWalletInfo();
        data.setPlayerId(playerInfoData.getId());
        data.setMoney(BigDecimal.ZERO);
        brazilPlayerWalletInfoMapper.insert(data);
        // 生成转介信息
        if (parentPlayer != null) {
            //获取推介人的邀请信息
            BrazilPlayerReferralInfo parentReferralInfo = brazilPlayerReferralInfoMapper.selectOne(
                    new LambdaQueryWrapper<BrazilPlayerReferralInfo>()
                            .eq(BrazilPlayerReferralInfo::getPlayerId, parentPlayer.getId()));
            JSONArray path = new JSONArray();
            if (parentReferralInfo == null || parentReferralInfo.getPath() == null) {
                path.add(parentPlayer.getId());
            } else {
                path = parentReferralInfo.getPath();
            }
            path.add(playerInfoData.getId());
            BrazilPlayerReferralInfo referralInfo = new BrazilPlayerReferralInfo();
            referralInfo.setPlayerId(playerInfoData.getId());
            referralInfo.setParentPlayerId(parentPlayer.getId());
            referralInfo.setParentPlayerAccount(parentPlayer.getCustId());
            referralInfo.setPath(path);
            referralInfo.setAvailFlag(false);
            referralInfo.setCreateTime(new Date());
            brazilPlayerReferralInfoMapper.insert(referralInfo);
        }
        //记录玩家登录信息
        BrazilPlayerLoginLogInfo loginLog = new BrazilPlayerLoginLogInfo();
        loginLog.setPlayerId(playerInfoData.getId());
        loginLog.setLoginTime(LocalDateTime.now());
        loginLog.setLoginIp(ThreadLocalUserData.getUserIp());
        loginLog.setPlayerAccount(playerAccount);
        loginLog.setAgentId(playerInfoData.getAgentId());
        loginLog.setLoginDomain(ThreadLocalUserData.getUserOrigin());
        brazilPlayerLoginLogInfoMapper.insert(loginLog);
        //生成玩家token
        return new UserLoginOutDto().setToken(UserLoginUtils.attachPlayerInfo(brazilPlayerInfoMapper.queryByVcustId(playerInfoData.getSiteId() + "_" + playerAccount.toLowerCase()), redisUtil, brazilPlayerInfoMapper));
    }

    @Override
    public void setRegisIp(String code, HttpServletRequest request) {
        if (StringUtils.isNotBlank(code)) {
            Long siteId = ThreadLocalUserData.getAgent().getSiteId();
            code = code.replace(" ", "");
            String ip = ThreadLocalUserData.getUserIp();
            redisUtil.set("FB:REGIS:" + siteId + ":" + ip, code, 1800);
        }
    }

    @Override
    public void setRegisIpAgentInviteCode(String code, HttpServletRequest request) {
        if (StringUtils.isNotBlank(code)) {
            Long siteId = ThreadLocalUserData.getAgent().getSiteId();
            code = code.replace(" ", "");
            String ip = ThreadLocalUserData.getUserIp();
            redisUtil.set("FB:REGIS_AGENT:" + siteId + ":" + ip, code, 1800);
        }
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


    @NotNull
    private List<TakeCardDto> getTakeCardDto() {
        List<BrazilPlayerAttachBankInfo> brazilPlayerAttachBankInfos = brazilPlayerAttachBankInfoMapper.selectList(new LambdaQueryWrapper<BrazilPlayerAttachBankInfo>()
                .eq(BrazilPlayerAttachBankInfo::getPlayerId, ThreadLocalUserData.getUser().getPlayerId())
                .orderByDesc(BrazilPlayerAttachBankInfo::getDefaultWithdrawal));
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
            takeCardDto.setName(bankInfo.getRealName());
            takeCardDto.setCard(bankInfo.getBankCode().substring(0, 4) + "****");
            takeCardDto.setType(bankInfo.getBankName());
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

    public void checkPlayerAccount(String playerAccount, Long agentId) {
        log.info("玩家账号----------{}", playerAccount);

        // 允许 Unicode 字母、数字、下划线和连字符，长度限制 6-15
        Pattern pattern = Pattern.compile("^[\\p{L}\\p{N}_-]{4,16}$", Pattern.UNICODE_CHARACTER_CLASS);

        // 至少包含一个字母（Unicode 范围）
        Pattern patternLetter = Pattern.compile(".*\\p{L}.*", Pattern.UNICODE_CHARACTER_CLASS);

        // 是否是纯数字
        Pattern patternNum = Pattern.compile("^\\d+$");

        boolean usernameValid = pattern.matcher(playerAccount).matches();
        boolean containsLetter = patternLetter.matcher(playerAccount).matches();
        boolean isOnlyNumber = patternNum.matcher(playerAccount).matches();
        // 条件：必须整体匹配 + 至少包含字母 或是纯数字
        if (!usernameValid || (!containsLetter && !isOnlyNumber)) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1015);
        }

        String vcustId = agentId + "_" + playerAccount.toLowerCase(Locale.ROOT);

        // 判断用户名是否已注册
        Long count = brazilPlayerInfoMapper.selectCount(
                new LambdaQueryWrapper<BrazilPlayerInfo>()
                        .eq(BrazilPlayerInfo::getVCustId, vcustId)
        );
        if (count > 0) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1014);
        }
    }
    public void checkPlayerAccountByExist(String playerAccount, Long agentId,Long playerId) {
        log.info("玩家账号----------{}", playerAccount);

        // 允许 Unicode 字母、数字、下划线和连字符，长度限制 6-15
        Pattern pattern = Pattern.compile("^[\\p{L}\\p{N}_-]{4,16}$", Pattern.UNICODE_CHARACTER_CLASS);

        // 至少包含一个字母（Unicode 范围）
        Pattern patternLetter = Pattern.compile(".*\\p{L}.*", Pattern.UNICODE_CHARACTER_CLASS);

        // 是否是纯数字
        Pattern patternNum = Pattern.compile("^\\d+$");

        boolean usernameValid = pattern.matcher(playerAccount).matches();
        boolean containsLetter = patternLetter.matcher(playerAccount).matches();
        boolean isOnlyNumber = patternNum.matcher(playerAccount).matches();
        // 条件：必须整体匹配 + 至少包含字母 或是纯数字
        if (!usernameValid || (!containsLetter && !isOnlyNumber)) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1015);
        }

        String vcustId = agentId + "_" + playerAccount.toLowerCase(Locale.ROOT);

        // 判断用户名是否已注册
        Long count = brazilPlayerInfoMapper.selectCount(
                new LambdaQueryWrapper<BrazilPlayerInfo>()
                        .eq(BrazilPlayerInfo::getVCustId, vcustId)
                        .ne(BrazilPlayerInfo::getId, playerId)
        );
        if (count > 0) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1014);
        }
    }

    private Long getAgentId(String inviteCode) {
        if (StringUtils.isNotBlank(inviteCode)) {
            AgentInfo agentInfo1 = brazilAgentInfoMapper.selectOne(new LambdaQueryWrapper<AgentInfo>()
                    .eq(AgentInfo::getInviteCode, inviteCode));
            if (agentInfo1 != null) {
                String userOrigin = ThreadLocalUserData.getUserOrigin();
                if (brazilAgentGameDomainNameBaseMapper.queryCountByDomainAgent(userOrigin, agentInfo1.getId()) > 0) {
                    return agentInfo1.getId();
                }
            }
        }
        return null;
    }

}
