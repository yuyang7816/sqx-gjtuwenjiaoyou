package com.sqx.modules.chat.controller;

import com.sqx.common.utils.Result;
import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.chat.entity.ChatContent;
import com.sqx.modules.chat.entity.ChatConversation;
import com.sqx.modules.chat.service.ChatContentService;
import com.sqx.modules.chat.service.ChatConversationService;
import com.sqx.modules.chats.service.ChatsService;
import com.sqx.modules.common.service.CommonInfoService;
import com.sqx.modules.utils.TLSSigAPIv2;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@Api(value = "聊天", tags = {"聊天"})
@RequestMapping(value = "/chat")
public class ChatController {

    @Autowired
    private ChatContentService chatContentService;
    @Autowired
    private ChatConversationService chatConversationService;
    @Autowired
    private CommonInfoService commonInfoService;

    @GetMapping("/selectChatConversationPage")
    @ApiOperation("获取聊天会话")
    public Result selectChatConversationPage(Integer page, Integer limit, Long userId, String nickName,String content,Integer videoStatus){
        return Result.success().put("data",chatConversationService.selectChatConversationPage(page, limit, userId,nickName,content,null,videoStatus));
    }


    @GetMapping("/selectChatContent")
    @ApiOperation("获取聊天记录")
    public Result selectChatContent(Integer page,Integer limit,Long chatConversationId,String content,String userName,String phone,
                                    String startTime,String endTime){
        return Result.success().put("data",chatContentService.selectChatContentPage(page, limit, chatConversationId,content,userName,phone,
                null,startTime,endTime));
    }


    @PostMapping("/deleteChatContentById")
    @ApiOperation("删除某一句聊天记录")
    public Result deleteChatContentById(Long chatContentId){
        chatContentService.removeById(chatContentId);
        return Result.success();
    }

    @PostMapping("/deleteChatContentAll")
    @ApiOperation("删除所有聊天会话")
    public Result deleteChatContentAll(Long chatConversationId){
        chatConversationService.removeById(chatConversationId);
        return Result.success();
    }


    @PostMapping("/removeChatContentById")
    @ApiOperation("删除某一条聊天记录")
    public Result removeChatContentById(Long chatContentId){
        ChatContent chatContent = chatContentService.getById(chatContentId);
        chatContent.setIsDelete(1);
        chatContentService.updateById(chatContent);
        return Result.success();
    }


    @PostMapping("/removeChatContentAll")
    @ApiOperation("删除所有聊天会话")
    public Result removeChatContentAll(Long chatConversationId){
        ChatConversation chatConversation = chatConversationService.getById(chatConversationId);
        chatConversation.setIsDelete(1);
        chatConversationService.updateById(chatConversation);
        chatContentService.updateChatContentStatusByUserIdAndChatId(chatConversation.getUserId(), chatConversationId);
        chatContentService.updateChatContentStatusByUserIdAndChatId(chatConversation.getFocusedUserId(), chatConversationId);
        return Result.success();
    }

    @GetMapping("/selectSign")
    @ApiOperation("生成权限")
    public Result selectSign(Long userId){
        String sdkappid = commonInfoService.findOne(814).getValue();
        String key = commonInfoService.findOne(813).getValue();
        String s = TLSSigAPIv2.genUserSig(String.valueOf(userId), 86400, Long.parseLong(sdkappid), key);
        return Result.success().put("data",s);
    }

    @PostMapping("/updateChatContent")
    @ApiOperation("关闭房间")
    public Result updateChatContent(Long chatContentId,Integer videoStatus,String voiceLength,Integer minute){
        return chatContentService.updateChatContent(chatContentId, videoStatus, voiceLength, minute);
    }


}
