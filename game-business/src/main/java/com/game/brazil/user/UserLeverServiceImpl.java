package com.game.brazil.user;

import com.YLZ.game.constants.BaseConstants;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.game.brazil.config.SystemConfigService;
import com.game.brazil.config.dto.GameRtpBlackLevelDto;
import com.game.brazil.deduct.DeductConfigService;
import com.game.brazil.deduct.DepositCommissionConfigService;
import com.game.brazil.opPLayerLog.BrazilOperatePlayerLogInfoService;
import com.game.brazil.user.dto.*;
import com.game.business.carouse.GameCarouseInfoService;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
import com.game.business.webConfig.WebConfigService;
import com.game.business.webConfig.dto.out.WebConfigOutDto;
import com.game.common.constant.StaticConstant;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.*;
import com.game.utils.login.dto.PlayerRedisEntity;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.jeecg.modules.brazil.base.utils.TimeUtils;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.system.dto.QueryPlayerPageListOutDto;
import org.jeecg.modules.system.entity.brazil.*;
import org.jeecg.modules.system.mapper.brazil.*;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentGameDomainName;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.jeecg.modules.system.mapper.brazil.area.mapper.BrazilAgentInfoMapper;
import org.jeecg.modules.system.mapper.brazil.currency.entity.CurrencyInfo;
import org.jeecg.modules.system.mapper.brazil.currency.mapper.BrazilCurrencyInfoMapper;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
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
    private WebConfigService webConfigService;

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private BrazilPlayerAttachBankInfoMapper brazilPlayerAttachBankInfoMapper;

    @Resource
    private BrazilPlayerWalletInfoMapper brazilPlayerWalletInfoMapper;

    @Resource
    private BrazilPlayerReferralInfoMapper brazilPlayerReferralInfoMapper;

    @Resource
    private BrazilPlayerWalletInfoService brazilPlayerWalletInfoService;

    @Resource
    private SystemConfigService systemConfigService;
    @Resource
    BrazilOperatePlayerLogInfoService brazilOperatePlayerLogInfoService;
    @Resource
    private BrazilUserBindPlayerInfoMapper brazilUserBindPlayerInfoMapper;
    @Resource
    DeductConfigService deductConfigService;
    @Resource
    BrazilAgentGameDomainNameBaseMapper brazilAgentGameDomainNameBaseMapper;

    @Resource
    BrazilAgentInfoMapper brazilAgentInfoMapper;
    @Resource
    BrazilPlayerVipInfoMapper brazilPlayerVipInfoMapper;
    @Resource
    DepositCommissionConfigService depositCommissionConfigService;
    @Resource
    BrazilPlayerAffiliateInfoMapper brazilPlayerAffiliateInfoMapper;

    @Resource
    private GameCarouseInfoService gameCarouseInfoService;
    @Resource
    BrazilCurrencyInfoMapper brazilCurrencyInfoMapper;

    @Resource
    private BrazilPlayerAttachVirtualInfoMapper brazilPlayerAttachVirtualInfoMapper;

    @Autowired(required = false) // 这个可以解决idea报错
    @Qualifier("restTemplate") // 表示根据名称来找bean
    private RestTemplate restTemplate;

    public static void main(String[] args) {
        String text = "103040";
        if (org.apache.commons.lang3.StringUtils.isNumeric(text)) {
            log.info("是");
        } else {
            log.info("否");

        }
    }

    @Override
    public UserInfo getGameUser() {
        PlayerRedisEntity redisEntity = ThreadLocalUserData.getUser();
        BrazilPlayerInfo playerInfo = redisEntity.getPlayerInfo();
        UserInfo userInfo = new UserInfo();
        userInfo.setCurrency(playerInfo.getCurrencyCode());
        userInfo.setAgent_id(redisEntity.getAgentId());
        userInfo.setId(redisEntity.getPlayerId());
        userInfo.setUser_name(redisEntity.getCustId());
        userInfo.setNow_game(playerInfo.getGrowthValue());
        userInfo.setNow_deposit(playerInfo.getTotalin());
        userInfo.setMoney(playerInfo.getMoney());
        userInfo.setPoints(0);
        userInfo.setVip_lever(playerInfo.getStatus());
        userInfo.setTake_password(StringUtils.isNotBlank(playerInfo.getSecurityPassword()) ? 1 : 0);
        userInfo.setDeposit_num(playerInfo.getDepositNum());
        userInfo.setTake_game(redisEntity.getPlayerInfo().getWithdrawLimitAmount());
        userInfo.setUserType(playerInfo.getPlayerRole());
        //测试玩家-余额不足时自动加钱
        if (playerInfo.getPlayerRole().equals(BaseConstants.PLAYER_ROLE_TEST)) {
            JSONObject baseConfig = systemConfigService.getSystemConfig(playerInfo.getSiteId(), "baseConfig");
            BigDecimal testUserInitCoins = baseConfig.getBigDecimal("test_user_init_coins");
            //小于测试玩家初始余额一半时 加钱
            if (testUserInitCoins != null && playerInfo.getMoney().compareTo(testUserInitCoins.divide(new BigDecimal("2"), 2, BigDecimal.ROUND_UP)) < 0) {
                // 设置订单id
                String txId = playerInfo.getAccountId() + "-" + UUID.randomUUID();
                // 更新钱包数据-上分 1000
                OpPlayerBalanceInDto opPlayerBalanceInDto = new OpPlayerBalanceInDto();
                opPlayerBalanceInDto.setTransactionId(txId);
                opPlayerBalanceInDto.setPlayerId(playerInfo.getId());
                opPlayerBalanceInDto.setAgentId(playerInfo.getAgentId());
                opPlayerBalanceInDto.setOpAmount(testUserInitCoins);
                opPlayerBalanceInDto.setOperateType(BaseConstants.WALLET_LOG_OPERATE_TEST_UP_1000);
                opPlayerBalanceInDto.setOperateSource("TEST player automatic up " + testUserInitCoins.toString());
                brazilPlayerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
                //playerInfo.setDepositNum(playerInfo.getDepositNum() + 1);
                //brazilPlayerInfoMapper.updateById(player);
                userInfo.setMoney(playerInfo.getMoney().add(testUserInitCoins));
            }
        }
        return userInfo;
    }

    @Override
    public UserLoginOutDto login(UserLoginDto dto) {
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        Long siteId = ThreadLocalUserData.getAgent().getSiteId();
        //获取系统配置
        JSONObject baseConfig = systemConfigService.getSystemConfig(siteId, "baseConfig");
        Integer wrongLoginConfig = baseConfig.getInteger("wrong_password_limit");
        // 代理账号状态校验
        UserLoginUtils.verifyAgentStatus(agentInfo);
        String playerAccount = null;
        BrazilPlayerInfo playerInfo = null;
        //判断输入的账号是否纯数字-纯数字使用id尝试登录
//        if (org.apache.commons.lang3.StringUtils.isNumeric(dto.getUser_name())) {
//            playerInfo = brazilPlayerInfoMapper.queryBytId(Long.valueOf(dto.getUser_name()));
//            if (playerInfo != null) {
//                //判断agentid是否属于该站点
//                Long sId = brazilAgentGameDomainNameBaseMapper.querySiteId(playerInfo.getAgentId());
//                if (sId == null || !sId.equals(siteId)) {
//                    playerInfo = null;
//                } else {
//                    playerAccount = playerInfo.getCustId().toLowerCase(Locale.ROOT);
//                }
//            }
//        }

        //判断输入的账号是否纯数字-纯数字使用 手机号 尝试登录-如果出现重复直接返回失败
        if (org.apache.commons.lang3.StringUtils.isNumeric(dto.getUser_name())) {

             List<QueryPlayerPageListOutDto> list= brazilPlayerInfoMapper.queryByPhone(siteId,dto.getUser_name());
            if (list != null && list.size() == 1) {
                playerInfo=list.get(0);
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
            if (loginErrorNum >= 5 && wrongLoginConfig != null) {
                if (wrongLoginConfig == 0) {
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
                } else if (wrongLoginConfig == 1) {//冷静15分钟
                    redisUtil.set(loginErrorLockKey, 1, 900);
                }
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
        log.info("快捷登录玩家id：{}",object);
        BrazilPlayerInfo playerInfo = brazilPlayerInfoMapper.selectById(object.toString());
        if (playerInfo == null) {
            throw new ServiceBaseException("Player is not exist!");
        }
        //判断域名是否属于
        if (!playerInfo.getSiteId().equals(ThreadLocalUserData.getAgent().getSiteId()) ) {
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
    public String pointsLuck() {
        return null;
    }


    @Override
    public void bindSecurityPwd(UserSecurityPwdInDto userSecurityPwdInDto) {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        BrazilPlayerInfo playerInfo = player.getPlayerInfo();
        if (playerInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1019);
        }
        if (StringUtils.isNotBlank(playerInfo.getSecurityPassword())) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1034);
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
    public Object getTakeUsdtCard(Integer type) {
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
    public Boolean putTakeCard(Integer type, String takePassword) {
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
        bankInfo.setPix(takeCardAddInDto.getPhone());
        bankInfo.setRealName(takeCardAddInDto.getName());
        bankInfo.setDefaultWithdrawal(true);
        brazilPlayerAttachBankInfoMapper.insert(bankInfo);
    }

    @Override
    public void postTakeUsdtCard(TakeUsdtCardAddInDto dto) {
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
        virtualInfo.setVirtualAccountName(dto.getRemark());
        virtualInfo.setAddress(dto.getWallet().replaceAll(" ", ""));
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
    public List<TakeUsdtCardDto> updateTakeUsdtCard(Long id) {
        brazilPlayerAttachVirtualInfoMapper.update(null, new LambdaUpdateWrapper<BrazilPlayerAttachVirtualInfo>().eq(BrazilPlayerAttachVirtualInfo::getId, id)
                .eq(BrazilPlayerAttachVirtualInfo::getPlayerId, ThreadLocalUserData.getUser().getPlayerId())
                .set(BrazilPlayerAttachVirtualInfo::getDefaultWithdrawal, true));

        brazilPlayerAttachVirtualInfoMapper.update(null, new LambdaUpdateWrapper<BrazilPlayerAttachVirtualInfo>().ne(BrazilPlayerAttachVirtualInfo::getId, id)
                .eq(BrazilPlayerAttachVirtualInfo::getPlayerId, ThreadLocalUserData.getUser().getPlayerId())
                .set(BrazilPlayerAttachVirtualInfo::getDefaultWithdrawal, false));
        return getTakeUsdtCardDto();
    }

    @Override
    public UserPersonOutDto getUserPersonData() {
        BrazilPlayerInfo brazilPlayerInfo = ThreadLocalUserData.getUser().getPlayerInfo();
        return new UserPersonOutDto().setUser_id(brazilPlayerInfo.getId())
                .setFb(brazilPlayerInfo.getFacebook())
                .setTe(brazilPlayerInfo.getTelegram())
                .setEmail(brazilPlayerInfo.getMailAddress())
                .setWs(brazilPlayerInfo.getWhatsApp());
    }

    @Override
    public void getUserPersonData(UserPersonInDto userPersonInDto) {
        brazilPlayerInfoMapper.update(null, new LambdaUpdateWrapper<BrazilPlayerInfo>()
                .eq(BrazilPlayerInfo::getId, ThreadLocalUserData.getUser().getPlayerId())
                .set(BrazilPlayerInfo::getMailAddress, userPersonInDto.getEmail()));
    }

    @Override
    public void getUserPersonData(Integer type, UserPersonPutInDto userPersonInDto) {
        if (type.equals(1) && StringUtils.isNotBlank(userPersonInDto.getPassword()) || StringUtils.isNotBlank(userPersonInDto.getTake_password())) {
            BrazilPlayerInfo playerInfo = brazilPlayerInfoMapper.selectById(ThreadLocalUserData.getUser().getPlayerId());

            if (StringUtils.isNotBlank(userPersonInDto.getPassword())) {
                String password = "password=" + userPersonInDto.getPassword() + "&salt" + playerInfo.getSalt();
                playerInfo.setPassword(MD5Util.MD5Encode(password, "utf8"));
            }

            if (StringUtils.isNotBlank(userPersonInDto.getTake_password())) {
                String securityPassword = "account=" + playerInfo.getAccountId() + "&password=" + userPersonInDto.getTake_password() + "&salt" + playerInfo.getSalt();
                playerInfo.setSecurityPassword(MD5Util.MD5Encode(securityPassword, "utf8"));
            }

            brazilPlayerInfoMapper.updateById(playerInfo);
        }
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
        if (dto != null && StringUtils.isNotBlank(dto.getPhone())) {
            dto.setPhone(dto.getPhone().replace(" ", ""));
        }

        if (!dto.getPassword().equals(dto.getPassword2())) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1107);
        }

        //设置代理信息
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        //判断是否维护
        if (agentInfo.getMaintain() != null && agentInfo.getMaintain()) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1105);
        }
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
        String keyWorker = "FB:REGIS_WORKER:" + ip;

        String key2 = "FB:REGIS:" + siteId + ":" + ip;
        String keyAgent2 = "FB:REGIS_AGENT:" + siteId + ":" + ip;
        String keyWorker2 = "FB:REGIS_WORKER:" + siteId + ":" + ip;

        Long cacheParentId = getCacheId(key2, key);
        Long cacheAgentId = getCacheId(keyAgent2, keyAgent);
        Long cacheWorkerId = getCacheId(keyWorker2, keyWorker);
        //头部参数拿-会比ip取保险
        if (ThreadLocalUserData.getHAgentId() != null) cacheAgentId = ThreadLocalUserData.getHAgentId();
        if (ThreadLocalUserData.getHWorkerId() != null) cacheWorkerId = ThreadLocalUserData.getHWorkerId();


        //必填邀请码开启
        if (agentGameDomainName.getMustInviteStatus() != null && agentGameDomainName.getMustInviteStatus()) {
            //如果都为空  进行判断
            if ((dto.getFather1() == null || dto.getFather1() == 0) && dto.getWorkerId() == null
                    && org.apache.commons.lang3.StringUtils.isBlank(dto.getInviteCode())) {
                //3个邀请码同时判断缓存中 是否存在
                if (cacheParentId == null && cacheAgentId == null && cacheWorkerId == null) {
                    throw new ServiceBaseException(ServiceErrorCode.ERROR1111);
                }
            }

        }

        //设置玩家邀请码
        if (org.apache.commons.lang3.StringUtils.isBlank(dto.getInviteCode()) && ObjectUtils.isEmpty(dto.getWorkerId())
                && cacheParentId != null
                && (dto.getFather1() == null || dto.getFather1() == 0)) {
            dto.setFather1(cacheParentId);
        }

        //设置业务员邀请码
        if (org.apache.commons.lang3.StringUtils.isBlank(dto.getInviteCode())
                && (dto.getFather1() == null || dto.getFather1() == 0)
                && cacheWorkerId != null && dto.getWorkerId() == null) {
            dto.setWorkerId(cacheWorkerId);
        }

        //设置代理邀请码
        if((dto.getFather1() == null || dto.getFather1() == 0)
                && ObjectUtils.isEmpty(dto.getWorkerId())){
            if (org.apache.commons.lang3.StringUtils.isNotBlank(dto.getInviteCode())) {
                agentId = getAgentId(dto.getInviteCode());
            } else if (cacheAgentId != null) {
                agentId = getAgentId(cacheAgentId.toString());
            }
        }
        //代理账号状态校验
        PlayerLoginUtils.verifyAgentStatus(agentInfo);
        //手机号重复校验
        if(StringUtils.isNotBlank(dto.getPhone())){
            Long count = brazilPlayerInfoMapper.selectCount(
                    new LambdaQueryWrapper<BrazilPlayerInfo>()
                            .eq(BrazilPlayerInfo::getMobile,dto.getPhone())
                            .eq(BrazilPlayerInfo::getSiteId,agentInfo.getSiteId())
            );
            if(count>0){
                throw new ServiceBaseException(ServiceErrorCode.ERROR1114);
            }
        }
        //注册ip最大数校验
        //获取系统配置
        JSONObject baseConfig = systemConfigService.getSystemConfig(agentInfo.getSiteId());
        Integer ipRegisterLimit = baseConfig.getJSONObject("baseConfig").getInteger("ip_register_limit");
        if (ipRegisterLimit != null && ipRegisterLimit > 0) {
            //记录下当前输入的账号已被限制、预防换ip继续注册
            String registerSameIpLimit = PLAYER_REGISTER_SameIp_Account_CACHE + dto.getUser_name();
            if (redisUtil.hasKey(registerSameIpLimit)) {
                throw new ServiceBaseException("Your IP has registered multiple accounts!");
            }
            //查询已注册的ip玩家数量
            Integer ipregisterCount = brazilPlayerInfoMapper.queryRegisterIpCount(agentInfo.getDefaultAgentId(), ThreadLocalUserData.getUserIp());
            if (ipregisterCount >= ipRegisterLimit) {
                redisUtil.set(registerSameIpLimit, 1, 3600);
                throw new ServiceBaseException("Your IP has registered multiple accounts!");
            }
        }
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
        // 生成玩家账号
        BrazilPlayerInfo playerInfoData = new BrazilPlayerInfo();
        playerInfoData.setAccountId((agentInfo.getAreaCode() + UUID.randomUUID().toString().replaceAll("-", "")).substring(0, 10).toLowerCase(Locale.ROOT));
        String salt = StringUtils.randomGen(8);
        playerInfoData.setSalt(salt);
        String url = "password=" + dto.getPassword() + "&salt" + salt;
        playerInfoData.setPassword(MD5Util.MD5Encode(url, "utf8"));
        //设置玩家货币
        if(org.apache.commons.lang3.StringUtils.isNotBlank(dto.getCurrencyCode())){
            //获取货币信息
            CurrencyInfo currencyInfo=brazilCurrencyInfoMapper.selectOne(
                    new LambdaQueryWrapper<CurrencyInfo>()
                            .eq(CurrencyInfo::getCurrencyCode,dto.getCurrencyCode())
                            .last(" limit 1 ")
            );
            if(currencyInfo==null){
                throw new ServiceBaseException(ServiceErrorCode.ERROR999);
            }
            playerInfoData.setCurrencyId(currencyInfo.getId());
            playerInfoData.setCurrencyCode(currencyInfo.getCurrencyCode());
        }else{
            playerInfoData.setCurrencyId(agentInfo.getCurrency());
            playerInfoData.setCurrencyCode(agentInfo.getCurrencyCode());
        }
        playerInfoData.setAreaId(agentInfo.getAreaId());
        playerInfoData.setAreaCode(agentInfo.getAreaCode());
        playerInfoData.setSiteId(agentInfo.getSiteId());
        playerInfoData.setRegisterIp(ThreadLocalUserData.getUserIp());
        playerInfoData.setLastLoginIp(ThreadLocalUserData.getUserIp());
        playerInfoData.setLastLoginTime(new Date());

        String playerAccount = dto.getUser_name();
        playerInfoData.setCustId(playerAccount);
        playerInfoData.setReferralId(playerAccount);
        if(org.apache.commons.lang3.StringUtils.isNotBlank(dto.getMobileCode())){
            playerInfoData.setMobile(dto.getMobileCode()+dto.getPhone());
        }else{
            playerInfoData.setMobile(dto.getPhone());
        }
        playerInfoData.setLockFlag(0);
        //VIP默认等级-从系统配置获取
        Integer status = baseConfig.getJSONObject("baseConfig").containsKey("default_vip_level") ? baseConfig.getJSONObject("baseConfig").getInteger("default_vip_level") : 0;
/*        if (agentInfo.getSiteId() != null) {
            BrazilPlayerVipInfo brazilPlayerVipInfo = brazilPlayerVipInfoMapper.selectOne(new LambdaQueryWrapper<BrazilPlayerVipInfo>()
                    .eq(BrazilPlayerVipInfo::getAgentId, agentInfo.getSiteId())
                    .orderByAsc(BrazilPlayerVipInfo::getVipLevel)
                    .last(" limit 1"));
            if (brazilPlayerVipInfo != null) {
                status = brazilPlayerVipInfo.getVipLevel();
            }
        }*/
        playerInfoData.setStatus(status);
        playerInfoData.setDelFlag(0);
        if (StringUtils.isNotBlank(dto.getTrue_name())) {
            playerInfoData.setRealName(dto.getTrue_name());
        }
        //获取业务员
        if (parentPlayer != null) {
            //获取上级是否有绑定业务员id
            playerInfoData.setAgentId(parentPlayer.getAgentId());
            playerInfoData.setWorkerId(parentPlayer.getWorkerId());
        } else if (dto.getWorkerId() != null) {
            BrazilUserBindPlayerInfo worker = brazilUserBindPlayerInfoMapper.selectById(dto.getWorkerId());
            if (worker != null) {
                //判断业务员的站点id是否对应
                Long workerSiteId = brazilAgentGameDomainNameBaseMapper.querySiteId(worker.getAgentId());
                if (!workerSiteId.equals(siteId)) {
                    throw new ServiceBaseException(ServiceErrorCode.ERROR1010);
                }
                playerInfoData.setWorkerId(worker.getId());
                playerInfoData.setAgentId(worker.getAgentId());
            }
        } else if (agentId != null) {
            playerInfoData.setAgentId(agentId);
        } else {
            playerInfoData.setAgentId(agentInfo.getDefaultAgentId() == null ? agentInfo.getId() : agentInfo.getDefaultAgentId());
        }
        //代理掉链接 判断
        JSONObject agentConfig = baseConfig.getJSONObject("agentConfig");
        //掉链接 概率
        Integer drop_link_rate = agentConfig.getInteger("drop_link_rate");
        //每日掉链接 人数  大于该值 不掉链接
        Integer daily_agent_drop_link_count = agentConfig.getInteger("daily_agent_drop_link_count");
        if (daily_agent_drop_link_count != null && daily_agent_drop_link_count > 0) {
            //获取该上级玩家今日掉链接数量
            String dropLinkNumKey = PLAYER_REFERRAL_DROP_LINK_NUM_CACHE + TimeUtils.dateToStr2(new Date()) + ":" + playerInfoData.getAgentId();
            Object dropLinkObj = redisUtil.get(dropLinkNumKey);
            Integer dropLinkNum = 0;
            if (dropLinkObj != null) {
                dropLinkNum = (Integer) dropLinkObj;
            }
            if (dropLinkNum < daily_agent_drop_link_count) {
                //获取随机数  判断是否掉链接
                Random random = new Random();
                int number = random.nextInt(101);
                if (number < drop_link_rate) {
                    parentPlayer = null;
                    playerInfoData.setAgentId(brazilAgentGameDomainNameBaseMapper.queryDefaultAgentIdLong(agentInfo.getSiteId()));
                    dropLinkNum++;
                    redisUtil.set(dropLinkNumKey, dropLinkNum, (3600 * 24l));
                    //添加玩家操作日志
                    String opNotes = String.format("渠道掉链接，渠道id->%s", playerInfoData.getAgentId());
                    brazilOperatePlayerLogInfoService.createOperatePlayerLog(
                            playerInfoData.getId(),
                            "系统",
                            opNotes,
                            BaseConstants.OP_PLAYER_LOG_AUTO_DROP_LINK);
                }
            }
        }
        try {
            //设置rtp、及拉黑等级
            GameRtpBlackLevelDto dto1 = systemConfigService.queryRtpBlackLevel(playerInfoData);
            playerInfoData.setRtpLevel(dto1.getBlackLevel() == null ? 0 : dto1.getBlackLevel());
            playerInfoData.setRtp(dto1.getRtpLevel() == null ? new BigDecimal(-1) : dto1.getRtpLevel());
            //上级不为空rtp同步上级rtp
            if (parentPlayer != null && parentPlayer.getTeamRtp() != null && parentPlayer.getTeamRtp().compareTo(new BigDecimal(-1))==1) {
                playerInfoData.setTeamRtp(parentPlayer.getTeamRtp());
                playerInfoData.setRtp(parentPlayer.getTeamRtp());
            }
        } catch (Exception e) {
            log.error("查询rtp、拉黑等级失败");
        }

        brazilPlayerInfoMapper.insert(playerInfoData);


        // 生成玩家钱包数据
        BrazilPlayerWalletInfo data = new BrazilPlayerWalletInfo();
        data.setPlayerId(playerInfoData.getId());
        data.setMoney(BigDecimal.ZERO);
        data.setRewardMoney(BigDecimal.ZERO);
        brazilPlayerWalletInfoMapper.insert(data);
        // 生成转介信息
        if (parentPlayer != null) {
            try {
                //复充隐藏数据生成
                this.buildRechargeConfig(parentPlayer.getId(), playerInfoData.getId());
            } catch (Exception e) {
                log.error("复充隐藏数据生成失败");
                log.error(e.getMessage(), e);
            }
            //同步暗扣配置
            try {
                deductConfigService.addDeductConfigByRegister(parentPlayer, playerInfoData.getId());
            } catch (Exception e) {
                log.error("同步上级玩家暗扣配置失败");
                log.error(e.getMessage(), e);
            }
            //生成充值分成配置
            depositCommissionConfigService.depositCommissionConfig(parentPlayer.getId(), playerInfoData.getId());
            //判断该上级是否掉绑-最多查询3级
            Boolean isDropLinkParent = queryParentIsDropLink(parentPlayer.getId(), 3);
            //掉榜标识
            Boolean isDeduct = false;
            if (!isDropLinkParent) {
                //偷人模式配置判断--包含代理、玩家的偷人配置
                isDeduct = deductConfigService.processDeductConfigByRegister(playerInfoData.getAgentId(), playerInfoData.getWorkerId(), parentPlayer.getId());
                //插入日志
                if (isDeduct) {
                    //添加玩家操作日志
                    String opNotes = String.format("代理注册掉绑配置生效，已掉绑！");
                    brazilOperatePlayerLogInfoService.createOperatePlayerLog(
                            playerInfoData.getId(),
                            "系统",
                            opNotes,
                            BaseConstants.OP_PLAYER_LOG_AUTO_DEDUCT);
                }

            }
            //获取推介人的邀请信息
            BrazilPlayerReferralInfo parentReferralInfo = brazilPlayerReferralInfoMapper.selectOne(
                    new LambdaQueryWrapper<BrazilPlayerReferralInfo>()
                            .eq(BrazilPlayerReferralInfo::getPlayerId, parentPlayer.getId())
            );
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
            referralInfo.setDeductStatus(isDeduct);
            //判断同ip数量-如果大于系统设置数量-默认为暗扣状态
            Integer inviteSameIpLimit = agentConfig.getInteger("invite_ip_limit");
            if (!isDeduct && inviteSameIpLimit != null && inviteSameIpLimit > 0) {
                //查询同ip注册下级数量
                Integer sameIpCount = brazilPlayerInfoMapper.queryReferralPlayerRegisterSameIp(parentPlayer.getId(), ThreadLocalUserData.getUserIp());
                if (ThreadLocalUserData.getUserIp().equals(parentPlayer.getRegisterIp())) {
                    sameIpCount++;
                }
                //查询同ip登录设备数量
                Integer sameIpLoginCount = brazilPlayerInfoMapper.queryReferralPlayerLoginSameIp(parentPlayer.getId(), ThreadLocalUserData.getUserIp());
                if (sameIpCount >= inviteSameIpLimit || sameIpLoginCount >= inviteSameIpLimit) {
                    referralInfo.setDeductStatus(true);
                    //添加玩家操作日志
                    String opNotes = String.format("同注册IP、登录IP邀请下级，自动设定为掉绑状态。");
                    brazilOperatePlayerLogInfoService.createOperatePlayerLog(
                            playerInfoData.getId(),
                            "系统",
                            opNotes,
                            BaseConstants.OP_PLAYER_LOG_AUTO_DEDUCT);
                }
            }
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
        //注册奖金
        try {
            gameCarouseInfoService.registerReward(agentInfo.getSiteId(), playerInfoData.getAgentId(), data, ip);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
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
    public void setRegisIpWorkerInviteCode(String code, HttpServletRequest request) {
        if (StringUtils.isNotBlank(code)) {
            Long siteId = ThreadLocalUserData.getAgent().getSiteId();
            code = code.replace(" ", "");
            String ip = ThreadLocalUserData.getUserIp();
            redisUtil.set("FB:REGIS_WORKER:" + siteId + ":" + ip, code, 1800);
        }
    }

    @Override
    public Boolean queryParentIsDropLink(Long playerId, Integer num) {
        for (int i = 0; i < num; i++) {
            BrazilPlayerInfo playerInfo = brazilPlayerInfoMapper.selectById(playerId);
            if (playerInfo == null) {
                return false;
            }
            //查到上级不掉绑返回true
            if (playerInfo.getSublineDeductStatus()) {
                return true;
            } else {
                BrazilPlayerReferralInfo referralInfo = brazilPlayerReferralInfoMapper.getParentPlayer(playerInfo.getId());
                if (referralInfo == null) {
                    return false;
                }
                playerId = referralInfo.getParentPlayerId();
            }

        }
        return false;
    }

    @Override
    public void buildRechargeConfig(Long parentId, Long playerId) {
        BrazilPlayerAffiliateInfo parentInfo = brazilPlayerAffiliateInfoMapper.selectOne(
                new LambdaQueryWrapper<BrazilPlayerAffiliateInfo>()
                        .eq(BrazilPlayerAffiliateInfo::getPlayerId, parentId)
                        .last(" limit 1 ")
        );
        if (parentInfo == null) {
            return;
        }
        if (parentInfo.getChildDepositHidden() != null && parentInfo.getChildDepositHidden()) {
            //1为个人隐藏
            if (parentInfo.getChildDepositLevel() != null && parentInfo.getChildDepositLevel() > 1) {
                BrazilPlayerAffiliateInfo data = new BrazilPlayerAffiliateInfo();
                data.setPlayerId(playerId);
                data.setWithdrawDisabledStatus(false);
                data.setChildDepositHidden(parentInfo.getChildDepositHidden());
                data.setChildDepositHiddenForever(parentInfo.getChildDepositHiddenForever());
                data.setChildDepositLevel(parentInfo.getChildDepositLevel());
                brazilPlayerAffiliateInfoMapper.insert(data);
            }
        }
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
    private List<TakeUsdtCardDto> getTakeUsdtCardDto() {
        List<BrazilPlayerAttachVirtualInfo> brazilPlayerAttachBankInfos = brazilPlayerAttachVirtualInfoMapper.selectList(new LambdaQueryWrapper<BrazilPlayerAttachVirtualInfo>()
                .eq(BrazilPlayerAttachVirtualInfo::getPlayerId, ThreadLocalUserData.getUser().getPlayerId())
                .orderByDesc(BrazilPlayerAttachVirtualInfo::getDefaultWithdrawal));
        List<TakeUsdtCardDto> takeCardDtoList = new ArrayList<>();
        brazilPlayerAttachBankInfos.forEach(brazilPlayerAttachBankInfo -> {
            TakeUsdtCardDto takeCardDto = getTakeUsdtCard(brazilPlayerAttachBankInfo);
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
            takeCardDto.setPhone(bankInfo.getPix().substring(0, 4) + "****");
            takeCardDto.setType(bankInfo.getBankName());
            takeCardDto.setUser_id(bankInfo.getPlayerId());
            takeCardDto.setIsDefault(bankInfo.getDefaultWithdrawal());
            return takeCardDto;
        } else {
            return null;
        }
    }

    private TakeUsdtCardDto getTakeUsdtCard(BrazilPlayerAttachVirtualInfo bankInfo) {
        if (bankInfo != null) {
            TakeUsdtCardDto takeCardDto = new TakeUsdtCardDto();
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

//    public static void main(String[] args) {
//        String playerAccount="júnr";
//        // 允许 Unicode 字母、数字、下划线和连字符，长度限制 6-15
//        Pattern pattern = Pattern.compile("^[\\p{L}\\p{N}_-]{6,15}$", Pattern.UNICODE_CHARACTER_CLASS);
//
//        // 至少包含一个字母（Unicode 范围）
//        Pattern patternLetter = Pattern.compile(".*\\p{L}.*", Pattern.UNICODE_CHARACTER_CLASS);
//
//        // 是否是纯数字
//        Pattern patternNum = Pattern.compile("^\\d+$");
//
//        boolean usernameValid = pattern.matcher(playerAccount).matches();
//        boolean containsLetter = patternLetter.matcher(playerAccount).matches();
//        boolean isOnlyNumber = patternNum.matcher(playerAccount).matches();
//        // 条件：必须整体匹配 + 至少包含字母 或是纯数字
//        if (!usernameValid || (!containsLetter && !isOnlyNumber)) {
//            log.info("不匹配");
//        }
//
//        log.info("匹配");
//    }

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
