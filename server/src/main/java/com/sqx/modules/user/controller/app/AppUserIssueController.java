package com.sqx.modules.user.controller.app;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.common.utils.DateUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.app.annotation.LoginUser;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.entity.UserMoneyDetails;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.coin.entity.UserCoinBalance;
import com.sqx.modules.coin.service.UserCoinBalanceService;
import com.sqx.modules.common.service.CommonInfoService;
import com.sqx.modules.search.service.AppSearchService;
import com.sqx.modules.user.entity.UserIssue;
import com.sqx.modules.user.service.UserIssueService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;


@RestController
@Api(value = "用户端-个人资料信息", tags = {"用户端-个人资料信息"})
@RequestMapping("/app/userIssue")
public class AppUserIssueController {

    @Autowired
    private UserIssueService userIssueService;
    @Autowired
    private AppSearchService appSearchService;
    

    @Login
    @PostMapping("/insertUserIssue")
    @ApiOperation("添加个人资料信息")
    public Result insertUserIssue(@LoginUser UserEntity user, @RequestBody UserIssue userIssue){
        return userIssueService.insertUserIssue(user, userIssue);
    }

    @Login
    @PostMapping("/updateUserIssue")
    @ApiOperation("修改个人资料信息")
    public Result updateUserIssue(@RequestBody UserIssue userIssue){
        userIssueService.updateById(userIssue);
        return Result.success();
    }

    @Login
    @PostMapping("/deleteUserIssue")
    @ApiOperation("删除个人资料信息")
    public Result deleteUserIssue(Long userIssueId){
        userIssueService.removeById(userIssueId);
        return Result.success();
    }

    @GetMapping("/selectUserIssueList")
    @ApiOperation("查询个人资料信息列表")
    public Result selectUserIssueList(Integer page,Integer limit, Long byUserId, String nickName, String phone, String userName,
                                      Integer sex, String address, Integer status,String city,String label,Integer isAuthentication,
                                      String longitude,String latitude,Integer isRecommend,Integer sort,Integer isVoiceChat,
                                      Integer isVideoChat,Integer isPreference,Integer maxAge,Integer minAge,Integer isBeautiful){
        if(byUserId!=null && StringUtils.isNotBlank(nickName)){
            //记录或更新搜索内容
            appSearchService.insetAppSearch(nickName, byUserId);
        }
        if(status==null){
            status=2;
        }
        return userIssueService.selectUserIssueList(page, limit, null, nickName,phone,
                userName, sex, address, status,city,label,isAuthentication,longitude,latitude,isRecommend,sort,isVoiceChat,
                isVideoChat,isPreference,maxAge,minAge,isBeautiful);
    }


    @GetMapping("/selectUserIssueDetails")
    @ApiOperation("查询个人资料信息详情")
    public Result selectUserIssueDetails(Long userIssueId,Long userId){
        return Result.success().put("data",userIssueService.selectUserIssueById(userIssueId,userId));
    }

    @Login
    @GetMapping("/selectUserIssueDetailsByUserId")
    @ApiOperation("查询个人资料信息详情")
    public Result selectUserIssueDetailsByUserId(@RequestAttribute Long userId){
        return Result.success().put("data",userIssueService.selectUserIssueDetailsByUserId(userId));
    }

    @Login
    @GetMapping("/selectUserIssueDetailsByUserIds")
    @ApiOperation("查询个人资料信息详情")
    public Result selectUserIssueDetailsByUserIds(Long userId){
        return Result.success().put("data",userIssueService.selectUserIssueDetailsByUserId(userId));
    }

}
