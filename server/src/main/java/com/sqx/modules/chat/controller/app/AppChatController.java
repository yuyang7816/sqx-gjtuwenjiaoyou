package com.sqx.modules.chat.controller.app;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.common.annotation.SysLog;
import com.sqx.common.utils.DateUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.entity.UserMoneyDetails;
import com.sqx.modules.app.service.UserMoneyDetailsService;
import com.sqx.modules.app.service.UserMoneyService;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.chat.entity.ChatContent;
import com.sqx.modules.chat.entity.ChatConversation;
import com.sqx.modules.chat.service.ChatContentService;
import com.sqx.modules.chat.service.ChatConversationService;
import com.sqx.modules.coin.entity.UserCoinBalance;
import com.sqx.modules.coin.service.UserCoinBalanceService;
import com.sqx.modules.common.service.CommonInfoService;
import com.sqx.modules.message.entity.MessageInfo;
import com.sqx.modules.message.service.MessageService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.sqx.modules.utils.TLSSigAPIv2;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@RestController
@Api(value = "聊天", tags = {"聊天"})
@RequestMapping(value = "/app/chat")
public class AppChatController {

    @Autowired
    private ChatContentService chatContentService;
    @Autowired
    private ChatConversationService chatConversationService;
    @Autowired
    private MessageService messageService;
    @Autowired
    private CommonInfoService commonInfoService;
    @Autowired
    private UserCoinBalanceService userCoinBalanceService;
    @Autowired
    private UserMoneyDetailsService userMoneyDetailsService;
    @Autowired
    private UserService userService;
    @Autowired
    private UserMoneyService userMoneyService;


    @Login
    @GetMapping("/selectChatConversationPage")
    @ApiOperation("获取聊天会话")
    public Result selectChatConversationPage(Integer page,Integer limit,@RequestAttribute("userId") Long userId){
        return Result.success().put("data",chatConversationService.selectChatConversationPage(page, limit, userId,null,null,1,null));
    }

    @Login
    @PostMapping("/insertChatConversation")
    @ApiOperation("发起聊天")
    @SysLog(value = "发起聊天",type = "2")
    public Result insertChatConversation(@RequestAttribute Long userId,@RequestBody ChatConversation chatConversation){
        return chatConversationService.insertChatConversations(userId,chatConversation);
    }

    @Login
    @GetMapping("/selectUserChatVideo")
    @ApiOperation("查询是否有正在进行中的语音通话")
    public Result selectUserChatVideo(@RequestAttribute("userId") Long userId){
        return Result.success().put("data",chatContentService.selectUserChatVideo(userId));
    }


    @Login
    @PostMapping("/insertChatConversationByChatVideo")
    @ApiOperation("发起视频或语音")
    public Result insertChatConversationByChatVideo(@RequestAttribute Long userId,@RequestBody ChatConversation chatConversation){
        return chatConversationService.insertChatConversationByChatVideo(userId,chatConversation,chatConversation.getMessageType());
    }

    @Login
    @GetMapping("/selectChatContent")
    @ApiOperation("获取聊天记录")
    public Result selectChatContent(Integer page,Integer limit,Long chatConversationId,@RequestAttribute("userId") Long userId,String content){
        //清空未读消息
        chatContentService.updateChatContentStatusByUserIdAndChatId(userId, chatConversationId);
        ChatConversation byId = chatConversationService.getById(chatConversationId);
        if(byId!=null){
            boolean flag=false;
            if(String.valueOf(byId.getIsWxMsg()).equals(String.valueOf(userId))){
                byId.setIsWxMsg(0);
                flag=true;
            }
            if(String.valueOf(byId.getIsSendMsg()).equals(String.valueOf(userId))){
                byId.setIsSendMsg(0);
                flag=true;
            }
            if(flag){
                chatConversationService.updateById(byId);
            }
        }
        return Result.success().put("data",chatContentService.selectChatContentPage(page, limit, chatConversationId,content,
                null,null,1,null,null));
    }

    @Login
    @GetMapping("/selectChatCount")
    @ApiOperation("获取未读消息数量")
    public Result selectChatCount(@RequestAttribute("userId") Long userId){
        int chatCount = chatContentService.selectChatCount(userId);
        int talkMessageCount = messageService.count(new QueryWrapper<MessageInfo>().eq("is_see", 0).eq("state",4).eq("user_id", userId));
        int systemMessageCount = messageService.count(new QueryWrapper<MessageInfo>().eq("is_see", 0).eq("state",5).eq("user_id", userId));
        int pingMessageCount = messageService.count(new QueryWrapper<MessageInfo>().eq("is_see", 0).eq("state",6).eq("user_id", userId));
        int giftMessageCount = messageService.count(new QueryWrapper<MessageInfo>().eq("is_see", 0).eq("state",7).eq("user_id", userId));
        Map<String,Object> result=new HashMap<>();
        result.put("chatCount",chatCount);
        result.put("talkMessageCount",talkMessageCount);
        result.put("systemMessageCount",systemMessageCount);
        result.put("pingMessageCount",pingMessageCount);
        result.put("giftMessageCount",giftMessageCount);
        return Result.success().put("data",result);

    }

    @Login
    @PostMapping("/removeChatContentById")
    @ApiOperation("删除某一条聊天记录")
    public Result removeChatContentById(Long chatContentId){
        ChatContent chatContent = chatContentService.getById(chatContentId);
        chatContent.setIsDelete(1);
        chatContentService.updateById(chatContent);
        return Result.success();
    }

    @Login
    @PostMapping("/removeChatContentAll")
    @ApiOperation("删除所有聊天会话")
    public Result removeChatContentAll(Long chatConversationId){
        ChatConversation chatConversation = chatConversationService.getById(chatConversationId);
        chatConversation.setIsDelete(1);
        chatConversationService.updateById(chatConversation);
        chatContentService.updateChatContentStatusByUserIdAndChatIds(chatConversationId);
        return Result.success();
    }

    @Login
    @PostMapping("/updateChatWx")
    @ApiOperation("修改微信状态")
    public Result updateChatWx(Long chatContentId,Integer wxStatus,String byContent){
        ChatContent chatContent = chatContentService.getById(chatContentId);
        chatContent.setWxStatus(wxStatus);
        chatContent.setByContent(byContent);
        chatContentService.updateById(chatContent);
        return Result.success();
    }

    @Login
    @GetMapping("/selectSign")
    @ApiOperation("生成权限")
    public Result selectSign(@RequestAttribute Long userId){
        String sdkappid = commonInfoService.findOne(814).getValue();
        String key = commonInfoService.findOne(813).getValue();
        String s = TLSSigAPIv2.genUserSig(String.valueOf(userId), 86400, Long.parseLong(sdkappid), key);
        return Result.success().put("data",s);
    }

    @Login
    @PostMapping("/updateChatContent")
    @ApiOperation("关闭房间")
    public Result updateChatContent(Long chatContentId,Integer videoStatus,String voiceLength,Integer minute,@RequestAttribute Long userId){
        System.err.println(userId);
        return chatContentService.updateChatContent(chatContentId, videoStatus, voiceLength, minute);
    }


    @Login
    @PostMapping("/deductionCharges")
    @ApiOperation("扣费")
    public Result deductionCharges(Long chatContentId,Integer voiceLength){
        return chatContentService.deductionCharges(chatContentId, voiceLength);
    }


}