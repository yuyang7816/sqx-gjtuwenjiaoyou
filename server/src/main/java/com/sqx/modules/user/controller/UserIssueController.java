package com.sqx.modules.user.controller;

import com.sqx.common.utils.DateUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.annotation.LoginUser;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.user.entity.UserIssue;
import com.sqx.modules.user.service.UserIssueService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;


@RestController
@Api(value = "管理端-个人资料信息", tags = {"管理端-个人资料信息"})
@RequestMapping("/userIssue")
public class UserIssueController {

    @Autowired
    private UserIssueService userIssueService;
    @Autowired
    private UserService userService;

    @PostMapping("/insertUserIssue")
    @ApiOperation("添加个人资料信息")
    public Result insertUserIssue(@RequestBody UserIssue userIssue){
        return userIssueService.adminInsertUserIssue(userIssue);
    }

    @PostMapping("/updateUserIssue")
    @ApiOperation("修改个人资料信息")
    public Result updateUserIssue(@RequestBody UserIssue userIssue){
        UserEntity user = userService.getById(userIssue.getUserId());
        userIssueService.updateInsertUserIssue(user,userIssue);
        return Result.success();
    }

    @PostMapping("/deleteUserIssue")
    @ApiOperation("删除个人资料信息")
    public Result deleteUserIssue(Long userIssueId){
        userIssueService.removeById(userIssueId);
        return Result.success();
    }

    @GetMapping("/selectUserIssueList")
    @ApiOperation("查询个人资料信息列表")
    public Result selectUserIssueList(Integer page,Integer limit,Long userId, String nickName, String phone, String userName,
                                      Integer sex, String address, Integer status,String city,String label,Integer isAuthentication,
                                      String longitude,String latitude,Integer isRecommend,Integer sort,Integer isVoiceChat,
                                      Integer isVideoChat,Integer isPreference,Integer maxAge,Integer minAge,Integer isBeautiful){
        return userIssueService.selectUserIssueList(page, limit, userId, nickName, phone, userName, sex, address, status, city, label,
                isAuthentication, longitude, latitude, isRecommend, sort,isVoiceChat,isVideoChat,isPreference,maxAge,minAge,isBeautiful);
    }


}
