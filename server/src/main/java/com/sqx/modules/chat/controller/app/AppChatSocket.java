package com.sqx.modules.chat.controller.app;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sqx.modules.app.entity.Blacklist;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.service.BlacklistService;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.chat.entity.ChatContent;
import com.sqx.modules.chat.entity.ChatConversation;
import com.sqx.modules.chat.service.ChatContentService;
import com.sqx.modules.chat.service.ChatConversationService;
import com.sqx.modules.log.service.SysLogOperationService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@ServerEndpoint("/chatSocket/{userId}")
public class AppChatSocket {//用户聊天

    /**
     * 在线人数
     */
    public static int onlineNumber = 0;
    /**
     * 以用户的id为key，WebSocket为对象保存起来
     */
    private static Map<String, AppChatSocket> clients = new ConcurrentHashMap<String, AppChatSocket>();
    private static SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    /**
     * 会话
     */
    private Session session;
    /**
     * 用户id
     */
    private String userId;

    // 这里使用静态，让 service 属于类
    private static ChatContentService chatContentService;
    private static UserService userService;
    private static BlacklistService blacklistService;
    private static ChatConversationService chatConversationService;
    private static SysLogOperationService sysLogOperationService;

    // 注入的时候，给类的 service 注入
    @Autowired
    public void setWxChatContentService(ChatContentService chatContentService,UserService userService,BlacklistService blacklistService,
                                        ChatConversationService chatConversationService,SysLogOperationService sysLogOperationService) {
        AppChatSocket.chatContentService = chatContentService;
        AppChatSocket.userService = userService;
        AppChatSocket.blacklistService = blacklistService;
        AppChatSocket.chatConversationService = chatConversationService;
        AppChatSocket.sysLogOperationService = sysLogOperationService;
    }




    /**
     * 建立连接
     *
     * @param session
     */
    @OnOpen
    public void onOpen(@PathParam("userId") String userId, Session session)
    {
        onlineNumber++;
        log.error("现在来连接的客户id："+userId);
        this.userId = userId;
        this.session = session;
        log.error("有新连接加入！ 当前在线人数" + onlineNumber);
        try {
            //把自己的信息加入到map当中去
            AppChatSocket appChatSocket = clients.get(userId);
            if(appChatSocket!=null){
                clients.remove(userId);
            }
            clients.put(userId, this);

            /*sendMessageTo("恭喜你连接成功！",wxUserId);*/
        }
        catch (Exception e){
            log.error(userId+"上线的时候通知所有人发生了错误");
        }

    }

    @OnError
    public void onError(Session session, Throwable error) {
        log.error("服务端发生了错误"+error.getMessage(),error);
        //error.printStackTrace();
    }
    /**
     * 连接关闭
     */
    @OnClose
    public void onClose()
    {
        onlineNumber--;
        //webSockets.remove(this);
        clients.remove(userId);
        log.error("有连接关闭！ 当前在线人数" + onlineNumber);
    }

