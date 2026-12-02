package com.sqx.modules.app.controller.app;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.app.annotation.LoginUser;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.entity.UserMoney;
import com.sqx.modules.app.entity.UserMoneyDetails;
import com.sqx.modules.app.service.UserMoneyDetailsService;
import com.sqx.modules.app.service.UserMoneyService;
import com.sqx.modules.app.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/app/userMoney")
@Api("app 钱包 ")
public class AppUserMoneyController {

    @Autowired
    private UserMoneyService userMoneyService;
    @Autowired
    private UserMoneyDetailsService userMoneyDetailsService;
    @Autowired
    private UserService userService;

    @Login
    @GetMapping("/selectConsortiaPersonMoneyDetails")
    @ApiOperation("团队收益明细")
    public Result selectConsortiaPersonMoneyDetails(Integer page, Integer limit, Long byUserId, @RequestAttribute Long userId, Integer classify) {
        return userMoneyDetailsService.selectUserMoneyDetailsUserIdAndByUserId(page, limit, userId, byUserId, classify);
    }


    @GetMapping("/selectMyMoney")
    @Login
    @ApiOperation("我的钱包余额")
    public Result selectMyMoney(@RequestAttribute Long userId) {
        return Result.success().put("data", userMoneyService.selectUserMoneyByUserId(userId));
    }

    /**
     * 我的收益
     */
    @GetMapping("/selectMyProfit")
    @Login
    @ApiOperation("我的收益")
    public Result selectMyProfit(@RequestAttribute Long userId) {
        return Result.success().put("data", userMoneyService.selectMyProfit(userId));
    }


    /**
     * 余额明细
     */
    @GetMapping("/balanceDetailed")
    @Login
    @ApiOperation("余额明细")
    public Result balanceDetailed(@RequestAttribute("userId") Long loginId, Integer page, Integer limit, UserMoneyDetails userMoneyDetails, String time) {
        if (userMoneyDetails.getUserId() == null) {
            userMoneyDetails.setUserId(loginId);
        }
        return Result.success().put("data", userMoneyDetailsService.balanceDetailed(page, limit, userMoneyDetails, time));
    }

    @Login
    @ApiOperation("用户钱包余额明细（RMB）")
    @PostMapping("/detailsRecord")
    public Result queryUserMoneyDetatils(HttpServletRequest request, @RequestAttribute Long userId, @RequestBody JSONObject params){
        String languageType = request.getHeader(HttpHeaders.ACCEPT_LANGUAGE);
        params.put("languageType", languageType);
        Result result = userMoneyDetailsService.queryUserMoneyDetails(params, userId);
        return result;
    }


    /**
     * 收益明细
     */
    @GetMapping("/profitDetailed")
    @Login
    @ApiOperation("收益明细")
    public Result profitDetailed(@RequestAttribute Long userId, Long page, Long limit) {
        if (page != null || limit != null) {
            return Result.error("10072");
        } else {
            IPage ipage = new Page(page, limit);
            return Result.success().put("data", userMoneyService.profitDetailed(userId, ipage));
        }
    }



    @Login
    @GetMapping("getMyMoney")
    public Result getMyMoney(@RequestAttribute("userId") Long userId) {
        return Result.success().put("data", userMoneyService.getOne(new QueryWrapper<UserMoney>().eq("user_id", userId)));
    }

    @Login
    @GetMapping("selectTeamList")
    @ApiOperation("查询团队列表")
    public Result selectTeamList(HttpServletRequest request, @RequestAttribute("userId") Long userId,Integer page,Integer limit) {
        String languageType = request.getHeader(HttpHeaders.ACCEPT_LANGUAGE);
        return userMoneyDetailsService.selectTeamList(page, limit, userId, languageType);
    }

    @Login
    @GetMapping("/selectTeamUserList")
    @ApiOperation("获取团队列表")
    public Result selectTeamUserList(@LoginUser UserEntity user, Integer page, Integer limit, Integer type) {
        return userService.selectTeamUserList(page, limit, user.getInvitationCode(), type, user.getUserId());
    }

    @Login
    @GetMapping("/selectTeamStatistics")
    @ApiOperation("团队统计")
    public Result selectTeamStatistics(@LoginUser UserEntity user) {
        Double oneTeamMoney = userService.selectOrdersMoneyCountByUserId(user.getUserId(), 1);
        Integer oneTeamCount = userService.selectUserCountByInvitationCode(user.getInvitationCode(), 1);
        Double twoTeamMoney = userService.selectOrdersMoneyCountByUserId(user.getUserId(), 2);
        Integer twoTeamCount = userService.selectUserCountByInvitationCode(user.getInvitationCode(), 2);
        Integer teamCount = oneTeamCount + twoTeamCount;
        BigDecimal teamMoney = BigDecimal.valueOf(oneTeamMoney).add(BigDecimal.valueOf(twoTeamMoney));

        Map<String, Object> result = new HashMap<>();
        result.put("teamMoney", teamMoney);
        result.put("teamCount", teamCount);
        result.put("oneTeamMoney", oneTeamMoney);
        result.put("oneTeamCount", oneTeamCount);
        result.put("twoTeamMoney", twoTeamMoney);
        result.put("twoTeamCount", twoTeamCount);
        return Result.success().put("data", result);
    }

    @Login
    @ApiOperation("钱包余额购买金币")
    @PostMapping("/buyCoin")
    public Result buyCoin(@RequestAttribute Long userId,@RequestBody JSONObject params){
        Result result = userMoneyService.buyCoin(userId, params);
        return result;
    }

}
