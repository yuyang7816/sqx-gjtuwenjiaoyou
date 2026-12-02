package com.sqx.modules.gift.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.common.utils.DateUtils;
import com.sqx.common.utils.PageUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.entity.UserMoney;
import com.sqx.modules.app.entity.UserMoneyDetails;
import com.sqx.modules.app.entity.dto.DistributionInfoDTO;
import com.sqx.modules.app.service.UserMoneyDetailsService;
import com.sqx.modules.app.service.UserMoneyService;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.coin.entity.UserCoinBalance;
import com.sqx.modules.coin.service.UserCoinBalanceService;
import com.sqx.modules.common.service.CommonInfoService;
import com.sqx.modules.gift.dao.GiftUserDao;
import com.sqx.modules.gift.entity.Gift;
import com.sqx.modules.gift.entity.GiftUser;
import com.sqx.modules.gift.service.GiftService;
import com.sqx.modules.gift.service.GiftUserService;
import com.sqx.modules.message.entity.MessageInfo;
import com.sqx.modules.message.service.MessageService;
import com.sqx.modules.talk.dao.TalkRewardRepository;
import com.sqx.modules.talk.entity.TalkReward;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.locks.ReentrantReadWriteLock;

@Service
public class GiftUserServiceImpl extends ServiceImpl<GiftUserDao, GiftUser> implements GiftUserService {

    @Autowired
    private GiftService giftService;
    @Autowired
    private UserMoneyService userMoneyService;
    @Autowired
    private UserMoneyDetailsService userMoneyDetailsService;
    @Autowired
    private UserService userService;
    @Autowired
    private TalkRewardRepository talkRewardRepository;
    @Autowired
    private CommonInfoService commonInfoService;
    @Autowired
    private UserCoinBalanceService userCoinBalanceService;
    @Autowired
    private MessageService messageService;


    private ReentrantReadWriteLock reentrantReadWriteLock=new ReentrantReadWriteLock(true);

    @Override
    public Result selectGiftUser(Integer page, Integer limit, Long userId,Long sendUserId,String userName,String phone,String sendUserName,String sendPhone,String giftName){
        Page<GiftUser> pages=new Page<>(page,limit);

        IPage<GiftUser> giftUserIPage = baseMapper.selectGiftUserList(pages, userId, sendUserId, userName, phone, sendUserName, sendPhone, giftName);
        return Result.success().put("data",new PageUtils(giftUserIPage));
    }

