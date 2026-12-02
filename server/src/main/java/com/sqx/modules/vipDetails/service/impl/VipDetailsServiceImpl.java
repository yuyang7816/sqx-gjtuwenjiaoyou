package com.sqx.modules.vipDetails.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.common.utils.DateUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.dao.UserCertificationDao;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.service.UserMoneyDetailsService;
import com.sqx.modules.app.service.UserMoneyService;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.common.service.CommonInfoService;
import com.sqx.modules.message.entity.MessageInfo;
import com.sqx.modules.message.service.MessageService;
import com.sqx.modules.pay.controller.app.AliPayController;
import com.sqx.modules.pay.service.WxService;
import com.sqx.modules.vipDetails.dao.VipDetailsDao;
import com.sqx.modules.vipDetails.entity.VipDetails;
import com.sqx.modules.vipDetails.service.IVipDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * vip配置 服务实现类
 *
 * @author wuChang
 * @since 2023-09-14
 */
@Service
public class VipDetailsServiceImpl extends ServiceImpl<VipDetailsDao, VipDetails> implements IVipDetailsService {
    @Autowired
    private MessageService messageService;
    @Autowired
    private UserService userService;
    @Autowired
    private UserMoneyDetailsService moneyDetailsService;
    @Autowired
    private UserMoneyService userMoneyService;
    @Autowired
    private WxService wxService;
    @Autowired
    private AliPayController aliPayController;
    @Autowired
    private CommonInfoService commonInfoService;
    @Autowired
    private UserCertificationDao userCertificationDao;

    @Override
    public Result saveVipDetails(VipDetails vipDetails) {
        if (vipDetails.getId() != null) {
            return Result.upStatus(baseMapper.updateById(vipDetails));
        } else {
            return Result.upStatus(baseMapper.insert(vipDetails));
        }
    }

    @Override
    public IPage<VipDetails> getVipDetailsList(Integer page, Integer limit, VipDetails vipDetails) {
        Page<VipDetails> pages;
        if (page != null && limit != null) {
            pages = new Page<>(page, limit);
        } else {
            pages = new Page<>();
            pages.setSize(-1);
        }
        return baseMapper.selectPage(pages, new QueryWrapper<>(vipDetails).orderByAsc("sort"));
    }

    @Override
    public Result deleteVipDetails(Long id) {

        return Result.upStatus(baseMapper.deleteById(id));
    }

    @Override
    public Result giveUserVip(Long userId, Integer num) {
        UserEntity userEntity = userService.getById(userId);
        if (userEntity.getVipEndTime() != null) {
            if (LocalDateTime.now().isAfter(userEntity.getVipEndTime())) {
                userEntity.setVipEndTime(LocalDateTime.now().plusDays(num));
            } else {
                userEntity.setVipEndTime(userEntity.getVipEndTime().plusDays(num));
            }
        } else {
            userEntity.setVipEndTime(LocalDateTime.now().plusDays(num));
        }
        userEntity.setIsVip(1);
        userService.updateById(userEntity);
        MessageInfo messageInfo = new MessageInfo();
        messageInfo.setUserId(userId.toString());
        //messageInfo.setTitle("赠送会员");
        //messageInfo.setContent("系统赠送您会员" + "共" + num + "天");
        messageInfo.setUserName(userEntity.getUserName());
        messageInfo.setUserId(String.valueOf(userEntity.getUserId()));
        messageInfo.setCreateAt(DateUtils.format(new Date(), DateUtils.DATE_TIME_PATTERN));
        messageInfo.setIsSee("0");
        messageService.saveTranslation(messageInfo, "10214", null, "10215", new String[]{String.valueOf(num)});
        return Result.success();

    }


    /**
     * @param userId   用户id
     * @param vipId    会员id
     * @param classify 支付类型
     */
    @Override
    public Result vipCallback(Long userId, Long vipId, Integer classify) {
        VipDetails vipDetails = baseMapper.selectById(vipId);
        UserEntity userEntity = userService.getById(userId);
        userEntity.setIsVip(1);
        if (userEntity.getVipEndTime() != null) {
            if (LocalDateTime.now().isAfter(userEntity.getVipEndTime())) {
                userEntity.setVipEndTime(LocalDateTime.now().plusMonths(vipDetails.getVipMonthCount()));
            } else {
                userEntity.setVipEndTime(userEntity.getVipEndTime().plusMonths(vipDetails.getVipMonthCount()));
            }
        } else {
            userEntity.setVipEndTime(LocalDateTime.now().plusMonths(vipDetails.getVipMonthCount()));
        }
        userService.updateById(userEntity);
        /*String title;
        if (classify == 1 || classify == 2 || classify == 3) {
            //微信
            title = "微信";
        } else {
            //支付宝
            title = "支付宝";
        }*/
        /*UserMoneyDetails moneyDetails = new UserMoneyDetails();
        moneyDetails.setTitle(title + "购买会员《" + vipDetails.getVipName() + "》");
        moneyDetails.setMoney(vipDetails.getMoney());
        moneyDetails.setUserId(userId);
        //业务类型 购买会员
        moneyDetails.setType(2);
        moneyDetails.setFlag(2);
        moneyDetails.setState(2);
        //支付类型
        moneyDetails.setClassify(1);
        moneyDetails.setContent(title + "购买会员《" + vipDetails.getVipName() + "》花费:" + vipDetails.getMoney() + "元");
        moneyDetails.setCreateTime(DateUtils.format(new Date()));*/

        userMoneyService.rateParentUserMoney(vipDetails.getMoney(), userId, 1);
        return  Result.success();
    }



    @Override
    public Result userBuyVip(Long userId, Long id, Integer classify, HttpServletRequest request) throws Exception {

        VipDetails vipDetails = baseMapper.selectById(id);
        if (vipDetails == null) {
            //return Result.error("当前会员类型不存在!");
            return Result.error("10212");
        }
        if (classify == 1 || classify == 2 || classify == 3) {
            //微信
            return wxService.buyVip(userId, vipDetails.getId(), classify, request);
        } else if (classify == 4 || classify == 5) {
            //支付宝支付
            return aliPayController.buyVip(userId, vipDetails.getId(), classify);
        } else {
            //return Result.error("支付方式错误!");
            return Result.error("10213");
        }
    }

    @Override
    public Result cancelUserVip(Long userId) {

        UserEntity userEntity = userService.getById(userId);
        userEntity.setIsVip(0);
        userEntity.setVipEndTime(LocalDateTime.now());
        return userService.updateById(userEntity) ? Result.success() : Result.error();
    }
}