    /**
     * 收到客户端的消息
     *
     * @param message 消息
     * @param session 会话
     */
    @OnMessage
    public void onMessage(String message, Session session)
    {
        try {
            if("HeartBeat".equals(message)){
                AppChatSocket chatSocket = clients.get(this.userId);
                try {
                    synchronized(chatSocket.session){
                        chatSocket.session.getBasicRemote().sendText(message);
                    }
                }catch (Exception e){
                    e.printStackTrace();
                }
            }else{
                JSONObject jsonObject = JSON.parseObject(message);
                String messageType = jsonObject.getString("messageType");
                if("99".equals(messageType)){
                    String byUserId = jsonObject.getString("userId");
                    AppChatSocket chatSocket = clients.get(byUserId);
                    try {
                        synchronized(chatSocket.session){
                            chatSocket.session.getBasicRemote().sendText(message);
                        }
                    }catch (Exception e){
                        e.printStackTrace();
                    }
                }

                String textMessage = jsonObject.getString("content");
                String trim = textMessage.trim();
                if(StringUtils.isNotEmpty(trim)){
                    //String messageType = jsonObject.getString("messageType");

            /*if("1".equals(messageType)){
                if(!SenInfoCheckUtil.contentFilter(textMessage)){
                    textMessage="内容违规";
                }
            }else if("2".equals(messageType)){
                if(!SenInfoCheckUtil.imgFilter(SenInfoCheckUtil.createFileItem(textMessage,null))){
                    textMessage="图片违规";
                    messageType="1";
                }
            }*/
                    String width = jsonObject.getString("width");
                    String height = jsonObject.getString("height");
                    String voiceLength = jsonObject.getString("voiceLength");
                    String userId = jsonObject.getString("userId");
                    String chatConversationId = jsonObject.getString("chatConversationId");

                    ChatConversation chatConversation = chatConversationService.getById(chatConversationId);
                    Long byUserId=chatConversation.getUserId();
                    if(userId.equals(String.valueOf(byUserId))){
                        byUserId=chatConversation.getFocusedUserId();
                    }
                    boolean flag=true;
                    Blacklist blacklist = blacklistService.selectBlacklistByUserId(byUserId, Long.parseLong(userId));
                    if(blacklist!=null){
                        messageType="10";
                        textMessage="您将对方拉黑，无法发起聊天！";
                        jsonObject.put("messageType",messageType);
                        jsonObject.put("content",textMessage);
                        flag=false;
                    }
                    blacklist = blacklistService.selectBlacklistByUserId(Long.parseLong(userId), byUserId);
                    if(blacklist!=null){
                        messageType="10";
                        textMessage="对方将您拉黑，无法发起聊天！";
                        jsonObject.put("messageType",messageType);
                        jsonObject.put("content",textMessage);
                        flag=false;
                    }
                    chatContentService.updateChatContentStatusByUserIdAndChatId(Long.parseLong(this.userId), Long.parseLong(chatConversationId));
                    if(flag){
                        if(chatConversation.getIsDelete()!=null && chatConversation.getIsDelete()==1){
                            chatConversationService.update(null, Wrappers.<ChatConversation>lambdaUpdate()
                                    .set(ChatConversation::getIsDelete, null)
                                    .eq(ChatConversation::getChatConversationId, chatConversation.getChatConversationId()));
                        }

                        //将聊天记录保存包数据库中
                        ChatContent wxChatContent=new ChatContent();
                        wxChatContent.setChatConversationId(Long.parseLong(chatConversationId));
                        wxChatContent.setUserId(Long.parseLong(this.userId));
                        wxChatContent.setWidth(width);
                        wxChatContent.setHeight(height);
                        wxChatContent.setVoiceLength(voiceLength);
                        wxChatContent.setContent(textMessage);
                        wxChatContent.setMessageType(messageType);
                        wxChatContent.setCreateTime(sdf.format(new Date()));
                        //判断对方是否在线
                        AppChatSocket chatSocket = clients.get(userId);
                        if (chatSocket!=null) {
                            wxChatContent.setStatus(1);

                        }else{
                            wxChatContent.setStatus(0);
                        }
                        chatContentService.save(wxChatContent);
                        UserEntity userEntity = userService.selectUserById(Long.parseLong(userId));
                        if(userEntity!=null && StringUtils.isNotBlank(userEntity.getClientid())){
                            UserEntity user = userService.selectUserById(Long.parseLong(this.userId));
                            if("2".equals(messageType)){
                                textMessage="[图片]";
                            }else if("3".equals(messageType)){
                                textMessage="[语音]";
                            }else if("7".equals(messageType)){
                                JSONObject jsonObject1 = JSONObject.parseObject(textMessage);
                                String giftName = jsonObject1.getString("giftName");
                                textMessage="["+giftName+"]";
                            }
                            userService.pushToSingle("新消息提醒",user.getUserName()+":"+textMessage,userEntity.getClientid());
                        }
                        if (chatSocket!=null) {
                            chatSocket.session.getAsyncRemote().sendText(message);
                        }
                        if("7".equals(messageType)){
                            AppChatSocket myChatSocket = clients.get(this.userId);
                            if (myChatSocket!=null) {
                                myChatSocket.session.getAsyncRemote().sendText(message);
                            }
                        }
                    }else{
                        AppChatSocket chatSocket = clients.get(this.userId);
                        if (chatSocket!=null) {
                            chatSocket.session.getAsyncRemote().sendText(jsonObject.toJSONString());
                        }
                    }
                }
            }

        }
        catch (Exception e){
            log.error("发生了错误了"+e.getMessage(),e);
        }

    }


    public void sendMessageTo(String message, String ToUserName) throws IOException {
        for (AppChatSocket item : clients.values()) {
            if (item.userId.equals(ToUserName) ) {
                item.session.getAsyncRemote().sendText(message);
                System.err.println(this.userId+"发送成功："+ToUserName);
                break;
            }
        }
    }

    public void sendMessageAll(String message,String FromUserName) throws IOException {
        for (AppChatSocket item : clients.values()) {
            item.session.getAsyncRemote().sendText(message);
        }
    }

    public static synchronized int getOnlineCount() {
        return onlineNumber;
    }

}
