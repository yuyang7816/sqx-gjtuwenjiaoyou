package com.sqx.modules.app.controller.app;

import com.sqx.common.utils.Result;
import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.app.entity.UserCertification;
import com.sqx.modules.app.service.UserCertificationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@AllArgsConstructor
@RequestMapping("/app/userCertification")
@Api("app实 名 认 证")
public class AppUserCertificationController {

    private UserCertificationService userCertificationService;

    /**
     * 实名认证
     **/
    @RequestMapping("/insert")
    @Login
    @ApiOperation("实名认证")
    public Result insert(@RequestAttribute Long userId, UserCertification userCertification) {
        userCertification.setUserId(userId);
        return userCertificationService.insert(userCertification);

    }

    /**
     * 是否进行实名
     */
    @RequestMapping("/isInsert")
    @Login
    @ApiOperation("是否进行实名")
    public Result isInsert(@RequestAttribute Long userId) {
        return userCertificationService.isInsert(userId);
    }

    /**
     * 查询自己的实名信息
     */
    @RequestMapping("/queryInsert")
    @Login
    @ApiOperation("查询自己的实名信息")
    public Result queryInsert(@RequestAttribute Long userId) {

        return userCertificationService.queryInsert(userId);
    }

    @Login
    @GetMapping("/getAgentAuthUserList")
    @ApiOperation("获取代理区域的实名认证列表")
    public Result getAgentAuthUserList(Integer page, Integer limit, @RequestAttribute("userId") Long agentUserId, UserCertification userCertification) {
        return Result.success().put("data", userCertificationService.getAgentUserList(page, limit, agentUserId, userCertification));
    }


    @GetMapping("/authAgentUser")
    @ApiOperation("审核代理区域的实名认证")
    public Result authAgentUser(Integer status, Long id, String remek) {
        return userCertificationService.auditorUserCertification(status, id, remek);
    }

}
