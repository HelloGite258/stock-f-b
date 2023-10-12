package com.game.business.referral;

import com.game.utils.formatting.ProResult;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("change")
public class ChangePlayerInfoController {

    @Resource
    private ChangePlayerInfoService changePlayerInfoService;

    @GetMapping("changePlayerInfoCount")
    public ProResult<?> changePlayerInfoCount(HttpServletRequest request){
        return ProResult.success(changePlayerInfoService.changePlayerInfoCount(request));
    }

    @GetMapping("effectiveBetting")
    public ProResult<?> effectiveBetting(HttpServletRequest request, @RequestParam("year") String year, @RequestParam("month") String month){
        return ProResult.success(changePlayerInfoService.effectiveBetting(request,year,month));
    }
}
