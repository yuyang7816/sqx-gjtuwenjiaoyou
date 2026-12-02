package com.sqx.modules.app.controller.app;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.common.utils.DateUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.app.entity.Risk;
import com.sqx.modules.app.entity.UserDetails;
import com.sqx.modules.app.service.RiskService;
import com.sqx.modules.app.service.UserDetailsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;


@RestController
@RequestMapping("/app/userDetails")
@Api(value = "用户资料信息", tags = {"用户资料信息"})
public class AppUserDetailsController {

    @Autowired
    private UserDetailsService userDetailsService;

    @PostMapping("/insertUserDetails")
    @ApiOperation("提交个人资料审核")
    public Result insertUserDetails(@RequestBody UserDetails userDetails){
        return userDetailsService.insertUserDetails(userDetails);
    }

    @PostMapping("/deleteUserDetails")
    @ApiOperation("删除个人资料审核")
    public Result deleteUserDetails(Long userDetailsId){
        userDetailsService.removeById(userDetailsId);
        return Result.success();
    }

    @PostMapping("/auditUserDetails")
    @ApiOperation("审核个人资料信息")
    public Result auditUserDetails(String ids,Integer status,String auditContent){
        return userDetailsService.auditUserDetails(ids, status, auditContent);
    }

    @GetMapping("/selectUserDetailsByUserId")
    @ApiOperation("查询自己的个人资料提交记录")
    public Result selectUserDetailsByUserId(Long userId){
        return Result.success().put("data",userDetailsService.getOne(new QueryWrapper<UserDetails>().eq("user_id",userId)));
    }




}
