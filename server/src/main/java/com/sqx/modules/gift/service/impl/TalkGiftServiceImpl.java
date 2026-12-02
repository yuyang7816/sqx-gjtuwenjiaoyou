package com.sqx.modules.gift.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sqx.common.utils.DateUtils;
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
import com.sqx.modules.gift.dao.TalkGiftDao;
import com.sqx.modules.gift.entity.Gift;
import com.sqx.modules.gift.entity.GiftUser;
import com.sqx.modules.gift.entity.TalkGift;
import com.sqx.modules.gift.entity.vo.TalkDataVO;
import com.sqx.modules.gift.service.GiftService;
import com.sqx.modules.gift.service.GiftUserService;
import com.sqx.modules.gift.service.TalkGiftService;
import com.sqx.modules.message.entity.MessageInfo;
import com.sqx.modules.message.service.MessageService;
import com.sqx.modules.talk.entity.Talk;
import com.sqx.modules.talk.service.TalkService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * (TalkGift)表服务实现类
 *
 * @author makejava
 * @since 2024-04-10 15:18:59
 */
@Service("talkGiftService")
public class TalkGiftServiceImpl extends ServiceImpl<TalkGiftDao, TalkGift> implements TalkGiftService {
    @Resource
    private TalkGiftDao talkGiftDao;
    @Resource
    private UserService userService;
    @Resource
    private UserMoneyService userMoneyService;
    @Resource
    private UserMoneyDetailsService userMoneyDetailsService;
    @Resource
    private CommonInfoService commonInfoService;
    @Resource
    private UserCoinBalanceService userCoinBalanceService;
    @Resource
    private TalkService talkService;
    @Resource
    private GiftService giftService;
    @Resource
    private GiftUserService giftUserService;
    @Resource
    private MessageService messageService;

