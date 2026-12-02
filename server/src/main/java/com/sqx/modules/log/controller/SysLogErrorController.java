package com.sqx.modules.log.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.common.utils.PageUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.log.entity.SysLogErrorEntity;
import com.sqx.modules.log.service.SysLogErrorService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.Map;


/**
 * 异常日志
 *
 * @author fang
 *
 */
@RestController
@RequestMapping("sys/log/error")
@Api(tags = "异常日志")
public class SysLogErrorController {

    @Autowired
    private SysLogErrorService sysLogErrorService;

    @PostMapping("/page")
    @ApiOperation("异常日志分页")
    public Result page(@RequestBody JSONObject params) {
        Result result = sysLogErrorService.page(params);
        return result;
    }


}