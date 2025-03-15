package com.game.business.player;

import com.YLZ.game.constants.BaseConstants;
import com.YLZ.game.constants.CacheConstant;
import com.YLZ.game.constants.WelfareConstants;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.business.carouse.GameCarouseInfoService;
import com.game.business.coinLog.dto.CoinPlayerComputeDto;
import com.game.business.coinLog.mapper.CoinLogMapper;
import com.game.business.player.dto.in.*;
import com.game.business.player.dto.out.PlayerLoginOutDto;
import com.game.business.playerVip.PlayerVipService;
import com.game.business.registration.RegistrationConfigurationService;
import com.game.business.verify.SmsVerifyService;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
import com.game.business.webConfig.WebConfigService;
import com.game.business.webConfig.dto.out.WebConfigOutDto;
import com.game.business.welfareDeliveryLogs.mapper.WelfareDeliveryLogsMapper;
import com.game.common.constant.StaticConstant;
import com.game.util.PixInfoValidUtil;
import com.game.utils.*;
import com.game.utils.login.dto.PlayerRedisEntity;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.login.dto.PlayerLoginInDto;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.system.dto.QueryPlayerPageListOutDto;
import org.jeecg.modules.system.entity.brazil.*;
import org.jeecg.modules.system.mapper.brazil.*;
import org.jeecg.modules.system.mapper.brazil.area.constants.BrazilConstants;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentVipConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Yu
 * @version 1.0
 * @since 2023-09-13 18:31
 */
@Service
public class PlayerServiceImpl implements PlayerService {
    private final static Logger log = LoggerFactory.getLogger(PlayerServiceImpl.class);
    @Resource
    private RedisUtil redisUtil;
    @Resource
    private BrazilPlayerInfoMapper brazilPlayerInfoMapper;
    @Resource
    private BrazilPlayerWalletInfoMapper brazilPlayerWalletInfoMapper;
    @Resource
    private BrazilPlayerAttachBankInfoMapper brazilPlayerAttachBankInfoMapper;
    @Resource
    private BrazilPlayerAttachVirtualInfoMapper brazilPlayerAttachVirtualInfoMapper;
    @Resource
    private BrazilPlayerReferralInfoMapper brazilPlayerReferralInfoMapper;
    @Resource
    private BrazilPlayerLoginLogInfoMapper brazilPlayerLoginLogInfoMapper;
    @Resource
    BrazilPlayerAttachBankInfoMapper playerAttachBankInfoMapper;
    @Resource
    BrazilPlayerAttachVirtualInfoMapper playerAttachVirtualInfoMapper;
    @Resource
    private BrazilPlayerWalletInfoService playerWalletInfoService;
    @Resource
    RegistrationConfigurationService registrationConfigurationService;
    @Resource
    private BrazilPlayerRegisterInfoMapper brazilPlayerRegisterInfoMapper;
    @Resource
    private PlayerVipService playerVipService;
    @Resource
    private GameCarouseInfoService gameCarouseInfoService;

    @Resource
    private WelfareDeliveryLogsMapper welfareDeliveryLogsMapper;

    @Resource
    private WebConfigService webConfigService;

    @Resource
    SmsVerifyService smsVerifyService;

    @Resource
    BrazilAgentVipConfigMapper brazilAgentVipConfigMapper;

    @Resource
    BrazilAgentNotifyInfoMapper brazilAgentNotifyInfoMapper;

    @Autowired(required = false) // 这个可以解决idea报错
    @Qualifier("restTemplate") // 表示根据名称来找bean
    private RestTemplate restTemplate;

