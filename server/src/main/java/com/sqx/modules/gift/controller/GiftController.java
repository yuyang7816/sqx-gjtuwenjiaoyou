package com.sqx.modules.gift.controller;

import com.alibaba.fastjson.JSONObject;
import com.sqx.common.annotation.SysLog;
import com.sqx.common.utils.Result;
import com.sqx.modules.gift.entity.Gift;
import com.sqx.modules.gift.entity.GiftUser;
import com.sqx.modules.gift.service.GiftService;
import com.sqx.modules.gift.service.GiftUserService;
import com.sqx.modules.languageType.service.LanguageTypeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.text.SimpleDateFormat;
import java.util.Date;

@RestController
@RequestMapping("/gift")
@Api(value = "管理端-礼物", tags = {"管理端-礼物"})
public class GiftController {

    @Autowired
    private GiftService giftService;
    @Autowired
    private GiftUserService giftUserService;
    @Autowired
    private LanguageTypeService languageTypeService;

    @PostMapping("/insertGift")
    @ApiOperation("添加礼物")
    public Result insertGift(@RequestBody Gift gift){
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        gift.setCreateTime(simpleDateFormat.format(new Date()));
        String languageTypeName = languageTypeService.getLanguageTypeName(gift.getLanguageType());
        gift.setLanguageName(languageTypeName);

        giftService.save(gift);
        return Result.success();
    }

    @PostMapping("/updateGift")
    @ApiOperation("修改礼物")
    public Result updateGift(@RequestBody Gift gift){
        giftService.updateById(gift);
        return Result.success();
    }

    @PostMapping("/deleteGift")
    @ApiOperation("删除礼物")
    public Result deleteGift(Long giftId){
        giftService.removeById(giftId);
        return Result.success();
    }

    @GetMapping("/selectGiftList")
    @ApiOperation("查询礼物列表")
    public Result selectGiftList(Integer status,String giftName){
        return Result.success().put("data",giftService.selectGiftList(status, giftName));
    }

    @GetMapping("/selectGiftPage")
    @ApiOperation("查询礼物列表分页")
    public Result selectGiftPage(Integer page,Integer limit,Integer status,String giftName,String languageType){
        return giftService.selectGiftPage(page, limit, status, giftName,languageType);
    }

    @GetMapping("/selectGiftUser")
    @ApiOperation("查询用户礼物列表")
    public Result selectGiftUser(Integer page, Integer limit, Long userId,Long sendUserId,String userName,String phone,String sendUserName,String sendPhone,String giftName){
        return giftUserService.selectGiftUser(page, limit, userId, sendUserId, userName, phone, sendUserName, sendPhone, giftName);
    }


    @PostMapping("/sendGift")
    @ApiOperation("赠送礼物")
    @SysLog(value = "系统赠送礼物",type = "1")
    public Result sendGift(@RequestBody GiftUser giftUser){
        return giftUserService.sendGift(giftUser);
    }



    @ApiOperation("礼物排行总榜")
    @PostMapping("/giftRankingList")
    public Result giftRankingList(@RequestBody JSONObject params){
        Result result = giftUserService.giftRankingList(params);
        return result;
    }


    @GetMapping("/selectConsumptionList")
    @ApiOperation("消费榜单")
    public Result selectConsumptionList(Integer page,Integer limit,Integer type,String userName,String phone){
        return giftUserService.selectConsumptionList(page, limit, type,userName,phone);
    }


    @GetMapping("/selectIncomeList")
    @ApiOperation("收入榜单")
    public Result selectIncomeList(Integer page,Integer limit,Integer type,String userName,String phone){
        return giftUserService.selectIncomeList(page, limit, type,userName,phone);
    }


}
