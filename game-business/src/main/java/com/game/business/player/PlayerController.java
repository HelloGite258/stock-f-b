//package com.game.business.player;
//
//import com.game.business.coinLog.dto.CoinPlayerComputeDto;
//import com.game.business.player.dto.in.*;
//import com.game.business.player.dto.out.PlayerLoginOutDto;
//import com.game.common.annotation.token.PassToken;
//import com.game.utils.formatting.ProResult;
//import com.game.utils.login.dto.PlayerLoginInDto;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import io.swagger.annotations.ApiParam;
//import org.jeecg.modules.system.entity.brazil.BrazilPlayerAttachBankInfo;
//import org.jeecg.modules.system.entity.brazil.BrazilPlayerAttachVirtualInfo;
//import org.springframework.validation.annotation.Validated;
//import org.springframework.web.bind.annotation.*;
//
//import javax.annotation.Resource;
//import javax.servlet.http.HttpServletRequest;
//import javax.servlet.http.HttpServletResponse;
//import java.io.IOException;
//import java.util.List;
//
//@RestController
//@RequestMapping("player")
//@Api(tags = "玩家相关功能")
//public class PlayerController {
//    @Resource
//    PlayerService playerService;
//
//    @PassToken
//    @GetMapping("validAccount")
//    @ApiOperation(value = "注册时校验玩家账号是否重复", notes = "注册时校验玩家账号是否重复")
//    public ProResult<Boolean> playerAccountVaild(String playerAccount) {
//        return ProResult.success(playerService.playerAccountValid(playerAccount));
//    }
//
//    @PassToken
//    @GetMapping("sendSmsCode")
//    @ApiOperation(value = "发送手机短信验证码", notes = "发送手机短信验证码")
//    public ProResult<Integer> sendCode(@ApiParam("sendType") @RequestParam Integer type,
//                                       @ApiParam("phone") @RequestParam String phone) {
//        return ProResult.success(playerService.sendCode(type, phone));
//    }
//
//
//    @PassToken
//    @GetMapping("getLoginVerificationCode/{id}")
//    @ApiOperation(value = "获取登录验证码", notes = "获取登录验证码")
//    public ProResult<?> getLoginVerificationCode(@PathVariable("id") String id, HttpServletResponse response) throws IOException {
//        playerService.getLoginVerificationCode(id, response);
//        return ProResult.success();
//    }
//
//    @PassToken
//    @PostMapping("register")
//    @ApiOperation(value = "玩家注册", notes = "玩家注册")
//    public ProResult<?> register(@RequestBody @Validated RegisterPlayerInDto dto,HttpServletRequest request) {
//        return ProResult.success(playerService.registerPlayer(dto,"1",request));
//    }
//
//    @PassToken
//    @PostMapping("login")
//    @ApiOperation(value = "玩家登录", notes = "玩家登录")
//    public ProResult<PlayerLoginOutDto> login(@RequestBody PlayerLoginInDto dto) {
//        return ProResult.success(playerService.playerLogin(dto));
//    }
//
//    @PassToken
//    @PostMapping("fastlogin")
//    @ApiOperation(value = "玩家快捷登录", notes = "玩家快捷登录")
//    public ProResult<PlayerLoginOutDto> fastlogin(@RequestBody PlayerLoginInDto dto) {
//        return ProResult.success(playerService.playerLoginByFastLogin(dto));
//    }
//
//    @GetMapping("loginOut")
//    @ApiOperation(value = "退出登录", notes = "退出登录")
//    public ProResult<?> loginOut() {
//        playerService.playerLoginOut();
//        return ProResult.success();
//    }
//
//    @GetMapping("getPlayerInfo")
//    @ApiOperation(value = "获取玩家信息", notes = "获取玩家信息")
//    public ProResult<PlayerLoginOutDto> getPlayerInfo() {
//        return ProResult.success(playerService.queryPlayerBaseInfo());
//    }
//
//    @PostMapping("getPlayerInfoBinding")
//    @ApiOperation(value = "玩家个人信息绑定", notes = "玩家个人信息绑定")
//    public ProResult<?> bindingPlayerInfo(@RequestBody PlayerBindInDto playerBindInDto) {
//        playerService.bindingPlayerInfo(playerBindInDto);
//        return ProResult.success();
//    }
//
//    @GetMapping("getPlayerValidBetDataToDay")
//    @ApiOperation(value = "获取玩家当天有效投注信息", notes = "获取玩家当天有效投注信息")
//    public ProResult<CoinPlayerComputeDto> getPlayerValidBetDataToDay() {
//        return ProResult.success(playerService.getPlayerValidBetDataToDay());
//    }
//
//    @GetMapping("getPlayerBankInfoList")
//    @ApiOperation(value = "获取玩家银行账户信息", notes = "获取玩家银行账户信息")
//    public ProResult<List<BrazilPlayerAttachBankInfo>> getPlayerBankInfoList(String channelType) {
//        return ProResult.success(playerService.getPlayerBankInfoList(channelType));
//    }
//
//    @GetMapping("getPlayerVirtualInfoList")
//    @ApiOperation(value = "获取玩家虚拟账户信息", notes = "获取玩家虚拟账户信息")
//    public ProResult<List<BrazilPlayerAttachVirtualInfo>> getPlayerVirtualInfoList() {
//        return ProResult.success(playerService.getPlayerVirtualInfoList());
//    }
//
//
//    @PostMapping("addPlayerBankInfo")
//    @ApiOperation(value = "添加银行卡", notes = "添加银行卡")
//    public ProResult<?> addPlayerBankInfo(@RequestBody @Validated PlayerAddBankAttachInDto data) {
//        playerService.addPlayerBankInfo(data);
//        return ProResult.success();
//    }
//
//    @PostMapping("revisePlayerBankInfo")
//    @ApiOperation(value = "修改银行卡", notes = "修改银行卡")
//    public ProResult<?> revisePlayerBankInfo(@RequestBody @Validated PlayerReviseBankAttachInDto data) {
//        playerService.revisePlayerBankInfo(data);
//        return ProResult.success();
//    }
//
//    @PostMapping("addPlayerVirtualInfo")
//    @ApiOperation(value = "添加虚拟钱包地址", notes = "添加虚拟钱包地址")
//    public ProResult<?> addPlayerVirtualInfo(@RequestBody @Validated PlayerAddVirtualAttachInDto data) {
//        playerService.addPlayerVirtualInfo(data);
//        return ProResult.success();
//    }
//
//    @PostMapping("forgetPwdSendVerifyCode")
//    @ApiOperation(value = "忘记密码-发送验证码", notes = "忘记密码-发送验证码")
//    public ProResult<?> forgetPwdSendVerifyCode(@RequestBody @Validated ForgetPasswordSendVerifyCodeInDto data) {
//        playerService.forgetPwdSendVerifyCode(data);
//        return ProResult.success();
//    }
//
//    @PostMapping("forgetPwdChangePwd")
//    @ApiOperation(value = "忘记密码-修改密码", notes = "忘记密码-修改密码")
//    public ProResult<?> forgetPwdChangePwd(@RequestBody @Validated ForgetPasswordInDto data) {
//        playerService.forgetPwdChangePwd(data);
//        return ProResult.success();
//    }
//
//    @PostMapping("changePwd")
//    @ApiOperation(value = "修改密码", notes = "修改密码")
//    public ProResult<?> changePwd(@RequestBody @Validated ChangePwdInDto data) {
//        playerService.changePwd(data);
//        return ProResult.success();
//    }
//
//    @GetMapping("bindSecurityPwd")
//    @ApiOperation(value = "绑定支付密码", notes = "绑定支付密码")
//    public ProResult<?> bindSecurityPwd(@RequestParam String password) {
//        playerService.bindSecurityPwd(password);
//        return ProResult.success();
//    }
//
//    @PostMapping("changeSecurityPwd")
//    @ApiOperation(value = "修改支付密码", notes = "修改支付密码")
//    public ProResult<?> changeSecurityPwd(@RequestBody @Validated ChangePwdInDto data) {
//        playerService.changeSecurityPwd(data);
//        return ProResult.success();
//    }
//
//
//    @GetMapping("setRegisterPlayerInitReferralCode")
//    @PassToken
//    @ApiOperation(value = "解决玩家丢失邀请码问题", notes = "解决玩家丢失邀请码问题")
//    public ProResult<?> setRegisterPlayerInitReferralCode(String code, HttpServletRequest request) {
//        playerService.setRegisterPlayerInitReferralCode(code,request);
//        return ProResult.success();
//    }
//
//    @GetMapping("checkCpfInfo")
//    @PassToken
//    @ApiOperation(value = "校验cpf信息是否存在", notes = "校验cpf信息是否存在")
//    public ProResult<Boolean> checkCpfInfo(String cpf, HttpServletRequest request) {
//        return ProResult.success(playerService.checkCpfInfo(cpf));
//    }
//
//    @GetMapping("getVipUpgrade")
//    @PassToken
//    @ApiOperation(value = "获取vip成长值配置", notes = "获取vip成长值配置")
//    public ProResult<Integer> getVipUpgrade( HttpServletRequest request) {
//        return ProResult.success(playerService.getVipUpgrade());
//    }
//}
