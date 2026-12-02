package com.sqx.modules.log.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.common.utils.PageUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.log.entity.SysLogLoginEntity;
import com.sqx.modules.log.service.SysLogLoginService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.Map;


/**
 * 登录日志
 *
 * @author fang
 *
 */
@RestController
@RequestMapping("sys/log/login")
@Api(tags = "登录日志")
public class SysLogLoginController {

    @Autowired
    private SysLogLoginService sysLogLoginService;

    @PostMapping("/page")
    @ApiOperation("分页")
    public Result page(@RequestBody JSONObject params) {
        Result page = sysLogLoginService.page(params);
        return page;
    }


}