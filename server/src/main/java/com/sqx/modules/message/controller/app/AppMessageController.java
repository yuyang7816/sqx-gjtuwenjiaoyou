package com.sqx.modules.message.controller.app;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.common.annotation.SysLog;
import com.sqx.common.utils.DateUtils;
import com.sqx.common.utils.PageUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.message.entity.MessageInfo;
import com.sqx.modules.message.service.MessageService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @author fang
 * @date 2020/7/13
 */
@RestController
@Api(value = "消息管理", tags = {"消息管理"})
@RequestMapping(value = "/app/message")
public class AppMessageController {

    @Autowired
    private MessageService messageService;

    @Login
    @RequestMapping(value = "/selectMessageByUserId", method = RequestMethod.GET)
    @ApiOperation("查询用户消息")
    @ResponseBody
    public Result selectUserRecharge(int page, int limit,@RequestAttribute("userId") Long userId,Integer state,Integer platform,Integer status){
        Map<String,Object> map=new HashMap<>();
        map.put("page",page);
        map.put("limit",limit);
        map.put("userId",userId);
        map.put("state",state);
        map.put("platform",platform);
        map.put("status",status);
        PageUtils pageUtils = messageService.selectMessageList(map);
        messageService.updateSendState(userId,state);
        return Result.success().put("data",pageUtils);
    }

    @Login
    @RequestMapping(value = "/selectMessageByUserIdLimit1", method = RequestMethod.GET)
    @ApiOperation("查询用户消息")
    @ResponseBody
    public Result selectMessageByUserIdLimit1(@RequestAttribute("userId") Long userId){
        Map<String,Object> map=new HashMap<>();
        map.put("page",1);
        map.put("limit",1);
        map.put("userId",userId);
        return Result.success().put("data",messageService.selectMessageList(map));
    }

    @Login
    @GetMapping("/selectMessageById")
    @ApiOperation("根据id查详情")
    public Result selectMessageById(Long id){
        return Result.success().put("data",messageService.getById(id));
    }


    @Login
    @PostMapping("/insertMessage")
    @ApiOperation("添加投诉")
    @SysLog(value = "添加投诉",type = "2")
    public Result insertMessage(@RequestBody MessageInfo messageInfo){
        if(StringUtils.isNotEmpty(messageInfo.getState()) && "300".equals(messageInfo.getState())){
            messageInfo.setIsSee("0");
        }else{
            messageInfo.setIsSee("2");
        }

        messageService.saveBody(messageInfo);
        return Result.success();
    }

    @Login
    @PostMapping("/updateMessage")
    @ApiOperation("修改")
    @SysLog(value = "修改消息",type = "2")
    public Result updateMessage(@RequestBody MessageInfo messageInfo){
        messageService.update(messageInfo);
        return Result.success();
    }

    @Login
    @PostMapping("/deleteMessage")
    @ApiOperation("删除")
    public Result deleteMessage(Long id){
        messageService.delete(id);
        return Result.success();
    }

    @RequestMapping(value = "/page/{state}/{page}/{limit}", method = RequestMethod.GET)
    @ApiOperation("管理平台分页查询公告接口")
    @ResponseBody
    public Result getBodyPage(@PathVariable Integer state, @PathVariable Integer page, @PathVariable int limit,String platformId) {
        Map<String,Object> map=new HashMap<>();
        map.put("page",page);
        map.put("limit",limit);
        map.put("state",state);
        map.put("platformId",platformId);
        map.put("type",null);
        map.put("userId",null);
        return Result.success().put("data",messageService.selectMessageList(map));
    }

    @RequestMapping(value = "/selectMessageList", method = RequestMethod.GET)
    @ApiOperation("管理平台分页查询公告接口")
    @ResponseBody
    public Result selectMessageList( Integer state,Integer page,int limit,String platformId) {
        Map<String,Object> map=new HashMap<>();
        map.put("page",page);
        map.put("limit",limit);
        map.put("state",state);
        map.put("platformId",platformId);
        map.put("type",null);
        map.put("userId",null);
        return Result.success().put("data",messageService.selectMessageList(map));
    }

    @Login
    @GetMapping("/selectActivityMessageList")
    @ApiOperation("查询我扫码和被扫码的用户")
    public Result selectActivityMessageList(Integer page,Integer limit,Long userId,Long byUserId){
        return messageService.selectActivityMessageList(page, limit, userId, byUserId);
    }


    @Login
    @GetMapping("/selectActivitySignList")
    @ApiOperation("查询签到用户")
    public Result selectActivitySignList(Integer page,Integer limit,Long activityId,String activityName,String userName,String phone){
        return messageService.selectActivitySignList(page, limit, activityId, activityName, userName, phone);
    }

    @GetMapping("/selectMessageUser")
    @ApiOperation("查询地址")
    public Result selectMessageUser(Long userId,String uuid){
        MessageInfo messageInfo = messageService.getOne(new QueryWrapper<MessageInfo>()
                .eq(Objects.nonNull(userId), "user_id", userId)
                .eq("title", uuid)
                .eq("state", 10)
                .last("order by create_at desc limit 1"));
        return Result.success().put("data",messageInfo);
    }

    @PostMapping("/saveMessageUser")
    @ApiOperation("添加地址")
    public Result saveMessageUser(@RequestBody JSONObject jsonObject) {
        String userId=jsonObject.getString("userId");
        String uuid=jsonObject.getString("uuid");
        JSONObject contentObj=jsonObject.getJSONObject("content");
        JSONObject content = null;
        if (contentObj != null){
            content = jsonObject.getJSONObject("content");
        }
        String type=jsonObject.getString("type");
        Integer platform=jsonObject.getInteger("platform");
        MessageInfo messageInfo=new MessageInfo();
        if (org.apache.commons.lang.StringUtils.isNotBlank(String.valueOf(content))){
            messageInfo.setContent(String.valueOf(content));
        }
        messageInfo.setState("10");
        messageInfo.setType(type);
        messageInfo.setPlatform(platform);
        messageInfo.setTitle(uuid);
        messageInfo.setUserId(userId);
        messageInfo.setCreateAt(DateUtils.format(new Date()));
        messageService.saveBody(messageInfo);
        return Result.success().put("data",jsonObject);
    }

}