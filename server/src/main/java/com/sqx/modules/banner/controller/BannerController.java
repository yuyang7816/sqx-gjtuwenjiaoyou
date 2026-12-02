package com.sqx.modules.banner.controller;


import com.sqx.common.utils.Result;
import com.sqx.modules.banner.entity.Banner;
import com.sqx.modules.banner.service.BannerService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;

/**
 * @author fang
 * @date 2020/7/9
 */
@Slf4j
@RestController
@Api(value = "banner图", tags = {"banner图"})
@RequestMapping(value = "/banner")
public class BannerController {


    @Autowired
    private BannerService bannerService;


    @RequestMapping(value = "/selectBannerList", method = RequestMethod.GET)
    @ApiOperation("查询所有banner图")
    @ResponseBody
    public Result selectBannerList(HttpServletRequest request, Integer classify, String languageType){
        if (StringUtils.isBlank(languageType)) {
            languageType = request.getHeader(HttpHeaders.ACCEPT_LANGUAGE);
        }
        return Result.success().put("data",bannerService.selectBannerLists(classify, languageType));
    }


    @RequestMapping(value = "/selectBannerPage", method = RequestMethod.GET)
    @ApiOperation("查询所有banner图")
    @ResponseBody
    public Result selectBannerPage(HttpServletRequest request, Integer page,Integer limit,Integer classify,Integer state,String city, String languageType){
        return Result.success().put("data",bannerService.selectPage(page,limit,classify,state,city, languageType));
    }


    @RequestMapping(value = "/selectBannerById", method = RequestMethod.GET)
    @ApiOperation("根据id查看详细信息")
    @ResponseBody
    public Result selectBannerById(Long id, String languageType){
        return Result.success().put("data",bannerService.selectBannerById(id, languageType));
    }

    @RequestMapping(value = "/updateBannerStateById", method = RequestMethod.POST)
    @ApiOperation("隐藏banner图")
    @ResponseBody
    public Result updateBannerStateById(Long id){
        return bannerService.updateBannerStateById(id);
    }

    @RequestMapping(value = "/updateBannerById", method = RequestMethod.POST)
    @ApiOperation("修改banner图")
    @ResponseBody
    public Result updateBannerById(@RequestBody Banner banner){
        bannerService.updateBannerById(banner);
        return Result.success();
    }

    @RequestMapping(value = "/deleteBannerById", method = RequestMethod.GET)
    @ApiOperation("删除banner图")
    @ResponseBody
    public Result deleteBannerById(String ids){
        bannerService.deleteBannerById(Arrays.asList(ids.split(",")));
        return Result.success();
    }

    @RequestMapping(value = "/insertBanner", method = RequestMethod.POST)
    @ApiOperation("添加banner图")
    @ResponseBody
    public Result insertBanner(@RequestBody Banner banner){
        bannerService.insertBanner(banner);
        return Result.success();
    }



}