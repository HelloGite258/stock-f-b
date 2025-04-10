package com.game.brazil.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.game.brazil.user.dto.*;
import com.game.brazil.user.mapper.UserLeverMapper;
import com.game.business.webConfig.WebConfigService;
import com.game.business.webConfig.dto.out.WebConfigOutDto;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.*;
import com.game.utils.login.dto.PlayerRedisEntity;
import org.jeecg.modules.system.entity.brazil.*;
import org.jeecg.modules.system.mapper.brazil.*;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;

/**
 * @author 13676
 * @date 2025/4/6
 */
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
    private UserLeverMapper userLeverMapper;

    @Resource
    private BrazilPlayerAttachBankInfoMapper brazilPlayerAttachBankInfoMapper;


    @Override
    public UserInfo getGameUser() {
        PlayerRedisEntity redisEntity = ThreadLocalUserData.getUser();
        BrazilPlayerInfo playerInfo = redisEntity.getPlayerInfo();
        UserInfo userInfo = new UserInfo();
        userInfo.setAgent_id(redisEntity.getAgentId());
        userInfo.setId(redisEntity.getPlayerId());
        userInfo.setUser_name(redisEntity.getCustId());
        userInfo.setNow_game(playerInfo.getGrowthValue());
        userInfo.setMoney(playerInfo.getMoney());
        userInfo.setPoints(0);
        userInfo.setVip_lever(playerInfo.getStatus());
        userInfo.setTake_password(StringUtils.isNotBlank(playerInfo.getSecurityPassword()) ? 1 : 0);
        return userInfo;
    }

    @Override
    public UserLoginOutDto login(UserLoginDto dto) {
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        // 代理账号状态校验
        UserLoginUtils.verifyAgentStatus(agentInfo);
        //获取玩家
        String playerAccount = dto.getUser_name().replaceAll(" ", "").toLowerCase(Locale.ROOT);
        BrazilPlayerInfo playerInfo = brazilPlayerInfoMapper.queryByVcustId(agentInfo.getId() + "_" + playerAccount);
        if (playerInfo == null) {
            //获取配置区号
            Map<String, WebConfigOutDto> map = webConfigService.webConfigList(agentInfo.getId());
            if (map == null || !map.containsKey("WEB_PHONE_PREFIX")) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1019);
            }
            String areaCode = map.get("WEB_PHONE_PREFIX").getValue();
            //查询id或者手机号获取玩家
            playerInfo = brazilPlayerInfoMapper.queryByIdOrPhone(playerAccount, areaCode);
            if (playerInfo == null) {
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
        UserLoginUtils.verifyPlayerStatus(playerInfo);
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
    public String pointsLuck() {
        throw new ServiceBaseException(ServiceErrorCode.ERROR1030);
    }


    @Override
    public UserLeverVipDto getLever(Long userId) {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        List<UserInfoDto> userInfoDtoList = userLeverMapper.getLever(player.getPlayerId());
        UserLeverVipDto userLeverVipDto = new UserLeverVipDto();
        userLeverVipDto.setHistory(userInfoDtoList);
        userInfoDtoList.forEach(info -> {
            if (info.getMoney() != null) {
                userLeverVipDto.setTotal(userLeverVipDto.getTotal().add(info.getMoney()));
            }
        });
        return userLeverVipDto;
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
            return getTakeCardDtos();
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
        BrazilPlayerAttachBankInfo bankInfo = new BrazilPlayerAttachBankInfo();
        bankInfo.setAgentId(ThreadLocalUserData.getUser().getAgentId());
        bankInfo.setPlayerId(ThreadLocalUserData.getUser().getPlayerId());
        bankInfo.setBankName(takeCardAddInDto.getType());
        bankInfo.setBankCode(takeCardAddInDto.getCard());
        bankInfo.setPix(takeCardAddInDto.getPhone());
        bankInfo.setEmail(takeCardAddInDto.getEmail());
        bankInfo.setRealName(takeCardAddInDto.getName());
        brazilPlayerAttachBankInfoMapper.insert(bankInfo);
    }

    @Override
    public List<TakeCardDto> deleteTakeCard(Long id) {
        brazilPlayerAttachBankInfoMapper.update(null, new LambdaUpdateWrapper<BrazilPlayerAttachBankInfo>().eq(BrazilPlayerAttachBankInfo::getId, id)
                .eq(BrazilPlayerAttachBankInfo::getPlayerId, ThreadLocalUserData.getUser().getPlayerId())
                .set(BrazilPlayerAttachBankInfo::getDefaultWithdrawal, true));

        brazilPlayerAttachBankInfoMapper.update(null, new LambdaUpdateWrapper<BrazilPlayerAttachBankInfo>().ne(BrazilPlayerAttachBankInfo::getId, id)
                .eq(BrazilPlayerAttachBankInfo::getPlayerId, ThreadLocalUserData.getUser().getPlayerId())
                .set(BrazilPlayerAttachBankInfo::getDefaultWithdrawal, false));
        return getTakeCardDtos();
    }

    @Override
    public UserPersonOutDto getUserPersonData() {
        BrazilPlayerInfo brazilPlayerInfo = ThreadLocalUserData.getUser().getPlayerInfo();
        return new UserPersonOutDto().setUser_id(brazilPlayerInfo.getId())
                .setFb(brazilPlayerInfo.getFacebook())
                .setTe(brazilPlayerInfo.getTelegram())
                .setEmail(brazilPlayerInfo.getEmail())
                .setWs(brazilPlayerInfo.getWhatsApp());
    }

    @Override
    public void getUserPersonData(UserPersonInDto userPersonInDto) {
        brazilPlayerInfoMapper.update(null, new LambdaUpdateWrapper<BrazilPlayerInfo>()
                .eq(BrazilPlayerInfo::getId, ThreadLocalUserData.getUser().getPlayerId())
                .set(BrazilPlayerInfo::getEmail, userPersonInDto.getEmail()));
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

    @NotNull
    private List<TakeCardDto> getTakeCardDtos() {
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

    private TakeCardDto getTakeCard(BrazilPlayerAttachBankInfo bankInfo) {
        if (bankInfo != null) {
            TakeCardDto takeCardDto = new TakeCardDto();
            takeCardDto.setId(bankInfo.getId());
            takeCardDto.setName(bankInfo.getRealName());
            takeCardDto.setCard(bankInfo.getBankCode());
            takeCardDto.setEmail(bankInfo.getEmail());
            takeCardDto.setPhone(bankInfo.getPix());
            takeCardDto.setType(bankInfo.getBankName());
            takeCardDto.setUser_id(bankInfo.getPlayerId());
            return takeCardDto;
        } else {
            return null;
        }
    }

}
