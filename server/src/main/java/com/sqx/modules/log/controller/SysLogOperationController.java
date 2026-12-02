package com.sqx.modules.log.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.common.utils.PageUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.log.entity.SysLogOperationEntity;
import com.sqx.modules.log.service.SysLogOperationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.Map;


/**
 * 操作日志
 *
 * @author fang
 *
 */
@RestController
@RequestMapping("sys/log/operation")
@Api(tags = "操作日志")
public class SysLogOperationController {

    @Autowired
    private SysLogOperationService sysLogOperationService;

    @PostMapping("/page")
    @ApiOperation("分页")
    public Result page(@ApiIgnore @RequestBody JSONObject params) {
        Result page = sysLogOperationService.page(params);
        return page;
    }


}