    @Override
    public Result sendGift(GiftUser giftUser){
        reentrantReadWriteLock.writeLock().lock();
        try{
            Gift gift = giftService.getById(giftUser.getGiftId());
            //获取赠送用户的金币余额
            UserCoinBalance userCoinBalance = userCoinBalanceService.queryByUserId(giftUser.getSendUserId());
            if (ObjectUtil.isNull(userCoinBalance) || userCoinBalance.getCoinBalance().doubleValue() < gift.getGiftMoney().doubleValue()) {
                return Result.error("10010");
            }
            //根据接收礼物用户id查询用户信息
            UserEntity userEntity = userService.selectUserById(giftUser.getUserId());

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String time = sdf.format(new Date());
            //修改发送礼物用户金币余额
            BigDecimal sendUserCoin = userCoinBalance.getCoinBalance();
            BigDecimal subtract = sendUserCoin.subtract(gift.getGiftMoney());
            userCoinBalance.setCoinBalance(subtract);
            userCoinBalanceService.updateById(userCoinBalance);
            //新增用户金币余额变动记录
            UserMoneyDetails userMoneyDetails = new UserMoneyDetails();
            userMoneyDetails.setUserId(giftUser.getSendUserId());
            //userMoneyDetails.setTitle("[赠送礼物]" + gift.getGiftName());
            //userMoneyDetails.setContent("赠送用户：" + userEntity.getUserName() + "，" + gift.getGiftName() + " 礼物");
            userMoneyDetails.setType(2);
            //金币支出
            userMoneyDetails.setClassify(6);
            userMoneyDetails.setByUserId(giftUser.getUserId());
            userMoneyDetails.setMoney(gift.getGiftMoney());
            userMoneyDetails.setCreateTime(time);
            userMoneyDetails.setRelationId(gift.getGiftId());
            userMoneyDetails.setFlag(2);
            //userMoneyDetailsService.save(userMoneyDetails);
            userMoneyDetailsService.saveTranslation(userMoneyDetails, "10001", new String[]{gift.getGiftName()}, "10002", new String[]{userEntity.getUserName(), gift.getGiftName()});


            //接收礼物的用户id
            Long userId = giftUser.getUserId();
            BigDecimal userHaveCoin = null;
            DistributionInfoDTO platformHaveCoin = null;
            UserEntity userEntity1 = userService.queryByUserId(userId);
            if (ObjectUtil.isNotNull(userEntity1)) {
                //礼物价格--金币
                BigDecimal giftMoney = gift.getGiftMoney();
                BigDecimal rate = userEntity1.getConsortiaGiftRate();
                String coinToRmb = commonInfoService.findOne(949).getValue();
                if (ObjectUtil.isNotNull(rate)) {
                    //用户所得
                    userHaveCoin = giftMoney.multiply(rate).setScale(2, BigDecimal.ROUND_HALF_UP);
                    //总金额减去用户所得金币 为一级、二级、城市代理分红总金额
                    //此处为金币 需要将其转换为RMB然后进行分成
                    //金币-RMB比例
                    BigDecimal bigDecimal = new BigDecimal(coinToRmb);
                    //金币除以比例为RMB
                    BigDecimal divideTotalMoney = giftMoney.multiply(bigDecimal);
                    //进行分销提成
                    platformHaveCoin = userMoneyService.divideMoneyByRate(divideTotalMoney, giftUser.getSendUserId(), 6);
                    userHaveCoin = userHaveCoin.multiply(bigDecimal);

                }
            }
            UserMoney userMoney = userMoneyService.selectUserMoneyByUserId(userId);
//                UserCoinBalance userCoinBalance1 = userCoinBalanceService.queryByUserId(userId);
            if (ObjectUtil.isNull(userMoney)) {
                //如果接收用户的金币余额为空 则创建金币余额数据
                    /*UserCoinBalance userCoinBalance2 = new UserCoinBalance();
                    userCoinBalance2.setUserId(userId);
                    userCoinBalance2.setCoinBalance(userHaveCoin);
                    userCoinBalanceService.save(userCoinBalance2);*/
                UserMoney userMoney1 = new UserMoney();
                userMoney1.setMoney(userHaveCoin);
                userMoney1.setUserId(userId);
                userMoneyService.save(userMoney1);
/*                    String title="收到礼物增加金额";
                    String content="收到礼物增加金额"+userHaveCoin+"元";
                    userMoneyDetailsService.saveUserMoneyDetails(userId,title,content,userHaveCoin,null,1,4);*/
            } else {
                //金币余额数据不为空则 获取到原有的金币然后进行增加 修改
/*                    BigDecimal coinBalance = userCoinBalance1.getCoinBalance();
                    BigDecimal add = coinBalance.add(userHaveCoin);
                    userCoinBalance1.setCoinBalance(add);
                    userCoinBalanceService.updateById(userCoinBalance1);*/
                BigDecimal money = userMoney.getMoney();
                BigDecimal add = money.add(userHaveCoin);
                userMoney.setMoney(add);
                userMoneyService.updateById(userMoney);
/*                    String title="收到礼物增加金额";
                    String content="收到礼物增加金额"+userHaveCoin+"元";
                    userMoneyDetailsService.saveUserMoneyDetails(userId,title,content,userHaveCoin,null,1,4);*/
            }

            userEntity = userService.selectUserById(giftUser.getSendUserId());
            userMoneyDetails = new UserMoneyDetails();
            userMoneyDetails.setUserId(giftUser.getUserId());
            userMoneyDetails.setByUserId(giftUser.getSendUserId());
            //userMoneyDetails.setTitle("[收到礼物]" + gift.getGiftName());
            //userMoneyDetails.setContent("收到用户：" + userEntity.getUserName() + "，送来的 " + gift.getGiftName() + " 礼物");
            userMoneyDetails.setType(1);
            //金币收入
            userMoneyDetails.setClassify(4);
            userMoneyDetails.setMoney(userHaveCoin);
            userMoneyDetails.setCreateTime(time);
            userMoneyDetails.setRelationId(userEntity.getUserId());
            userMoneyDetails.setFlag(1);
            //userMoneyDetailsService.save(userMoneyDetails);
            userMoneyDetailsService.saveTranslation(userMoneyDetails, "10003", new String[]{gift.getGiftName()}, "10004", new String[]{userEntity.getUserName(), gift.getGiftName()});


            //String msgTitle="礼物通知";
            String msgTitle="10005";
            //String msgContent="收到用户：" + userEntity.getUserName() + "，送来的 " + gift.getGiftName() + " 礼物";
            String msgContent="10004";
            saveMassage(msgTitle,null, msgContent, new String[]{userEntity.getUserName(), gift.getGiftName()}, userEntity1,gift,giftUser.getSendUserId());


            giftUser.setGiftImg(gift.getGiftImg());
            giftUser.setGiftMoney(gift.getGiftMoney());
            giftUser.setGiftName(gift.getGiftName());
            giftUser.setCreateTime(time);
            giftUser.setUserMoney(userHaveCoin);
            if (ObjectUtil.isNotEmpty(platformHaveCoin)){
                giftUser.setFirstUserId(platformHaveCoin.getFirstUserId());
                giftUser.setFirstUserName(platformHaveCoin.getFirstUserName());
                giftUser.setFirstIncome(platformHaveCoin.getFirstIncom());
                giftUser.setSecondUserId(platformHaveCoin.getSecondUserId());
                giftUser.setSecondUserName(platformHaveCoin.getSecondUserName());
                giftUser.setSecondIncome(platformHaveCoin.getSecondIncom());
                giftUser.setPingMoney(platformHaveCoin.getPlatformIncom());
            }else {
                giftUser.setFirstIncome(BigDecimal.ZERO);
                giftUser.setSecondIncome(BigDecimal.ZERO);
                giftUser.setPingMoney(BigDecimal.ZERO);
            }

            //同步之前的礼物
            if (giftUser.getTalkId() != null) {
                TalkReward talkReward = new TalkReward();
                talkReward.setTalkId(giftUser.getTalkId());
                talkReward.setUserId(giftUser.getSendUserId());
                talkReward.setMoney(userHaveCoin);
                talkReward.setCreateTime(sdf.format(new Date()));
                talkRewardRepository.save(talkReward);
            }
            baseMapper.insert(giftUser);
            return Result.success();
        }catch (Exception e){
            e.printStackTrace();
            log.error("赠送礼物异常："+e.getMessage(),e);
        }finally {
            reentrantReadWriteLock.writeLock().unlock();
        }
        return Result.error("10006");
    }


