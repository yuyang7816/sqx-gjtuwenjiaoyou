package com.sqx.modules.chat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.common.utils.DateUtils;
import com.sqx.common.utils.PageUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.entity.Blacklist;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.service.BlacklistService;
import com.sqx.modules.app.service.UserMoneyDetailsService;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.chat.dao.ChatConversationDao;
import com.sqx.modules.chat.entity.ChatContent;
import com.sqx.modules.chat.entity.ChatConversation;
import com.sqx.modules.chat.service.ChatContentService;
import com.sqx.modules.chat.service.ChatConversationService;
import com.sqx.modules.coin.entity.UserCoinBalance;
import com.sqx.modules.coin.service.UserCoinBalanceService;
import com.sqx.modules.common.service.CommonInfoService;
import com.sqx.modules.configI18n.service.impl.ConfigI18nCacheService;
import com.sqx.modules.user.entity.UserIssue;
import com.sqx.modules.user.service.UserIssueService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.locks.ReentrantReadWriteLock;


@Service
public class ChatConversationServiceImpl extends ServiceImpl<ChatConversationDao, ChatConversation> implements ChatConversationService {

    private ReentrantReadWriteLock reentrantReadWriteLock=new ReentrantReadWriteLock();
    @Autowired
    private UserService userService;
    @Autowired
    private ChatContentService chatContentService;
    @Autowired
    private BlacklistService blacklistService;
    @Autowired
    private CommonInfoService commonInfoService;
    @Autowired
    private UserIssueService userIssueService;
    @Autowired
    private UserCoinBalanceService userCoinBalanceService;
    @Autowired
    private UserMoneyDetailsService userMoneyDetailsService;
    @Autowired
    private ConfigI18nCacheService configI18nCacheService;


    @Override
    public PageUtils selectChatConversationPage(Integer page, Integer limit, Long userId,String nickName,String content,Integer isDelete,Integer videoStatus){
        return new PageUtils(baseMapper.selectChatConversationPage(new Page<>(page,limit),userId,nickName,content,isDelete,videoStatus));
    }


    @Override
    public int insertChatConversation(ChatConversation chatConversation) {
        return baseMapper.insertChatConversation(chatConversation);
    }

    @Override
    public ChatConversation selectChatConversation(Long userId,Long focusedUserId){
        ChatConversation chatConversation = baseMapper.selectOne(new QueryWrapper<ChatConversation>()
                .eq("user_id", userId).eq("focused_user_id", focusedUserId).isNull("is_delete"));
        if(chatConversation!=null){
            return chatConversation;
        }
        return baseMapper.selectOne(new QueryWrapper<ChatConversation>().eq("focused_user_id", userId).eq("user_id", focusedUserId).isNull("is_delete"));
    }