    @Override
    public Boolean playerAccountValid(String playerAccount) {
        if (StringUtils.isEmpty(playerAccount)) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1006);
        }
        AgentInfo agent = ThreadLocalUserData.getAgent();
        playerAccount = agent.getId() + "_" + playerAccount.toLowerCase(Locale.ROOT);
        //判断用户名是否已注册
        Long count = brazilPlayerInfoMapper.selectCount(
                new LambdaQueryWrapper<BrazilPlayerInfo>()
                        .eq(BrazilPlayerInfo::getVCustId, playerAccount)
        );
        return count > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PlayerLoginOutDto registerPlayer(RegisterPlayerInDto dto, String registrationType,HttpServletRequest request) {
        log.info("register,dto {}", JSONObject.toJSONString(dto));
        if (dto.getPassword().length() < 6 || dto.getPassword().length() > 20) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1087);
        }
        if(StringUtils.isBlank(dto.getPlayerAccount())){
            if(StringUtils.isNotBlank(dto.getPhone())){
                dto.setPlayerAccount(dto.getPhone().replace("+55",""));
            }
        }
        //设置代理信息
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        //判断是否维护
        if(agentInfo.getMaintain()!=null && agentInfo.getMaintain()){
            throw new ServiceBaseException(ServiceErrorCode.ERROR1105);
        }
        //代理账号状态校验
        PlayerLoginUtils.verifyAgentStatus(agentInfo);
        dto.setAgentId(agentInfo.getId());
        //设置注册ip
        dto.setIp(ThreadLocalUserData.getUserIp());
        // 用户账号去除空格
        dto.setPlayerAccount(dto.getPlayerAccount().replaceAll(" ", ""));
        // 判断玩家账号是否重复
        checkPlayerAccount(dto.getPlayerAccount(), dto.getAgentId());
        //注册配置校验
        if (registrationType.equals("1")) {
            registrationConfigurationService.playerRegisterVaildConfig(dto);
        }
        //手机验证码校验
        if (dto.getVerificationType() == 1 && StringUtils.isNotBlank(dto.getVerifyPhoneCode()) && StringUtils.isNotBlank(dto.getPhone())) {
            if (!smsVerifyService.verifyCode(dto.getPhone(), CacheConstant.PHONE_CODE_KEY_REGISTER_CACHE, dto.getVerifyPhoneCode())) {
                //手机验证失败
                throw new ServiceBaseException(ServiceErrorCode.ERROR1007);
            }
        }
        //邮箱验证码校验
        if (dto.getVerificationType() == 2 && StringUtils.isNotBlank(dto.getEmail()) && StringUtils.isNotBlank(dto.getVerifiyMailCode())) {
            //暂不支持邮箱验证
            throw new ServiceBaseException(ServiceErrorCode.ERROR1008);
        }
        //判断上级账号是否存在
        BrazilPlayerInfo parentPlayer = null;
        //如果邀请码为空-则获取redis缓存 判断是否存在第一次进入时的邀请码
        if(dto.getReferralCode()==null){
            String ip= IpUtils.getIpAddr(request);
            String cacheKey="Register:initReferralCode:"+ip;
            Object obj=redisUtil.get(cacheKey);
            if(obj!=null){
                Long referralCode = Long.parseLong(obj.toString());
                //获取推荐人信息
                parentPlayer = brazilPlayerInfoMapper.selectOne(
                        new LambdaQueryWrapper<BrazilPlayerInfo>()
                                .eq(BrazilPlayerInfo::getId, referralCode)
                                .eq(BrazilPlayerInfo::getAgentId, agentInfo.getId())
                );
            }
        }else{
            // 判断转介账号是否是自己
            Long referralCode = dto.getReferralCode();
            //获取推荐人信息
            parentPlayer = brazilPlayerInfoMapper.selectOne(
                    new LambdaQueryWrapper<BrazilPlayerInfo>()
                            .eq(BrazilPlayerInfo::getId, referralCode)
                            .eq(BrazilPlayerInfo::getAgentId, agentInfo.getId())
            );
            if (parentPlayer == null) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1010);
            }
        }
        // 生成玩家账号
        BrazilPlayerInfo playerInfoData = new BrazilPlayerInfo();
        playerInfoData.setAccountId((agentInfo.getAreaCode() + UUID.randomUUID().toString().replaceAll("-", "")).substring(0, 10).toLowerCase(Locale.ROOT));
        String salt = StringUtils.randomGen(8);
        playerInfoData.setSalt(salt);
        String url = "password=" + dto.getPassword() + "&salt" + salt;
        playerInfoData.setPassword(MD5Util.MD5Encode(url, "utf8"));
        playerInfoData.setCurrencyId(agentInfo.getCurrency());
        playerInfoData.setCurrencyCode(agentInfo.getCurrencyCode());
        playerInfoData.setAreaId(agentInfo.getAreaId());
        playerInfoData.setAreaCode(agentInfo.getAreaCode());
        playerInfoData.setAgentId(dto.getAgentId());
        playerInfoData.setRegisterIp(dto.getIp());
        String playerAccount = dto.getPlayerAccount();
        playerInfoData.setCustId(playerAccount);
        playerInfoData.setReferralId(playerAccount);
        playerInfoData.setMailAddress(dto.getEmail());
        playerInfoData.setMobile(dto.getPhone());
        playerInfoData.setLockFlag(0);
        playerInfoData.setStatus(StaticConstant.STATUS_NORMAL);
        playerInfoData.setDelFlag(0);
        playerInfoData.setTelegram(dto.getTelegram());
        playerInfoData.setWhatsApp(dto.getWhatsapp());
        playerInfoData.setFacebook(dto.getFacebook());
        playerInfoData.setInstagram(dto.getInstagram());
        //playerInfoData.setRegisterTime(TimeUtils.dateToStr(new Date()));
        if (StringUtils.isNotBlank(dto.getRealName())) {
            playerInfoData.setRealName(dto.getRealName());
        }
        brazilPlayerInfoMapper.insert(playerInfoData);
        // 生成玩家钱包数据
        BrazilPlayerWalletInfo data = new BrazilPlayerWalletInfo();
        data.setPlayerId(playerInfoData.getId());
        data.setMoney(BigDecimal.ZERO);
        data.setRewardMoney(BigDecimal.ZERO);
        brazilPlayerWalletInfoMapper.insert(data);
        // 生成银行卡信息
        if (StringUtils.isNotBlank(dto.getBankCode())) {
            String bankCode = dto.getBankCode().replaceAll(" ", "");
            // 判重
            long bankCodeCount = brazilPlayerAttachBankInfoMapper.selectCount(
                    new LambdaQueryWrapper<BrazilPlayerAttachBankInfo>()
                            .eq(BrazilPlayerAttachBankInfo::getBankCode, bankCode)
                            .eq(BrazilPlayerAttachBankInfo::getAgentId, agentInfo.getId())
            );
            if (bankCodeCount > 0) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1009);
            }
            BrazilPlayerAttachBankInfo bankInfo = new BrazilPlayerAttachBankInfo();
            bankInfo.setPlayerId(playerInfoData.getId());
            bankInfo.setBankAddress(dto.getBankAddress());
            bankInfo.setBankCode(dto.getBankCode());
            bankInfo.setBankName(dto.getBankName());
            bankInfo.setRealName(dto.getRealName());
            bankInfo.setAgentId(agentInfo.getId());
            brazilPlayerAttachBankInfoMapper.insert(bankInfo);
        }
        // 生成转介信息
        if (parentPlayer != null) {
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
            brazilPlayerReferralInfoMapper.insert(referralInfo);
        }
        dto.getDeviceInfo().setAgentId(playerInfoData.getAgentId());
        dto.getDeviceInfo().setPlayerId(playerInfoData.getId());
        dto.getDeviceInfo().setIp(ThreadLocalUserData.getUserIp());
        dto.getDeviceInfo().setRegisterTime(LocalDateTime.now());
        dto.getDeviceInfo().setUserSystem(dto.getDeviceInfo().getSystem());
        brazilPlayerRegisterInfoMapper.insert(dto.getDeviceInfo());
        //注册奖金
