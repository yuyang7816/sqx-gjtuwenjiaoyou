package com.sqx.modules.chat.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.common.utils.DateUtils;
import com.sqx.common.utils.PageUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.entity.UserMoneyDetails;
import com.sqx.modules.app.service.UserMoneyDetailsService;
import com.sqx.modules.app.service.UserMoneyService;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.chat.dao.ChatContentDao;
import com.sqx.modules.chat.entity.ChatContent;
import com.sqx.modules.chat.entity.ChatConversation;
import com.sqx.modules.chat.service.ChatContentService;
import com.sqx.modules.chat.service.ChatConversationService;
import com.sqx.modules.coin.entity.UserCoinBalance;
import com.sqx.modules.coin.service.UserCoinBalanceService;
import com.sqx.modules.common.service.CommonInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;


@Service
public class ChatContentServiceImpl extends ServiceImpl<ChatContentDao, ChatContent> implements ChatContentService {

    @Autowired
    private CommonInfoService commonInfoService;
    @Autowired
    private UserCoinBalanceService userCoinBalanceService;
    @Autowired
    private UserMoneyDetailsService userMoneyDetailsService;
    @Autowired
    private ChatConversationService chatConversationService;
    @Autowired
    private UserService userService;
    @Autowired
    private UserMoneyService userMoneyService;


    @Override
    public PageUtils selectChatContentPage(Integer page, Integer limit, Long chatConversationId,String content,String userName,
                                           String phone,Integer isDelete,String startTime,String endTime) {
        return new PageUtils(baseMapper.selectChatContentPage(new Page<>(page,limit),chatConversationId,content,userName,phone,isDelete,startTime,endTime));
    }

    @Override
    public int updateChatContentStatusByUserIdAndChatId(Long userId,Long chatConversationId){
        return baseMapper.updateChatContentStatusByUserIdAndChatId(userId, chatConversationId);
    }

    @Override
    public int updateChatContentStatusByUserIdAndChatIds(Long chatConversationId){
        return baseMapper.updateChatContentStatusByUserIdAndChatIds(chatConversationId);
    }


    @Override
    public int selectChatCount(Long userId) {
        return baseMapper.selectChatCount(userId);
    }

    @Override
    public ChatContent selectUserChatVideo(Long userId){
        return baseMapper.selectUserChatVideo(userId);
    }

