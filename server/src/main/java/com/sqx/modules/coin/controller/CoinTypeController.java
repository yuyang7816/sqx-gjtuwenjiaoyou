package com.sqx.modules.coin.controller;

import com.alibaba.fastjson.JSONObject;
import com.sqx.common.utils.Result;
import com.sqx.modules.coin.entity.CoinType;
import com.sqx.modules.coin.service.CoinTypeService;
import io.swagger.annotations.ApiOperation;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 金币金额类型表(CoinType)表控制层
 *
 * @author makejava
 * @since 2024-04-10 20:54:07
 */
@RestController
@RequestMapping("/coinType")
public class CoinTypeController {
    /**
     * 服务对象
     */
    @Resource
    private CoinTypeService coinTypeService;

    /**
     * 增加充值金币分类
     * @param coinType
     * @return
     */
    @ApiOperation("增加充值金币分类")
    @PostMapping("/insert")
    public Result insert(@RequestBody CoinType coinType){
        Result insert = coinTypeService.insert(coinType);
        return insert;
    }

    /**
     * 查询充值金币分类
     * @param coinType
     * @return
     */
    @ApiOperation("查询充值金币分类")
    @PostMapping("/query")
    public Result query(@RequestBody JSONObject params){
        Result result = coinTypeService.queryByPage(params);
        return result;
    }

    /**
     * 修改充值金额类型
     * @param coinType
     * @return
     */
    @ApiOperation("修改充值金额类型")
    @PostMapping("/edit")
    public Result query(@RequestBody CoinType coinType){
        Result update = coinTypeService.update(coinType);
        return update;
    }

    /**
     * 删除充值金额类型
     * @param id
     * @return
     */
    @ApiOperation("删除充值金额类型")
    @GetMapping("/del/{id}")
    public Result delById(@PathVariable Integer id){
        Result result = coinTypeService.deleteById(id);
        return result;
    }


    @ApiOperation("金币明细记录")
    @PostMapping("/coinRecord")
    public Result coinRecord(HttpServletRequest request, @RequestBody JSONObject params){
        String languageType = request.getHeader(HttpHeaders.ACCEPT_LANGUAGE);
        params.put("languageType", languageType);
        Result result = coinTypeService.coinRecord(params);
        return result;
    }



}