    @Override
    public Result giftUnlockChar(JSONObject params) {
        //赠送礼物的用户
        Long sendUserId = params.getLong("sendUserId");
        //接收礼物的用户
        Long receiveUserId = params.getLong("receiveUserId");
        //礼物id
        Long giftId = params.getLong("giftId");
        //礼物数量
        Integer giftNum = params.getInteger("giftNum");
        //聊天id
        Long chatConversationId = params.getLong("chatConversationId");
        if (ObjectUtil.isEmpty(chatConversationId)){
            return Result.error("10007");
        }
        Gift gift = giftService.getById(giftId);
        if (ObjectUtil.isEmpty(gift)){
            return Result.error("10008");
        }else {
            BigDecimal giftMoney = gift.getGiftMoney();
            //计算礼物总共的金额
            BigDecimal multiply = giftMoney.multiply(BigDecimal.valueOf(giftNum));
            int i = multiply.compareTo(BigDecimal.valueOf(3));
            if (i < 0){
                return Result.error("10009");
            }else {
                //记录用户礼物流水 更改聊天室状态 解锁聊天
            }
        }
        return null;
    }


    @Override
    public Result giftRankingList(JSONObject params) {
        Result result = userMoneyDetailsService.giftRankingList(params);
        return result;
    }


    public void saveMassage(String title, String[] titleParam, String content, String[] contentParam, UserEntity userEntity,Gift gift,Long sendUserId){
        MessageInfo messageInfo = new MessageInfo();
        messageInfo.setUserName(userEntity.getUserName());
        messageInfo.setPhone(userEntity.getPhone());
        messageInfo.setUserId(String.valueOf(userEntity.getUserId()));
        //messageInfo.setTitle(title);
        //messageInfo.setContent(content);
        messageInfo.setCreateAt(DateUtils.format(new Date()));
        messageInfo.setImage(gift.getGiftImg());
        messageInfo.setState("7");
        messageInfo.setIsSee("0");
        messageInfo.setByUserId(String.valueOf(sendUserId));
        messageService.saveTranslation(messageInfo, title, titleParam, content, contentParam);
    }

    @Override
    public Result selectConsumptionList(Integer page, Integer limit,Integer type,String userName,String phone){
        Page<Map<String,Object>> pages=new Page<>(page,limit);
        IPage<Map<String,Object>> giftUserIPage = baseMapper.selectConsumptionList(pages,type,userName,phone);
        return Result.success().put("data",new PageUtils(giftUserIPage));
    }

    @Override
    public Result selectIncomeList(Integer page, Integer limit,Integer type,String userName,String phone){
        Page<Map<String,Object>> pages=new Page<>(page,limit);
        IPage<Map<String,Object>> giftUserIPage = baseMapper.selectIncomeList(pages,type,userName,phone);
        return Result.success().put("data",new PageUtils(giftUserIPage));
    }

    @Override
    public Result selectGiftUserListByTalkId(Integer page, Integer limit,Long talkId){
        Page<Map<String,Object>> pages=new Page<>(page,limit);
        IPage<Map<String,Object>> giftUserIPage = baseMapper.selectGiftUserListByTalkId(pages,talkId);
        return Result.success().put("data",new PageUtils(giftUserIPage));
    }
}