    @Override
    public Result insertChatConversations(Long userId,ChatConversation chatConversation){
        reentrantReadWriteLock.writeLock().lock();
        try{
            Long byUserId;
            if(chatConversation.getUserId().equals(userId)){
                byUserId=chatConversation.getFocusedUserId();
            }else{
                byUserId=chatConversation.getUserId();
            }
            Blacklist blacklist = blacklistService.selectBlacklistByUserId(userId, byUserId);
            if(blacklist!=null){
                //return Result.error("对方被您拉黑，请解除后发起聊天！");
                return Result.error("10149");
            }
            blacklist = blacklistService.selectBlacklistByUserId(byUserId, userId);
            if(blacklist!=null){
                //return Result.error("对方将您拉黑，无法发起聊天！");
                return Result.error("10150");
            }
            ChatConversation chatConversation1 = selectChatConversation(chatConversation.getUserId(), chatConversation.getFocusedUserId());
            if(chatConversation1==null) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                String format = sdf.format(new Date());
                chatConversation.setCreateTime(format);
                chatConversation.setUpdateTime(format);
                chatConversation.setIsLock(0);
                baseMapper.insertChatConversation(chatConversation);
                UserEntity byId = userService.getById(chatConversation.getFocusedUserId());
                if (byId != null && StringUtils.isNotEmpty(byId.getMsg())) {
                    ChatContent chatContent = new ChatContent();
                    chatContent.setStatus(1);
                    chatContent.setContent(byId.getMsg());
                    chatContent.setCreateTime(format);
                    chatContent.setMessageType("1");
                    chatContent.setUserId(byId.getUserId());
                    chatContent.setChatConversationId(chatConversation.getChatConversationId());
                    chatContentService.save(chatContent);
                }
                return Result.success().put("data", chatConversation);
            }
            return Result.success().put("data",chatConversation1);
        }catch (Exception e){
            e.printStackTrace();
            log.error("发起聊天出错"+e.getMessage(),e);
        }finally {
            reentrantReadWriteLock.writeLock().unlock();
        }
        //return Result.error("系统繁忙，请稍后再试");
        return Result.error("10057");
    }

    @Override
    public Result insertChatConversationByChatVideo(Long userId,ChatConversation chatConversation,String messageType){
        reentrantReadWriteLock.writeLock().lock();
        try{
            Long byUserId;
            if(chatConversation.getUserId().equals(userId)){
                byUserId=chatConversation.getFocusedUserId();
            }else{
                byUserId=chatConversation.getUserId();
            }
            Blacklist blacklist = blacklistService.selectBlacklistByUserId(userId, byUserId);
            if(blacklist!=null){
                //return Result.error("对方被您拉黑，请解除后发起聊天！");
                return Result.error("10149");
            }
            blacklist = blacklistService.selectBlacklistByUserId(byUserId, userId);
            if(blacklist!=null){
                //return Result.error("对方将您拉黑，无法发起聊天！");
                return Result.error("10150");
            }
            UserIssue userIssue = userIssueService.selectUserIssueDetailsByUserId(byUserId);
            // 4视频通话 5语音通话
            BigDecimal price=BigDecimal.ZERO;
            if("5".equals(messageType)){
                price = userIssue.getVideoChatPrice();
            }else{
                price = userIssue.getVoiceChatPrice();
            }
            UserCoinBalance userCoinBalance = userCoinBalanceService.queryByUserId(userId);
            if(userCoinBalance.getCoinBalance().doubleValue()<price.doubleValue()){
                //return Result.error("金币不足！");
                return Result.error("10151");
            }

            ChatContent chatContent1 = chatContentService.selectUserChatVideo(userId);
            if(chatContent1!=null){
                //return Result.error("您正在通话中！");
                return Result.error("10152").put("data",chatContent1.getChatContentId());
            }
            chatContent1 = chatContentService.selectUserChatVideo(byUserId);
            if(chatContent1!=null){
                //return Result.error("对方正在通话中！");
                return Result.error("10153").put("data",chatContent1.getChatContentId());
            }


            //获取系统配置 开启聊天是否需要赠送礼物或者门票
            Long chatConversationId=null;
            ChatConversation chatConversation1 = selectChatConversation(chatConversation.getUserId(), chatConversation.getFocusedUserId());
            if(chatConversation1==null) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                String format = sdf.format(new Date());
                chatConversation.setCreateTime(format);
                chatConversation.setUpdateTime(format);
                chatConversation.setIsLock(0);
                baseMapper.insertChatConversation(chatConversation);
                chatConversationId=chatConversation.getChatConversationId();
            }else{
                chatConversationId=chatConversation1.getChatConversationId();
            }
            ChatContent chatContent = new ChatContent();
            chatContent.setVideoChatPrice(userIssue.getVideoChatPrice());
            chatContent.setVoiceChatPrice(userIssue.getVoiceChatPrice());
            chatContent.setStatus(1);
            chatContent.setCreateTime(DateUtils.format(new Date()));
            chatContent.setMessageType(messageType);
            chatContent.setVideoStatus(1);
            chatContent.setUserId(userId);
            chatContent.setByUserId(byUserId);
            chatContent.setChatConversationId(chatConversationId);
            chatContent.setPayMoney(BigDecimal.ZERO);
            chatContentService.save(chatContent);
            UserEntity userEntity = userService.selectUserById(byUserId);
            //推送消息
            String value = commonInfoService.findOne(1058).getValue();
            if("是".equals(value)){
                String title = configI18nCacheService.getConfigI18nValueFromCache("10154");
                String content = configI18nCacheService.getConfigI18nValueFromCache("10155");

                //userService.pushToSingle("来电通知","好友给您拨打了电话",userEntity.getClientid());
                userService.pushToSingle(title,content,userEntity.getClientid());
            }
            //推送短信
            value = commonInfoService.findOne(1059).getValue();
            if("是".equals(value)){
                userService.sendMsg(userEntity.getPhone(),"newPhone");
            }
            return Result.success().put("data",chatContent);
        }catch (Exception e){
            e.printStackTrace();
            log.error("发起聊天出错"+e.getMessage(),e);
        }finally {
            reentrantReadWriteLock.writeLock().unlock();
        }
        //return Result.error("系统繁忙，请稍后再试");
        return Result.error("10057");
    }



}