    /**
     * 新增数据
     *
     * @param talkGift 实例对象
     * @return 实例对象
     */
    @Transactional
    @Override
    public Result insert(TalkGift talkGift) {
        Integer talkId = talkGift.getTalkId();
        if (ObjectUtil.isNull(talkId)){
            return Result.error("10058");
        }
        Integer giftId = talkGift.getGiftId();
        if (ObjectUtil.isNull(giftId)){
            return Result.error("10059");
        }
        Gift giftInfo = giftService.getById(giftId);
        if (ObjectUtil.isNull(giftInfo)){
            return Result.error("10060");
        }
        //礼物金币
        BigDecimal giftMoney = giftInfo.getGiftMoney();
        Long sendUserId = talkGift.getSendUserId();
        //查询赠送礼物的用户金币余额
        UserCoinBalance userCoinBalance = userCoinBalanceService.queryByUserId(sendUserId);
        if(ObjectUtil.isNull(userCoinBalance) || userCoinBalance.getCoinBalance().doubleValue()<giftInfo.getGiftMoney().doubleValue()){
            return Result.error("10061");
        }
        //查询赠送礼物的用户信息
        UserEntity sendUserEntity = userService.queryByUserId(sendUserId);
        //扣减赠送用户的金币
        //获取到赠送用户已有的金币
        BigDecimal sendUserHavedCoin = userCoinBalance.getCoinBalance();
        //减去礼物的金币
        BigDecimal subtract = sendUserHavedCoin.subtract(giftMoney);
        userCoinBalance.setCoinBalance(subtract);
        userCoinBalanceService.updateById(userCoinBalance);

        //新建赠送拥有金额动账记录
        UserMoneyDetails userMoneyDetails=new UserMoneyDetails();
        userMoneyDetails.setUserId(talkGift.getSendUserId());
        userMoneyDetails.setByUserId(talkGift.getUserId());
        //userMoneyDetails.setTitle("[赠送礼物]"+giftInfo.getGiftName());
        //userMoneyDetails.setContent("赠送用户："+sendUserEntity.getUserName()+"，"+giftInfo.getGiftName()+" 礼物");
        userMoneyDetails.setType(2);
        //金币支出6
        userMoneyDetails.setClassify(6);
        userMoneyDetails.setMoney(giftInfo.getGiftMoney());
        userMoneyDetails.setCreateTime(DateUtils.format(new Date()));
        userMoneyDetails.setRelationId(giftInfo.getGiftId());
        userMoneyDetails.setFlag(2);
        userMoneyDetailsService.saveTranslation(userMoneyDetails, "10062", new String[]{giftInfo.getGiftName()}, "10063", new String[]{sendUserEntity.getUserName(), giftInfo.getGiftName()});

        Long userId = talkGift.getUserId();
        BigDecimal userMoney = null;
        DistributionInfoDTO platformMoney = null;
        BigDecimal rate = null;
        //金币-RMB转换比例
        String coinToRmb = commonInfoService.findOne(949).getValue();
        UserEntity receiveUserEntity = userService.queryByUserId(userId);
        if (ObjectUtil.isNotNull(receiveUserEntity)){
            //查询用户平台抽成费率
            rate = receiveUserEntity.getConsortiaGiftRate();
            if (ObjectUtil.isNotNull(rate)){

                //用户所得金币数量
                userMoney = giftMoney.multiply(rate).setScale(2, BigDecimal.ROUND_HALF_UP);
                //总金额减去用户所得金币 为一级、二级、城市代理分红总金额
                //此处为金币 需要将其转换为RMB然后进行分成
                //金币-RMB比例
                BigDecimal bigDecimal = new BigDecimal(coinToRmb);
                //金币除以比例为RMB 一级 二级 城市代理 平台 分销的总金额--divideTotalMoney
                BigDecimal divideTotalMoney = giftMoney.multiply(bigDecimal);
                //进行分销提成
                platformMoney = userMoneyService.divideMoneyByRate(divideTotalMoney, talkGift.getSendUserId(), 6);
                userMoney = userMoney.multiply(bigDecimal);
            }
        }
        UserMoney userMoneys = userMoneyService.selectUserMoneyByUserId(userId);
//                UserCoinBalance userCoinBalance1 = userCoinBalanceService.queryByUserId(userId);
        if (ObjectUtil.isNull(userMoneys)) {
            //如果接收用户的金币余额为空 则创建金币余额数据
                    /*UserCoinBalance userCoinBalance2 = new UserCoinBalance();
                    userCoinBalance2.setUserId(userId);
                    userCoinBalance2.setCoinBalance(userHaveCoin);
                    userCoinBalanceService.save(userCoinBalance2);*/
            UserMoney userMoney1 = new UserMoney();
            userMoney1.setMoney(userMoney);
            userMoney1.setUserId(userId);
            userMoneyService.save(userMoney1);
//                String title="收到礼物增加金额";
//                String content="收到礼物增加金额"+userMoney+"元";
//                userMoneyDetailsService.saveUserMoneyDetails(userId,title,content,userMoney,null,1,4);
        } else {
            //金币余额数据不为空则 获取到原有的金币然后进行增加 修改
/*                    BigDecimal coinBalance = userCoinBalance1.getCoinBalance();
                    BigDecimal add = coinBalance.add(userHaveCoin);
                    userCoinBalance1.setCoinBalance(add);
                    userCoinBalanceService.updateById(userCoinBalance1);*/
            BigDecimal money = userMoneys.getMoney();
            BigDecimal add = money.add(userMoney);
            userMoneys.setMoney(add);
            userMoneyService.updateById(userMoneys);
//                String title="收到礼物增加金额";
//                String content="收到礼物增加金额"+userMoney+"元";
//                userMoneyDetailsService.saveUserMoneyDetails(userId,title,content,userMoney,null,1,4);
        }


        UserMoneyDetails receiveUserDetails = new UserMoneyDetails();
        receiveUserDetails.setUserId(talkGift.getUserId());
        receiveUserDetails.setByUserId(talkGift.getSendUserId());
        //receiveUserDetails.setTitle("[收到礼物]"+giftInfo.getGiftName());
        //receiveUserDetails.setContent("收到用户："+sendUserEntity.getUserName()+"，送来的 "+giftInfo.getGiftName()+" 礼物");
        receiveUserDetails.setType(1);
        receiveUserDetails.setClassify(4);
        receiveUserDetails.setMoney(userMoney);
        receiveUserDetails.setCreateTime(DateUtils.format(new Date()));
        receiveUserDetails.setRelationId(talkGift.getSendUserId());
        receiveUserDetails.setFlag(1);
        userMoneyDetailsService.saveTranslation(receiveUserDetails, "10064", new String[]{giftInfo.getGiftName()}, "10065", new String[]{sendUserEntity.getUserName(), giftInfo.getGiftName()});


        //String msgTitle="礼物通知";
        String msgTitle="10005";
        //String msgContent="收到用户："+sendUserEntity.getUserName()+"，送来的 "+giftInfo.getGiftName()+" 礼物";
        String msgContent="10065";
        saveMassage(msgTitle, null, msgContent, new String[]{sendUserEntity.getUserName(), giftInfo.getGiftName()}, receiveUserEntity,giftInfo,sendUserId);
        //保存动态礼物信息
        talkGift.setGiftName(giftInfo.getGiftName());
        talkGift.setGiftImg(giftInfo.getGiftImg());
        talkGift.setGiftMoney(giftInfo.getGiftMoney());
        talkGift.setCreateTime(LocalDateTime.now());
        talkGift.setUserMoney(userMoney);
        talkGift.setPropRate(rate);
        talkGift.setPopularValue(giftInfo.getPopularValue());

        GiftUser giftUser = new GiftUser();
        giftUser.setTalkId(talkId.longValue());
        giftUser.setUserId(talkGift.getUserId());
        giftUser.setSendUserId(sendUserId);
        giftUser.setGiftId(Long.valueOf(giftId));
        giftUser.setGiftName(giftInfo.getGiftName());
        giftUser.setGiftMoney(giftInfo.getGiftMoney());
        giftUser.setUserName(receiveUserEntity.getUserName());
        giftUser.setSendUserName(sendUserEntity.getUserName());
        giftUser.setSendPhone(sendUserEntity.getPhone());
        giftUser.setGiftImg(giftInfo.getGiftImg());
        giftUser.setGiftNum(talkGift.getGiftNum());
        giftUser.setPhone(receiveUserEntity.getPhone());
        if (ObjectUtil.isNotEmpty(platformMoney)){
            giftUser.setFirstUserId(platformMoney.getFirstUserId());
            giftUser.setFirstUserName(platformMoney.getFirstUserName());
            giftUser.setFirstIncome(platformMoney.getFirstIncom());
            giftUser.setSecondUserId(platformMoney.getSecondUserId());
            giftUser.setSecondUserName(platformMoney.getSecondUserName());
            giftUser.setSecondIncome(platformMoney.getSecondIncom());
            giftUser.setPingMoney(platformMoney.getPlatformIncom());
            talkGift.setPlatformMoney(platformMoney.getPlatformIncom());
        }else {
            giftUser.setFirstIncome(BigDecimal.ZERO);
            giftUser.setSecondIncome(BigDecimal.ZERO);
            giftUser.setPingMoney(BigDecimal.ZERO);
            talkGift.setPlatformMoney(BigDecimal.ZERO);
        }
        giftUser.setCreateTime(DateUtils.format(new Date()));
        giftUser.setUserMoney(userMoney);
        this.talkGiftDao.insert(talkGift);
        giftUserService.save(giftUser);
        Integer popularValue = giftInfo.getPopularValue();
        if (ObjectUtil.isNull(popularValue)){
            popularValue=0;
        }
        //修改动态人气值
        changeTalkPopular(talkId,popularValue);
        return Result.success();
    }