    @Override
    public Result updateChatContent(Long chatContentId,Integer videoStatus,String voiceLength,Integer minute){
        ChatContent chatContent = baseMapper.selectById(chatContentId);
        chatContent.setVideoStatus(videoStatus);
        chatContent.setVoiceLength(voiceLength);
        baseMapper.updateById(chatContent);
        /*if(videoStatus==5){
            BigDecimal price=BigDecimal.ZERO;
            if("5".equals(chatContent.getMessageType())){
                price = chatContent.getVideoChatPrice();
            }else{
                price = chatContent.getVoiceChatPrice();
            }
            int voiceLengthInt = Integer.parseInt(voiceLength);
            if(voiceLengthInt%60==0){
                minute=voiceLengthInt/60;
            }else{
                minute=voiceLengthInt/60;
                minute=minute+1;
            }
            price = price.multiply(BigDecimal.valueOf(minute));
            UserCoinBalance userCoinBalance = userCoinBalanceService.queryByUserId(chatContent.getUserId());
            userCoinBalance.setCoinBalance(userCoinBalance.getCoinBalance().subtract(price));
            userCoinBalanceService.updateById(userCoinBalance);
            UserMoneyDetails userMoneyDetails = new UserMoneyDetails();
            userMoneyDetails.setMoney(price);
            userMoneyDetails.setUserId(chatContent.getUserId());
            userMoneyDetails.setContent("扣除：" + price);
            if("5".equals(chatContent.getMessageType())){
                userMoneyDetails.setTitle("视频通话扣费");
            }else{
                userMoneyDetails.setTitle("语音通话扣费");
            }


            userMoneyDetails.setType(2);
            userMoneyDetails.setCreateTime(DateUtils.format(new Date()));
            userMoneyDetails.setFlag(2);
            userMoneyDetails.setClassify(2);

            if(chatContent.getPayMoney()==null){
                chatContent.setPayMoney(price);
            }else{
                chatContent.setPayMoney(chatContent.getPayMoney().add(price));
            }
            baseMapper.updateById(chatContent);
            ChatConversation chatConversation = chatConversationService.getById(chatContent.getChatConversationId());
            Long userId=chatConversation.getFocusedUserId();
            if(userId.equals(chatContent.getUserId())){
                userId=chatConversation.getUserId();
            }
            userMoneyDetails.setByUserId(userId);
            userMoneyDetailsService.save(userMoneyDetails);
            //给另外一个人收益
            UserEntity userEntity1 = userService.queryByUserId(userId);
            if (ObjectUtil.isNotNull(userEntity1)) {
                //价格--金币
                BigDecimal rate = userEntity1.getRate();
                String coinToRmb = commonInfoService.findOne(949).getValue();
                if (ObjectUtil.isNotNull(rate)) {
                    //用户所得
                    BigDecimal userHaveCoin = price.multiply(rate).setScale(2, BigDecimal.ROUND_HALF_UP);
                    //总金额减去用户所得金币 为一级、二级、城市代理分红总金额
                    //此处为金币 需要将其转换为RMB然后进行分成
                    //金币-RMB比例
                    BigDecimal bigDecimal = new BigDecimal(coinToRmb);
                    //金币除以比例为RMB
                    BigDecimal divideTotalMoney = price.multiply(bigDecimal);
                    //进行分销提成
                    userMoneyService.divideMoneyByRate(divideTotalMoney, chatContent.getUserId(), 7);
                    userHaveCoin = userHaveCoin.multiply(bigDecimal);
                    userMoneyService.updateMoney(1,userEntity1.getUserId(),userHaveCoin.doubleValue());
                    userMoneyDetails = new UserMoneyDetails();
                    userMoneyDetails.setUserId(userEntity1.getUserId());
                    userMoneyDetails.setByUserId(chatContent.getUserId());
                    if("5".equals(chatContent.getMessageType())){
                        userMoneyDetails.setTitle("视频通话收益");
                    }else{
                        userMoneyDetails.setTitle("语音通话收益");
                    }
                    userMoneyDetails.setContent("增加收益："+userHaveCoin);
                    userMoneyDetails.setType(1);
                    userMoneyDetails.setClassify(4);
                    userMoneyDetails.setMoney(userHaveCoin);
                    userMoneyDetails.setCreateTime(DateUtils.format(new Date()));
                    userMoneyDetails.setRelationId(userEntity1.getUserId());
                    userMoneyDetails.setFlag(1);
                    userMoneyDetailsService.save(userMoneyDetails);

                }
            }


        }*/
        return Result.success();
    }

