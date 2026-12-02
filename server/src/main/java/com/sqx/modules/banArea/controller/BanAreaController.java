package com.sqx.modules.banArea.controller;

import com.sqx.common.utils.Result;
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
@RequestMapping("/admin/banArea/")
public class BanAreaController {
    @Autowired
    private IBanAreaService banAreaService;

    @ApiOperation("添加|修改禁止区域")
    @PostMapping("saveBanArea")
    public Result saveBanArea(@RequestBody BanArea banArea){
        return banAreaService.saveBanArea(banArea);
    }

    @ApiOperation("获取禁止区域列表")
    @GetMapping("getBanAreaList")
    public Result getBanAreaList(Integer page,Integer limit,BanArea banArea){
        return Result.success().put("data", banAreaService.getBanAreaList(page,limit,banArea,2));
    }

    @ApiOperation("删除禁止区域")
    @GetMapping("deleteArea")
    public Result deleteArea(Long areaId){
        return banAreaService.removeById(areaId)?Result.success():Result.error();
    }

}