    //修改动态人气值
    public void changeTalkPopular(Integer talkId,Integer giftPopularValue){
        Talk talk = talkService.selectById(Long.valueOf(talkId));
        if (ObjectUtil.isNotNull(talk)){
            Integer popularValue = talk.getPopularValue();
            if (ObjectUtil.isNotNull(popularValue)){
                int totalPopular = popularValue + giftPopularValue;
                talk.setPopularValue(totalPopular);
            }else {
                talk.setPopularValue(giftPopularValue);
            }
            talkService.updateTalk(talk);
        }
    }


    /**
     * 通过主键删除数据
     *
     * @param id 主键
     * @return 是否成功
     */
    @Override
    public boolean deleteById(Integer id) {
        return this.talkGiftDao.deleteById(id) > 0;
    }

    @Override
    public Result queryTalkGiftById(JSONObject params) {
        Integer pageNum = params.getInteger("pageNum");
        Integer pageSize = params.getInteger("pageSize");
        Integer talkId = params.getInteger("talkId");
        PageHelper.startPage(pageNum,pageSize);
        List<Map<String, Object>> maps = talkGiftDao.queryByTalkInd(talkId);
        PageInfo<Map<String, Object>> mapPageInfo = new PageInfo<>(maps);
        return Result.success().put("data",mapPageInfo);
    }

    @Override
    public Result queryTalkGiftDetails(JSONObject params) {
        Integer talkId = params.getInteger("talkId");
        Integer pageNum = params.getInteger("pageNum");
        Integer pageSize = params.getInteger("pageSize");
        if (ObjectUtil.isEmpty(pageNum)){
            return Result.error("10024");
        }
        if (ObjectUtil.isEmpty(pageSize)){
            return Result.error("10025");
        }
        PageHelper.startPage(pageNum,pageSize);
        List<Map<String, Object>> maps = talkGiftDao.queryByTalkInd(talkId);
        PageInfo<Map<String, Object>> mapPageInfo = new PageInfo<>(maps);
        return Result.success().put("data",mapPageInfo);
    }


    @Override
    public Result queryTalkGiftList(JSONObject params) {
        Integer pageNum = params.getInteger("pageNum");
        Integer pageSize = params.getInteger("pageSize");
        Integer talkId = params.getInteger("talkId");
        if (ObjectUtil.isEmpty(pageNum)){
            return Result.error("10024");
        }
        if (ObjectUtil.isEmpty(pageSize)){
            return Result.error("10025");
        }
        if (ObjectUtil.isEmpty(talkId)){
            return Result.error("10066");
        }
        PageHelper.startPage(pageNum,pageSize);
        List<Map<String, Object>> maps = talkGiftDao.queryTalkGiftDetails(talkId,params.getString("sendUserName"),params.getInteger("popularValue"),
                params.getString("giftName"),params.getInteger("sort"));
        PageInfo<Map<String, Object>> mapPageInfo = new PageInfo<>(maps);
        TalkDataVO talkDataVO = talkGiftDao.queryTotalData(talkId);
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("pageInfo",mapPageInfo);
        resultMap.put("talkData",talkDataVO);
        return Result.success().put("data",resultMap);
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
}