    @Override
    public Result deductionCharges(Long chatContentId,Integer voiceLength){
        ChatContent chatContent = baseMapper.selectById(chatContentId);
        if(chatContent.getPriceCount()!=null){
            Integer minute=0;
            if(voiceLength%60==0){
                minute=voiceLength/60;
            }else{
                minute=voiceLength/60;
            }
            minute=minute+1;
            if(minute<=chatContent.getPriceCount()){
                log.error("重复调用扣费，已排除，秒数："+voiceLength);
                return Result.success();
            }
            chatContent.setPriceCount(minute);
        }else{
            chatContent.setPriceCount(1);
        }
        BigDecimal price=BigDecimal.ZERO;
        if("5".equals(chatContent.getMessageType())){
            price = chatContent.getVideoChatPrice();
        }else{
            price = chatContent.getVoiceChatPrice();
        }
        UserCoinBalance userCoinBalance = userCoinBalanceService.queryByUserId(chatContent.getUserId());
        if(userCoinBalance.getCoinBalance().doubleValue()<price.doubleValue()){
            //return Result.error("账户金币不足,连线即将结束！");
            return Result.error("10142");
        }
        userCoinBalance.setCoinBalance(userCoinBalance.getCoinBalance().subtract(price));
        userCoinBalanceService.updateById(userCoinBalance);
        UserMoneyDetails userMoneyDetails = new UserMoneyDetails();
        userMoneyDetails.setMoney(price);
        userMoneyDetails.setUserId(chatContent.getUserId());
        //userMoneyDetails.setContent("扣除：" + price);
        String title = "";
        if("5".equals(chatContent.getMessageType())){
            title = "10144";
            //userMoneyDetails.setTitle("视频通话扣费");
        }else{
            //userMoneyDetails.setTitle("语音通话扣费");
            title = "10145";
        }

        userMoneyDetails.setType(2);
        userMoneyDetails.setCreateTime(DateUtils.format(new Date()));
        userMoneyDetails.setFlag(2);
        userMoneyDetails.setClassify(2);

        if(chatContent.getPayMoney()==null){
            chatContent.setPayMoney(price);
        }else{
            chatContent.setPayMoney(chatContent.getPayMoney().add(price));
        }
        baseMapper.updateById(chatContent);
        ChatConversation chatConversation = chatConversationService.getById(chatContent.getChatConversationId());
        Long userId=chatConversation.getFocusedUserId();
        if(userId.equals(chatContent.getUserId())){
            userId=chatConversation.getUserId();
        }
        userMoneyDetails.setByUserId(userId);
        userMoneyDetailsService.saveTranslation(userMoneyDetails, title, new String[]{}, "10143", new String[]{String.valueOf(price)});
        //给另外一个人收益
        UserEntity userEntity1 = userService.queryByUserId(userId);
        if (ObjectUtil.isNotNull(userEntity1)) {
            //价格--金币
            BigDecimal rate = userEntity1.getRate();
            String coinToRmb = commonInfoService.findOne(949).getValue();
            if (ObjectUtil.isNotNull(rate)) {
                //用户所得
                BigDecimal userHaveCoin = price.multiply(rate).setScale(2, BigDecimal.ROUND_HALF_UP);
                //总金额减去用户所得金币 为一级、二级、城市代理分红总金额
                //此处为金币 需要将其转换为RMB然后进行分成
                //金币-RMB比例
                BigDecimal bigDecimal = new BigDecimal(coinToRmb);
                //金币除以比例为RMB
                BigDecimal divideTotalMoney = price.multiply(bigDecimal);
                //进行分销提成
                userMoneyService.divideMoneyByRate(divideTotalMoney, chatContent.getUserId(), 7);
                userHaveCoin = userHaveCoin.multiply(bigDecimal);
                userMoneyService.updateMoney(1,userEntity1.getUserId(),userHaveCoin.doubleValue());
                userMoneyDetails = new UserMoneyDetails();
                userMoneyDetails.setUserId(userEntity1.getUserId());
                userMoneyDetails.setByUserId(chatContent.getUserId());
                String titleCode = "";
                if("5".equals(chatContent.getMessageType())){
                    //userMoneyDetails.setTitle("视频通话收益");
                    titleCode = "10147";
                }else{
                    //userMoneyDetails.setTitle("语音通话收益");
                    titleCode = "10148";
                }
                //userMoneyDetails.setContent("增加收益："+userHaveCoin);
                userMoneyDetails.setType(1);
                userMoneyDetails.setClassify(4);
                userMoneyDetails.setMoney(userHaveCoin);
                userMoneyDetails.setCreateTime(DateUtils.format(new Date()));
                userMoneyDetails.setRelationId(userEntity1.getUserId());
                userMoneyDetails.setFlag(1);
                userMoneyDetailsService.saveTranslation(userMoneyDetails, titleCode, null, "10146", new String[]{String.valueOf(userHaveCoin)});

            }
        }
        return Result.success();
    }



}