/*        try {
            String ip = ThreadLocalUserData.getUserIp();
            gameCarouseInfoService.registerReward(playerInfoData.getAgentId(), data, ip);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }*/
        this.sendToNotify(agentInfo.getId(), playerInfoData.getId(),playerAccount);

        PlayerLoginInDto loginInDto=new PlayerLoginInDto();
        loginInDto.setAccount(dto.getPlayerAccount());
        loginInDto.setPassword(dto.getPassword());
        loginInDto.setIsSystemLogin(true);
        loginInDto.setDeviceInfo(dto.getLoginDeviceInfo());
        PlayerLoginOutDto outDto=this.playerLogin(loginInDto);
        return outDto;
    }

    private void sendToNotify(Long agentId,Long playerId,String playerAccount){
        try {
            BrazilAgentNotifyInfo info=brazilAgentNotifyInfoMapper.selectOne(
                    new LambdaQueryWrapper<BrazilAgentNotifyInfo>()
                            .eq(BrazilAgentNotifyInfo::getAgentId,agentId)
            );
            if(info!=null){
                String url=info.getRegisterUrl();
                if(StringUtils.isNotBlank(url)){
                    JSONObject param=new JSONObject();
                    param.put("playerId",playerId);
                    param.put("playerAccount",playerAccount);
                    ResponseEntity<JSONObject> response = restTemplate.postForEntity(url, param, JSONObject.class);
                }

            }
        }catch (Exception e){
            log.error("发送注册通知失败");
        }

    }

    @Override
    public PlayerLoginOutDto playerLogin(PlayerLoginInDto dto) {
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        if(dto.getIsSystemLogin()!=null && !dto.getIsSystemLogin()){
            if (!redisUtil.hasKey(CacheConstant.LOGIN_CODE_KEY_CACHE + dto.getCodeId())) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1011);
            }
            String code = (String) redisUtil.get(CacheConstant.LOGIN_CODE_KEY_CACHE + dto.getCodeId());
            if (!code.equals(dto.getCode())) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1012);
            }
            redisUtil.del(CacheConstant.LOGIN_CODE_KEY_CACHE + dto.getCodeId());
        }
        // 代理账号状态校验
        PlayerLoginUtils.verifyAgentStatus(agentInfo);
        //获取玩家
        String playerAccount = dto.getAccount().replaceAll(" ", "").toLowerCase(Locale.ROOT);
        BrazilPlayerInfo playerInfo = brazilPlayerInfoMapper.queryByVcustId(agentInfo.getId() + "_" + playerAccount);
        if (playerInfo == null) {
            //获取配置区号
            Map<String,WebConfigOutDto> map=webConfigService.webConfigList(agentInfo.getId());
            if(map==null||!map.containsKey("WEB_PHONE_PREFIX")){
                throw new ServiceBaseException(ServiceErrorCode.ERROR1019);
            }
            String areaCode=map.get("WEB_PHONE_PREFIX").getValue();
            //查询id或者手机号获取玩家
            playerInfo=brazilPlayerInfoMapper.queryByIdOrPhone(playerAccount,areaCode);
            if(playerInfo==null){
                throw new ServiceBaseException(ServiceErrorCode.ERROR1019);
            }

        }
        String url = "password=" + dto.getPassword() + "&salt" + playerInfo.getSalt();
        //密码校验
        String password = MD5Util.MD5Encode(url, "utf8");
        if (!password.equals(playerInfo.getPassword())) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1013);
        }
        //玩家账号状态校验
        PlayerLoginUtils.verifyPlayerStatus(playerInfo);
        //记录玩家登录信息
        BrazilPlayerLoginLogInfo loginLog = new BrazilPlayerLoginLogInfo();
        loginLog.setPlayerId(playerInfo.getId());
        loginLog.setLoginTime(LocalDateTime.now());
        loginLog.setLoginIp(ThreadLocalUserData.getUserIp());
        loginLog.setPlayerAccount(playerAccount);
        loginLog.setAgentId(playerInfo.getAgentId());
        //生成玩家token
        String token = PlayerLoginUtils.attachPlayerInfo(dto, playerInfo, redisUtil, brazilPlayerInfoMapper);
        //返回对象
        PlayerLoginOutDto outDto = new PlayerLoginOutDto(playerInfo);
        outDto.setToken(token);
        getPlayerDownloadStatus(outDto, playerInfo);
        //获取下级vip配置
        BrazilPlayerVipInfo playerVipInfo = playerVipService.queryNextLevelInfo(playerInfo);
        if (playerVipInfo != null) {
            outDto.setLevelUpGrowthValue(playerVipInfo.getLevelUpDepositAmount());
            BigDecimal playerGrowPercentage = outDto.getPlayerGrowthValue().divide(outDto.getLevelUpGrowthValue(), 4, RoundingMode.HALF_UP);
            outDto.setPlayerGrowPercentage(playerGrowPercentage);
        } else {
            outDto.setLevelUpGrowthValue(BigDecimal.ZERO);
            outDto.setPlayerGrowPercentage(new BigDecimal(100));
        }
        loginLog.setLoginDomain(ThreadLocalUserData.getUserOrigin());
        BeanUtils.copyProperties(dto.getDeviceInfo(), loginLog);
        loginLog.setUserSystem(dto.getDeviceInfo().getSystem());
        brazilPlayerLoginLogInfoMapper.insert(loginLog);
        //更新玩家最后登录信息
        brazilPlayerInfoMapper.updatePlayerLastLoginInfo(playerInfo.getId(),new Date(),ThreadLocalUserData.getUserIp(),loginLog.getDeviceId(),ThreadLocalUserData.getUserOrigin());
        return outDto;
    }

    @Override
    public PlayerLoginOutDto playerLoginByFastLogin(PlayerLoginInDto dto) {
        String loginToken=dto.getToken();
        Object object=redisUtil.get("FAST_LOGIN:TOKEN:"+loginToken);
        if(object==null){
            throw new ServiceBaseException(ServiceErrorCode.ERROR1001);
        }
        Long playerId=Long.valueOf(object.toString());

        // 代理账号状态校验
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        PlayerLoginUtils.verifyAgentStatus(agentInfo);
        //获取玩家
        BrazilPlayerInfo playerInfo = brazilPlayerInfoMapper.queryBytId(playerId);
        if (playerInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1019);
        }
        //玩家账号状态校验
        PlayerLoginUtils.verifyPlayerStatus(playerInfo);
        //记录玩家登录信息
        BrazilPlayerLoginLogInfo loginLog = new BrazilPlayerLoginLogInfo();
        loginLog.setPlayerId(playerInfo.getId());
        loginLog.setLoginTime(LocalDateTime.now());
        loginLog.setLoginIp(ThreadLocalUserData.getUserIp());
        loginLog.setPlayerAccount(playerInfo.getCustId());
        loginLog.setAgentId(playerInfo.getAgentId());
        //生成玩家token
        String token = PlayerLoginUtils.attachPlayerInfo(dto, playerInfo, redisUtil, brazilPlayerInfoMapper);
        //返回对象
        PlayerLoginOutDto outDto = new PlayerLoginOutDto(playerInfo);
        outDto.setToken(token);
        getPlayerDownloadStatus(outDto, playerInfo);
        //获取下级vip配置
        BrazilPlayerVipInfo playerVipInfo = playerVipService.queryNextLevelInfo(playerInfo);
        if (playerVipInfo != null) {
            outDto.setLevelUpGrowthValue(playerVipInfo.getLevelUpDepositAmount());
            BigDecimal playerGrowPercentage = outDto.getPlayerGrowthValue().divide(outDto.getLevelUpGrowthValue(), 4, RoundingMode.HALF_UP);
            outDto.setPlayerGrowPercentage(playerGrowPercentage);
        } else {
            outDto.setLevelUpGrowthValue(BigDecimal.ZERO);
            outDto.setPlayerGrowPercentage(new BigDecimal(100));
        }
        loginLog.setLoginDomain(ThreadLocalUserData.getUserOrigin());
        BeanUtils.copyProperties(dto.getDeviceInfo(), loginLog);
        loginLog.setUserSystem(dto.getDeviceInfo().getSystem());
        brazilPlayerLoginLogInfoMapper.insert(loginLog);
        //更新玩家最后登录信息
        brazilPlayerInfoMapper.updatePlayerLastLoginInfo(playerInfo.getId(),new Date(),ThreadLocalUserData.getUserIp(),loginLog.getDeviceId(),ThreadLocalUserData.getUserOrigin());
        return outDto;
    }

    @Override
    public void playerLoginOut() {
        BrazilPlayerInfo player = brazilPlayerInfoMapper.queryByVcustId(ThreadLocalUserData.getUser().getVCustId());
        PlayerLoginUtils.deleteUserCache(player.getVCustId(), player.getAgentId(), redisUtil);
    }

    @Override
    public PlayerLoginOutDto queryPlayerBaseInfo() {
        //获取玩家信息
        PlayerRedisEntity user = ThreadLocalUserData.getUser();
        QueryPlayerPageListOutDto player = user.getPlayerInfo();
        if (player == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1019);
        }
        //获取下级vip配置
        BrazilPlayerVipInfo playerVipInfo = playerVipService.queryNextLevelInfo(player);
        // 返回对象
        PlayerLoginOutDto outDto = new PlayerLoginOutDto(player);
        outDto.setToken(ThreadLocalUserData.getUser().getToken());
        getPlayerDownloadStatus(outDto, player);
        if (playerVipInfo != null) {
            outDto.setLevelUpGrowthValue(playerVipInfo.getLevelUpDepositAmount());
            BigDecimal playerGrowPercentage = outDto.getPlayerGrowthValue().divide(outDto.getLevelUpGrowthValue(), 4, RoundingMode.HALF_UP);
            outDto.setPlayerGrowPercentage(playerGrowPercentage);
        } else {
            outDto.setLevelUpGrowthValue(BigDecimal.ZERO);
            outDto.setPlayerGrowPercentage(new BigDecimal(100));
        }
        //测试玩家-余额不足时自动加钱
        if (player.getPlayerRole().equals(BaseConstants.PLAYER_ROLE_TEST)) {
            //获取网站配置-测试玩家额度
            Map<String, WebConfigOutDto> webConfigOutDtoMap = webConfigService.webConfigList(user.getAgentId());
            BigDecimal addAmount = new BigDecimal("10000");
            if(webConfigOutDtoMap.containsKey("TEST_PLAYER_BALANCE")){
                WebConfigOutDto dto=webConfigOutDtoMap.get("TEST_PLAYER_BALANCE");;
                addAmount=BigDecimal.valueOf(Long.parseLong(dto.getValue().toString()));
            }
            if (player.getCurrencyCode().equals("IDR")) {
                addAmount = addAmount.multiply(new BigDecimal("1000"));
            }
            if (player.getMoney().compareTo(addAmount) < 0) {
                // 设置订单id
                String txId = player.getAccountId() + "-" + UUID.randomUUID();
                // 更新钱包数据-上分 1000
                OpPlayerBalanceInDto opPlayerBalanceInDto = new OpPlayerBalanceInDto();
                opPlayerBalanceInDto.setTransactionId(txId);
                opPlayerBalanceInDto.setPlayerId(player.getId());
                opPlayerBalanceInDto.setAgentId(player.getAgentId());
                opPlayerBalanceInDto.setOpAmount(addAmount);
                opPlayerBalanceInDto.setOperateType(BaseConstants.WALLET_LOG_OPERATE_TEST_UP_1000);
                opPlayerBalanceInDto.setOperateSource("TEST player automatic up " + addAmount.toString());
                playerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
                player.setDepositNum(player.getDepositNum() + 1);
                brazilPlayerInfoMapper.updateById(player);
                outDto.setRealBalance(outDto.getRealBalance().add(opPlayerBalanceInDto.getOpAmount()));
            }
        }
        return outDto;
    }

    @Override
    public Integer sendCode(Integer type, String phone) {
        Integer num;
        if (type == 1) {//注册
            num = smsVerifyService.sendCode(phone, CacheConstant.PHONE_CODE_KEY_REGISTER_CACHE, 5);
        } else if (type == 2) {//忘记密码
            num = smsVerifyService.sendCode(phone, CacheConstant.PHONE_CODE_KEY_FORGET_PWD_CACHE, 5);
        } else {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1016);
        }
        return num;
    }

    public void checkPlayerAccount(String playerAccount, Long agentId) {
        log.info(playerAccount);
        //用户名正则表达式-大小写英文、数字、下划线且6-15位
        Pattern pattern = Pattern.compile("\\w{6,15}");

        Pattern patternTo = Pattern.compile(".*[a-zA-Z].*");

        //纯数字
        Pattern patternNum = Pattern.compile("[0-9]+");

        Matcher matcher = pattern.matcher(playerAccount);

        Matcher matcherTo = patternTo.matcher(playerAccount);

        Matcher matcherNum = patternNum.matcher(playerAccount);

        boolean usernameValid = matcher.matches();

        boolean usernameValidTo = matcherTo.matches();

        boolean usernameValidNum = matcherNum.matches();

        if (!usernameValid || (!usernameValidTo&&!usernameValidNum)) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1015);
        }
        String vcustId = agentId + "_" + playerAccount.toLowerCase(Locale.ROOT);
        //判断用户名是否已注册
        Long count = brazilPlayerInfoMapper.selectCount(
                new LambdaQueryWrapper<BrazilPlayerInfo>()
                        .eq(BrazilPlayerInfo::getVCustId, vcustId)
        );
        if (count > 0) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1014);
        }
    }


    @Override
    public void getLoginVerificationCode(String id, HttpServletResponse response) throws IOException {
        BufferedImage image = new BufferedImage(80, 32, BufferedImage.TYPE_3BYTE_BGR);
        //编辑图像
        //获取绘图对象
        Graphics g = image.getGraphics();
        g.setColor(new Color(239, 239, 239));
        g.fillRect(0, 0, 80, 32);
        //设置字体颜色
        g.setColor(new Color(49, 49, 49));
        //设置字体
        g.setFont(new Font("SimSong", Font.ITALIC, 20));
        //绘制字符串；
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            text.append((int) (Math.random() * 10));
        }
        //字符串输出内容，水平起始坐标，垂直起始坐标。
        g.drawString(text.toString(), 17, 24);
        //画线条
        for (int i = 0; i < 10; i++) {
            g.setColor(new Color((int) (Math.random() * 255), (int) (Math.random() * 255), (int) (Math.random() * 255)));
            g.drawLine((int) (Math.random() * 50), (int) (Math.random() * 30), (int) (Math.random() * 80), (int) (Math.random() * 80));
        }
        //输出图像
        ImageIO.write(image, "png", response.getOutputStream());
        g.dispose();
        redisUtil.set(CacheConstant.LOGIN_CODE_KEY_CACHE + id, text, 5 * 30);
    }

    @Override
    public List<BrazilPlayerAttachBankInfo> getPlayerBankInfoList(String channelType) {
        AgentInfo agent = ThreadLocalUserData.getAgent();
        PlayerRedisEntity user = ThreadLocalUserData.getUser();
        BrazilPlayerInfo playerInfo = user.getPlayerInfo();
        if (playerInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1019);
        }
        return playerAttachBankInfoMapper.selectList(new LambdaQueryWrapper<BrazilPlayerAttachBankInfo>()
                .eq(BrazilPlayerAttachBankInfo::getAgentId, agent.getId())
                .eq(BrazilPlayerAttachBankInfo::getPlayerId, playerInfo.getId())
                .eq(BrazilPlayerAttachBankInfo::getChannelType, channelType.toUpperCase(Locale.ROOT).replaceAll(" ", ""))
        );
    }

    @Override
    public List<BrazilPlayerAttachVirtualInfo> getPlayerVirtualInfoList() {
        AgentInfo agent = ThreadLocalUserData.getAgent();
        PlayerRedisEntity user = ThreadLocalUserData.getUser();
        BrazilPlayerInfo playerInfo = user.getPlayerInfo();
        if (playerInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1019);
        }
        return playerAttachVirtualInfoMapper.selectList(new LambdaQueryWrapper<BrazilPlayerAttachVirtualInfo>()
                .eq(BrazilPlayerAttachVirtualInfo::getAgentId, agent.getId())
                .eq(BrazilPlayerAttachVirtualInfo::getPlayerId, playerInfo.getId()));
    }

    @Override
    public void addPlayerBankInfo(PlayerAddBankAttachInDto data) {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        BrazilPlayerAttachBankInfo bankInfo = brazilPlayerAttachBankInfoMapper.selectOne(
                new LambdaQueryWrapper<BrazilPlayerAttachBankInfo>()
                        .eq(BrazilPlayerAttachBankInfo::getPlayerId,player.getPlayerId())
                        .last(" limit 1 ")
        );
        BrazilPlayerInfo playerInfo = player.getPlayerInfo();
        if (playerInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1019);
        }
        if(bankInfo!=null){
            bankInfo.setBankCode(bankInfo.getBankCode().replaceAll(" ", ""));
            bankInfo.setRealName(StringUtils.isNotBlank(playerInfo.getRealName()) ? playerInfo.getRealName() : data.getRealName());
            bankInfo.setPix(data.getPix());
            bankInfo.setBankName(data.getBankName());
            if (data.getChannelType().equals("PIX")) {
                //格式校验
                PixInfoValidUtil.pixValid(data);
                // 判断PIX唯一性
                if (brazilPlayerAttachBankInfoMapper.selectCount(
                        new LambdaQueryWrapper<BrazilPlayerAttachBankInfo>()
                                .eq(BrazilPlayerAttachBankInfo::getAgentId, bankInfo.getAgentId())
                                .eq(BrazilPlayerAttachBankInfo::getPix, bankInfo.getPix())
                                .ne(BrazilPlayerAttachBankInfo::getPlayerId, player.getPlayerId())
                ) > 0) {
                    throw new ServiceBaseException(ServiceErrorCode.ERROR1079);
                }
                // 判断PIX是否存在
                BrazilPlayerAttachBankInfo brazilPlayerAttachBankInfo = brazilPlayerAttachBankInfoMapper.selectOne(
                        new LambdaQueryWrapper<BrazilPlayerAttachBankInfo>()
                                .eq(BrazilPlayerAttachBankInfo::getAgentId, bankInfo.getAgentId())
                                .eq(BrazilPlayerAttachBankInfo::getPix, bankInfo.getPix())
                );
                if (brazilPlayerAttachBankInfo != null && (!brazilPlayerAttachBankInfo.getPix().equals(bankInfo.getPix()) || !brazilPlayerAttachBankInfo.getRealName().equals(bankInfo.getRealName()))) {
                    throw new ServiceBaseException(ServiceErrorCode.ERROR1080);
                }
            }
            brazilPlayerAttachBankInfoMapper.updateById(bankInfo);
        }else{
            bankInfo=new BrazilPlayerAttachBankInfo();
            BeanUtils.copyProperties(data, bankInfo);
            bankInfo.setBankCode(bankInfo.getBankCode().replaceAll(" ", ""));
            bankInfo.setAgentId(playerInfo.getAgentId());
            bankInfo.setPlayerId(playerInfo.getId());
            bankInfo.setRealName(StringUtils.isNotBlank(playerInfo.getRealName()) ? playerInfo.getRealName() : data.getRealName());
            if (data.getChannelType().equals("PIX")) {
                //格式校验
                PixInfoValidUtil.pixValid(data);
                // 判断PIX唯一性
                if (brazilPlayerAttachBankInfoMapper.selectCount(
                        new LambdaQueryWrapper<BrazilPlayerAttachBankInfo>()
                                .eq(BrazilPlayerAttachBankInfo::getAgentId, bankInfo.getAgentId())
                                .eq(BrazilPlayerAttachBankInfo::getPix, bankInfo.getPix())
                                .ne(BrazilPlayerAttachBankInfo::getPlayerId, player.getPlayerId())
                ) > 0) {
                    throw new ServiceBaseException(ServiceErrorCode.ERROR1079);
                }
                // 判断PIX是否存在
                BrazilPlayerAttachBankInfo brazilPlayerAttachBankInfo = brazilPlayerAttachBankInfoMapper.selectOne(
                        new LambdaQueryWrapper<BrazilPlayerAttachBankInfo>()
                                .eq(BrazilPlayerAttachBankInfo::getAgentId, bankInfo.getAgentId())
                                .eq(BrazilPlayerAttachBankInfo::getPix, bankInfo.getPix())
                );
                if (brazilPlayerAttachBankInfo != null && (!brazilPlayerAttachBankInfo.getPix().equals(bankInfo.getPix()) || !brazilPlayerAttachBankInfo.getRealName().equals(bankInfo.getRealName()))) {
                    throw new ServiceBaseException(ServiceErrorCode.ERROR1080);
                }
            }
            //根据代理查询是否存在相同卡号
            if (brazilPlayerAttachBankInfoMapper.selectCount(
                    new LambdaQueryWrapper<BrazilPlayerAttachBankInfo>()
                            .eq(BrazilPlayerAttachBankInfo::getAgentId, bankInfo.getAgentId())
                            .eq(BrazilPlayerAttachBankInfo::getBankCode, bankInfo.getBankCode())
            ) > 0) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1017);
            }
            brazilPlayerAttachBankInfoMapper.insert(bankInfo);
        }

    }

    @Override
    public Boolean checkCpfInfo(String cpf) {
        cpf=cpf.replaceAll(" ","");
        // 判断PIX是否存在
        BrazilPlayerAttachBankInfo brazilPlayerAttachBankInfo = brazilPlayerAttachBankInfoMapper.selectOne(
                new LambdaQueryWrapper<BrazilPlayerAttachBankInfo>()
                        .eq(BrazilPlayerAttachBankInfo::getAgentId, ThreadLocalUserData.getAgent().getId())
                        .eq(BrazilPlayerAttachBankInfo::getBankCode, cpf)
        );
        return brazilPlayerAttachBankInfo!=null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void revisePlayerBankInfo(PlayerReviseBankAttachInDto data) {
        if (data.getChannelType().equals("PIX")) {
            PlayerRedisEntity player = ThreadLocalUserData.getUser();
            BrazilPlayerInfo playerInfo = player.getPlayerInfo();
            if (playerInfo == null) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1019);
            }
            BrazilPlayerAttachBankInfo bankInfo = brazilPlayerAttachBankInfoMapper.selectById(data.getId());
            if (bankInfo == null) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1041);
            }
            //判断修改银行卡是否属于当前玩家
            if (!playerInfo.getId().equals(bankInfo.getPlayerId())) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1080);
            }
            //判断原渠道是否等于要修改的银行卡渠道
            if (!data.getChannelType().equals(bankInfo.getChannelType())) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1080);
            }
            //格式校验
            PixInfoValidUtil.pixValid(data);

            bankInfo.setBankCode(data.getBankCode().replaceAll(" ", ""));
            bankInfo.setBankName(data.getBankName().replaceAll(" ", ""));
            bankInfo.setPix(data.getPix().replaceAll(" ", ""));
            bankInfo.setBankAddress(data.getBankAddress());
            bankInfo.setRealName(data.getRealName());

            // 根据代理判断PIX唯一性
            if (brazilPlayerAttachBankInfoMapper.selectCount(
                    new LambdaQueryWrapper<BrazilPlayerAttachBankInfo>()
                            .eq(BrazilPlayerAttachBankInfo::getPix, bankInfo.getPix())
                            .eq(BrazilPlayerAttachBankInfo::getAgentId, bankInfo.getAgentId())
                            .ne(BrazilPlayerAttachBankInfo::getId, bankInfo.getId())
            ) > 0) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1079);
            }

            //根据代理查询是否存在相同卡号
            if (brazilPlayerAttachBankInfoMapper.selectCount(
                    new LambdaQueryWrapper<BrazilPlayerAttachBankInfo>()
                            .eq(BrazilPlayerAttachBankInfo::getBankCode, bankInfo.getBankCode())
                            .eq(BrazilPlayerAttachBankInfo::getAgentId, bankInfo.getAgentId())
                            .ne(BrazilPlayerAttachBankInfo::getId, bankInfo.getId())
            ) > 0) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1017);
            }
            brazilPlayerAttachBankInfoMapper.updateById(bankInfo);
        }else{
            throw new ServiceBaseException(ServiceErrorCode.ERROR1104);
        }
    }

    @Override
    public void setRegisterPlayerInitReferralCode(String code, HttpServletRequest request) {
        if(StringUtils.isBlank(code)){
            return;
        }
        String ip= IpUtils.getIpAddr(request);
        String cacheKey="Register:initReferralCode:"+ip;
        redisUtil.set(cacheKey,code,1800);

    }

    @Override
    public Integer getVipUpgrade() {
        AgentVipConfig vipConfig=brazilAgentVipConfigMapper.selectOne(
                new LambdaQueryWrapper<AgentVipConfig>()
                        .eq(AgentVipConfig::getAgentId,ThreadLocalUserData.getAgent().getId())
        );
        Integer type=2;
        if(vipConfig!=null&&vipConfig.getUpgrade()!=null){
            type=vipConfig.getUpgrade();
        }
        return type;
    }

    @Override
    public void addPlayerVirtualInfo(PlayerAddVirtualAttachInDto data) {
        BrazilPlayerAttachVirtualInfo virtualInfo = new BrazilPlayerAttachVirtualInfo();
        BeanUtils.copyProperties(data, virtualInfo);
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        BrazilPlayerInfo playerInfo = player.getPlayerInfo();
        if (playerInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1019);
        }

        virtualInfo.setAddress(virtualInfo.getAddress().replaceAll(" ", ""));
        virtualInfo.setAgentId(playerInfo.getAgentId());
        virtualInfo.setPlayerId(playerInfo.getId());
        //根据代理查询是否存在相同地址
        if (brazilPlayerAttachVirtualInfoMapper.selectCount(new LambdaQueryWrapper<BrazilPlayerAttachVirtualInfo>()
                .eq(BrazilPlayerAttachVirtualInfo::getAgentId, virtualInfo.getAgentId())
                .eq(BrazilPlayerAttachVirtualInfo::getAddress, virtualInfo.getAddress())) > 0) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1018);
        }
        brazilPlayerAttachVirtualInfoMapper.insert(virtualInfo);
    }

    @Override
    public void forgetPwdSendVerifyCode(ForgetPasswordSendVerifyCodeInDto dto) {
        //设置代理信息
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        //找玩家
        String vcustId = agentInfo.getId() + "_" + dto.getPlayerAccount().replaceAll(" ", "").toLowerCase(Locale.ROOT);
        BrazilPlayerInfo playerInfo = brazilPlayerInfoMapper.queryByVcustId(vcustId);
        if (playerInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1019);
        }
        //玩家账号状态校验
        PlayerLoginUtils.verifyPlayerStatus(playerInfo);

        if (dto.getSendType() == 1) {//手机号验证
            if (StringUtils.isBlank(playerInfo.getMobile()) || !dto.getSendAddress().equals(playerInfo.getMobile())) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1020);
            }
            this.sendCode(2, dto.getSendAddress());
        } else if (dto.getSendType() == 2) {//邮箱验证
            if (StringUtils.isBlank(playerInfo.getMailAddress()) || !dto.getSendAddress().equals(playerInfo.getMobile())) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1021);
            }
            //todo 邮箱验证码暂未对接
        } else {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1016);
        }
    }


    @Override
    public void forgetPwdChangePwd(ForgetPasswordInDto dto) {
        //设置代理信息
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        //找玩家
        String vcustId = agentInfo.getId() + "_" + dto.getPlayerAccount().replaceAll(" ", "").toLowerCase(Locale.ROOT);
        BrazilPlayerInfo playerInfo = brazilPlayerInfoMapper.queryByVcustId(vcustId);
        if (playerInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1019);
        }
        //玩家账号状态校验
        PlayerLoginUtils.verifyPlayerStatus(playerInfo);
        if (dto.getSendType() == 1) {//手机号验证
            Boolean verify = smsVerifyService.verifyCode(dto.getSendAddress(), CacheConstant.PHONE_CODE_KEY_FORGET_PWD_CACHE, dto.getVerifyCode());
            if (!verify) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1022);
            }
        } else if (dto.getSendType() == 2) {//邮箱验证
            //todo 邮箱验证码暂未对接
        } else {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1016);
        }
        //修改密码
        String url = "password=" + dto.getPassword() + "&salt" + playerInfo.getSalt();
        playerInfo.setPassword(MD5Util.MD5Encode(url, "utf8"));
        brazilPlayerInfoMapper.updateById(playerInfo);
    }

    @Override
    public void changePwd(ChangePwdInDto dto) {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        BrazilPlayerInfo playerInfo = player.getPlayerInfo();
        if (playerInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1019);
        }
        //判断旧密码是否正确
        String oldUrl = "password=" + dto.getOldPassword() + "&salt" + playerInfo.getSalt();
        String oldPwd = (MD5Util.MD5Encode(oldUrl, "utf8"));
        if (!oldPwd.equals(playerInfo.getPassword())) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1033);
        }
        String url = "password=" + dto.getNewPassword() + "&salt" + playerInfo.getSalt();
        playerInfo.setPassword(MD5Util.MD5Encode(url, "utf8"));
        brazilPlayerInfoMapper.updateById(playerInfo);
    }

    @Override
    public void bindSecurityPwd(String password) {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        BrazilPlayerInfo playerInfo = player.getPlayerInfo();
        if (playerInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1019);
        }
        if (org.apache.commons.lang3.StringUtils.isNotBlank(playerInfo.getSecurityPassword())) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1034);
        }
        String url = "account=" + playerInfo.getAccountId() + "&password=" + password + "&salt" + playerInfo.getSalt();
        playerInfo.setSecurityPassword(MD5Util.MD5Encode(url, "utf8"));
        brazilPlayerInfoMapper.updateById(playerInfo);
    }

