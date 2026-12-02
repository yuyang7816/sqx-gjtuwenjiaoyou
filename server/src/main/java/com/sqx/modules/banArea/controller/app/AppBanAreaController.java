package com.sqx.modules.banArea.controller.app;

import com.sqx.common.utils.Result;
import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.banArea.entity.BanArea;
import com.sqx.modules.banArea.service.IBanAreaService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author wuChang
 * @since 2023-08-28
 */
@RestController
@RequestMapping("/app/banArea/")
public class AppBanAreaController {
    @Autowired
    private IBanAreaService banAreaService;

    @Login
    @ApiOperation("添加|修改禁止区域")
    @PostMapping("saveBanArea")
    public Result saveBanArea(@RequestBody BanArea banArea,@RequestAttribute Long userId){
        banArea.setUserId(userId);
        return banAreaService.saveBanArea(banArea);
    }

    @ApiOperation("获取区域列表")
    @GetMapping("getBanAreaList")
    public Result getBanAreaList(Integer page,Integer limit,BanArea banArea){
        return Result.success().put("data", banAreaService.getBanAreaList(page,limit,banArea,1));
    }

    @GetMapping("/selectBanAreaById")
    @ApiOperation("查询详细的区域列表")
    public Result selectBanAreaById(Long areaId){
        return Result.success().put("data",banAreaService.getById(areaId));
    }

}