/*    public static void main(String[] args) {
        String accountId="br8bdd7248";
        String password="123456";
        String salt="KF4QdqIf";
        String url = "account=" + accountId + "&password=" + password + "&salt" + salt;
        String paypwd=MD5Util.MD5Encode(url, "utf8");
        String pwdurl = "password=" +password + "&salt" + salt;
        String login=MD5Util.MD5Encode(pwdurl, "utf8");
        log.info("支付密码："+paypwd);
        log.info("登录密码："+login);
    }*/

    @Override
    public void changeSecurityPwd(ChangePwdInDto dto) {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        BrazilPlayerInfo playerInfo = player.getPlayerInfo();
        if (playerInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1019);
        }
        //判断旧密码是否正确
        String oldUrl = "account=" + playerInfo.getAccountId() + "&password=" + dto.getOldPassword() + "&salt" + playerInfo.getSalt();
        String oldPwd = (MD5Util.MD5Encode(oldUrl, "utf8"));
        if (!oldPwd.equals(playerInfo.getSecurityPassword())) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1033);
        }
        String url = "account=" + playerInfo.getAccountId() + "&password=" + dto.getNewPassword() + "&salt" + playerInfo.getSalt();
        playerInfo.setSecurityPassword(MD5Util.MD5Encode(url, "utf8"));
        brazilPlayerInfoMapper.updateById(playerInfo);
    }

    @Resource
    CoinLogMapper coinLogMapper;

    @Override
    public CoinPlayerComputeDto getPlayerValidBetDataToDay() {
        return coinLogMapper.getPlayerValidCountSum(ThreadLocalUserData.getUser().getPlayerId(), LocalDate.now());
    }

    @Override
    public void bindingPlayerInfo(PlayerBindInDto playerBindInDto) {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        BrazilPlayerInfo playerInfo = player.getPlayerInfo();
        if (StringUtils.isNotBlank(playerBindInDto.getMobile())) {
            playerInfo.setMobile(playerBindInDto.getMobile());
        }
        if (StringUtils.isNotBlank(playerBindInDto.getEmail())) {
            playerInfo.setMailAddress(playerBindInDto.getEmail());
        }
        if (StringUtils.isNotBlank(playerBindInDto.getTelegram())) {
            playerInfo.setTelegram(playerBindInDto.getTelegram());
        }
        if (StringUtils.isNotBlank(playerBindInDto.getFacebook())) {
            playerInfo.setFacebook(playerBindInDto.getFacebook());
        }
        if (StringUtils.isNotBlank(playerBindInDto.getWhatsApp())) {
            playerInfo.setWhatsApp(playerBindInDto.getWhatsApp());
        }
        if (StringUtils.isNotBlank(playerBindInDto.getInstagram())) {
            playerInfo.setInstagram(playerBindInDto.getInstagram());
        }
        if (StringUtils.isNotBlank(playerBindInDto.getPortraitIndex())) {
            playerInfo.setPortraitIndex(playerBindInDto.getPortraitIndex());
        }
        brazilPlayerInfoMapper.updateById(playerInfo);
    }

    /**
     * 查询APP下载领取状态
     *
     * @param outDto     玩家信息实体类
     * @param playerInfo 玩家信息
     */
    private void getPlayerDownloadStatus(PlayerLoginOutDto outDto, BrazilPlayerInfo playerInfo) {
        //判断同IP是否已经领取
        Long ipCount = welfareDeliveryLogsMapper.selectCount(new LambdaQueryWrapper<BrazilWelfareDeliveryLogsEntity>()
                .eq(BrazilWelfareDeliveryLogsEntity::getRewardLevel, BrazilConstants.BIND_REWARDS_TYPE_BANK_DOWNLOAD)
                .eq(BrazilWelfareDeliveryLogsEntity::getClickIp, ThreadLocalUserData.getUserIp())
                .eq(BrazilWelfareDeliveryLogsEntity::getAgentId, playerInfo.getAgentId())
                .eq(BrazilWelfareDeliveryLogsEntity::getWelfareType, WelfareConstants.WELFARE_TYPE_CHECK_IN_BINDING)
                .eq(BrazilWelfareDeliveryLogsEntity::getStatus, BrazilConstants.ES_CLAIM_STATUS_IS));
        if (ipCount > 0) {
            outDto.setDownloadStatus(true);
        } else {
            //判断是否已经领取
            ipCount = welfareDeliveryLogsMapper.selectCount(new LambdaQueryWrapper<BrazilWelfareDeliveryLogsEntity>()
                    .eq(BrazilWelfareDeliveryLogsEntity::getRewardLevel, BrazilConstants.BIND_REWARDS_TYPE_BANK_DOWNLOAD)
                    .eq(BrazilWelfareDeliveryLogsEntity::getPlayerId, playerInfo.getId())
                    .eq(BrazilWelfareDeliveryLogsEntity::getAgentId, playerInfo.getAgentId())
                    .eq(BrazilWelfareDeliveryLogsEntity::getWelfareType, WelfareConstants.WELFARE_TYPE_CHECK_IN_BINDING)
                    .eq(BrazilWelfareDeliveryLogsEntity::getStatus, BrazilConstants.ES_CLAIM_STATUS_IS));
            if (ipCount > 0) {
                outDto.setDownloadStatus(true);
            }
        }
    }

}
