package com.sqx.modules.app.controller;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.common.annotation.SysLog;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.dao.UserCertificationDao;
import com.sqx.modules.app.entity.*;
import com.sqx.modules.app.response.HomeMessageResponse;
import com.sqx.modules.app.response.UserMessageResponse;
import com.sqx.modules.app.service.*;
import com.sqx.modules.coin.entity.UserCoinBalance;
import com.sqx.modules.coin.service.UserCoinBalanceService;
import com.sqx.modules.common.service.CommonInfoService;
import com.sqx.modules.message.service.MessageService;
import com.sqx.modules.pay.entity.PayDetails;
import com.sqx.modules.pay.service.PayDetailsService;
import com.sqx.modules.sys.controller.AbstractController;
import com.sqx.modules.sys.entity.SysUserEntity;
import com.sqx.modules.talk.dao.TalkRepository;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @author fang
 * @date 2020/7/30
 */
@RestController
@Api(value = "用户管理", tags = {"用户管理"})
@RequestMapping(value = "/user")
public class UserController extends AbstractController {

    @Autowired
    private UserService userService;
    @Autowired
    private UserMoneyDetailsService userMoneyDetailsService;
    @Autowired
    private UserMoneyService userMoneyService;
    @Autowired
    private PayDetailsService payDetailsService;
    @Autowired
    private UserVipService userVipService;
    @Autowired
    private TalkRepository talkRepository;
    @Autowired
    private UserCertificationDao userCertificationDao;
    @Autowired
    private UserCertificationService userCertificationService;
    @Autowired
    private CommonInfoService commonInfoService;
    @Autowired
    private MessageService messageService;
    @Resource
    private UserCoinBalanceService userCoinBalanceService;


    @PostMapping("/insertUserList")
    @ApiOperation("批量创建虚拟用户")
    public Result insertUserList(@RequestBody List<UserEntity> userEntityList){
        SysUserEntity user = getUser();
        return userService.insertUserList(userEntityList,user);
    }

    @RequestMapping(value = "/updatePwd", method = RequestMethod.POST)
    @ResponseBody
    @ApiOperation("用户端修改密码")
    public Result updatePwd(@RequestBody JSONObject jsonObject) {
        Long userId = jsonObject.getLong("userId");
        String pwd = jsonObject.getString("pwd");
        UserEntity user = userService.selectUserById(userId);
        user.setPassword(DigestUtils.sha256Hex(pwd));
        userService.updateById(user);
        return Result.success();
    }

    @PostMapping("/updateUsers")
    @ApiOperation("批量修改用户")
    public Result updateUsers(String ids, Integer status) {
        for (String id : ids.split(",")) {
            Long userId = Long.parseLong(id);
            if (status == 1) {
                userService.update(null, Wrappers.<UserEntity>lambdaUpdate()
                        .eq(UserEntity::getUserId, userId)
                        .set(UserEntity::getConsortiaId, 1L));
            } else {
                userService.update(null, Wrappers.<UserEntity>lambdaUpdate()
                        .eq(UserEntity::getUserId, userId)
                        .set(UserEntity::getConsortiaId, null));
                UserCertification userCertification1 = userCertificationService.getOne(new QueryWrapper<UserCertification>().eq("user_id", userId));
                if (userCertification1 != null) {
                    userCertification1.setStatus(2);
                    userCertificationService.updateById(userCertification1);
                }
            }
        }
        return Result.success();
    }

    @RequestMapping(value = "/selectUserByInvitationCode", method = RequestMethod.GET)
    @ApiOperation("获取用户详细信息")
    @ResponseBody
    public Result selectUserByInvitationCode(String invitationCode) {
        Map<String, Object> map = new HashMap<>();
        UserEntity userEntity = userService.queryByInvitationCode(invitationCode);
        Long userId = userEntity.getUserId();
        UserMoney userMoney = userMoneyService.selectUserMoneyByUserId(userId);
        Double money = 0.0;
        if (userMoney != null) {
            money = userMoney.getMoney().doubleValue();
        }
        //查询用户钱包
        Double m = money;
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String date = simpleDateFormat.format(new Date());
        //查询本月充值
        Double consume = payDetailsService.instantselectSumPay(date, userId);
        //查询本月提现
        Double income = userMoneyDetailsService.monthIncome(date, userId);
        //查询邀请人数
        int count = userService.queryInviterCount(userEntity.getInvitationCode());
        UserCertification userCertification = userCertificationDao.selectOne(new QueryWrapper<UserCertification>().eq("user_id", userId));
        UserCoinBalance userCoinBalance = userCoinBalanceService.queryByUserId(userId);
        if(userCoinBalance!=null){
            map.put("userCoin", userCoinBalance.getCoinBalance());
        }else{
            map.put("userCoin", 0);
        }
        map.put("userCertification", userCertification);
        map.put("userEntity", userEntity);
        map.put("money", m);
        map.put("consume", consume);
        map.put("income", income);
        map.put("count", count);
        return Result.success().put("data", map);
    }


    @RequestMapping(value = "/{userId}", method = RequestMethod.GET)
    @ApiOperation("获取用户详细信息")
    @ResponseBody
    public Result selectUserById(@ApiParam("用户id") @PathVariable Long userId) {
        String value = commonInfoService.findOne(945).getValue();
        Map<String, Object> map = new HashMap<>();
        UserEntity userEntity = userService.queryByUserId(userId);
        UserMoney userMoney = userMoneyService.selectUserMoneyByUserId(userId);
        Double money = 0.0;
        if (userMoney != null) {
            money = userMoney.getMoney().doubleValue();
        }
        BigDecimal consortiaGiftRate = userEntity.getConsortiaGiftRate();
        if (ObjectUtil.isEmpty(consortiaGiftRate)){
            BigDecimal bigDecimal = new BigDecimal(value);
            userEntity.setConsortiaGiftRate(bigDecimal);
            userService.updateById(userEntity);
        }
        //查询用户钱包
        Double m = money;
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String date = simpleDateFormat.format(new Date());
        //查询本月充值
        Double consume = payDetailsService.instantselectSumPay(date, userId);
        //查询本月提现
        Double income = userMoneyDetailsService.monthIncome(date, userId);
        //查询邀请人数
        int count = userService.queryInviterCount(userEntity.getInvitationCode());
        UserCertification userCertification = userCertificationDao.selectOne(new QueryWrapper<UserCertification>().eq("user_id", userId));
        UserCoinBalance userCoinBalance = userCoinBalanceService.queryByUserId(userId);
        if(userCoinBalance!=null){
            map.put("userCoin", userCoinBalance.getCoinBalance());
        }else{
            map.put("userCoin", 0);
        }
        map.put("userCertification", userCertification);
        map.put("userEntity", userEntity);
        map.put("money", m);
        map.put("consume", consume);
        map.put("income", income);
        map.put("count", count);
        return Result.success().put("data", map);
    }

    @RequestMapping(value = "/addCannotMoney/{userId}/{money}/{type}", method = RequestMethod.POST)
    @ApiOperation("修改金额")
    @ResponseBody
    @SysLog(value = "系统修改金额",type = "1")
    public Result addCannotMoney(@PathVariable("userId") Long userId, @PathVariable("money") Double money, @PathVariable("type") Integer type) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String format = simpleDateFormat.format(new Date());
        if (type == 1) {
            userMoneyService.updateMoney(1, userId, money);
            UserMoneyDetails userMoneyDetails = new UserMoneyDetails();
            userMoneyDetails.setMoney(BigDecimal.valueOf(money));
            userMoneyDetails.setUserId(userId);
            userMoneyDetails.setContent("系统充值：" + money);
            userMoneyDetails.setTitle("系统充值金额");
            userMoneyDetails.setClassify(1);
            userMoneyDetails.setType(1);
            userMoneyDetails.setCreateTime(format);
            userMoneyDetails.setFlag(1);
            userMoneyDetailsService.save(userMoneyDetails);
            PayDetails payDetails = new PayDetails();
            payDetails.setState(1);
            payDetails.setCreateTime(format);
            payDetails.setOrderId("系统充值金额");
            payDetails.setType(1);
            payDetails.setUserId(userId);
            payDetails.setMoney(money);
            payDetails.setClassify(2);
            payDetailsService.save(payDetails);
        } else {
            userMoneyService.updateMoney(2, userId, money);
            UserMoneyDetails userMoneyDetails = new UserMoneyDetails();
            userMoneyDetails.setMoney(BigDecimal.valueOf(money));
            userMoneyDetails.setUserId(userId);
            userMoneyDetails.setContent("系统减少：" + money);
            userMoneyDetails.setTitle("系统减少金额");
            userMoneyDetails.setType(2);
            userMoneyDetails.setCreateTime(format);
            userMoneyDetails.setFlag(2);
            userMoneyDetails.setClassify(2);
            userMoneyDetailsService.save(userMoneyDetails);
        }
        return Result.success();
    }


    @RequestMapping(value = "/selectUserList", method = RequestMethod.GET)
    @ApiOperation("查询所有用户列表")
    @ResponseBody
    public Result selectUserList(Integer page, Integer limit,
                                 @ApiParam("用户id 手机号 昵称 模糊搜索") String phone,
                                 @ApiParam("性别 1男 2女") Integer sex,
                                 @ApiParam("来源  ") String platform,
                                 @ApiParam("手机终端") String sysPhone,
                                 @ApiParam("-1所有人 0普通用户 1会员用户") Integer member,
                                 @ApiParam("开始时间") String startTime,
                                 @ApiParam("结束时间") String endTime,
                                 @ApiParam("用户昵称") String userName,
                                 @ApiParam("邀请码") String inviterCode,
                                 @ApiParam("状态 1正常 2封禁") Integer status,
                                 @ApiParam("邮箱") String email,
                                 @ApiParam("-1全部用户  0普通用户  1陪玩管用户 5资料用户") Integer isAuthentication,
                                 @ApiParam("是否是会员 0否 1是") Integer isVip, Integer isAgent,Integer sysUser,
                                 String province,String city,String circleId,Integer isActivity,Integer isNotUserIssue) {
        return Result.success().put("data", userService.selectUserPage(page, limit, phone, sex, platform, sysPhone, status, member, startTime, endTime,
                userName, inviterCode, isAuthentication, isVip, isAgent,sysUser,province,city,circleId,isActivity,isNotUserIssue,email));
    }

    @RequestMapping(value = "/selectUserLists", method = RequestMethod.GET)
    @ApiOperation("查询所有用户列表")
    @ResponseBody
    public Result selectUserLists(Integer page, Integer limit,
                                  @ApiParam("用户id 手机号 昵称 模糊搜索") String phone,
                                  @ApiParam("性别 1男 2女") Integer sex,
                                  @ApiParam("来源  ") String platform,
                                  @ApiParam("手机终端") String sysPhone,
                                  @ApiParam("-1所有人 0普通用户 1会员用户") Integer member,
                                  @ApiParam("开始时间") String startTime,
                                  @ApiParam("结束时间") String endTime,
                                  @ApiParam("用户昵称") String userName,
                                  @ApiParam("状态 1正常 2封禁") Integer status,
                                  @ApiParam("邮箱") String email,
                                  @ApiParam("-1全部用户  0普通用户  1陪玩管用户") Integer isAuthentication,
                                  Integer isVip, Integer isAgent,Integer sysUser,
                                  String province,String city,String circleId,Integer isActivity,Integer isNotUserIssue) {
        String inviterCode = getUser().getInviterCode();
        return Result.success().put("data", userService.selectUserPage(page, limit, phone, sex, platform, sysPhone, status, member, startTime, endTime,
                userName, inviterCode, isAuthentication, isVip, isAgent,sysUser,province,city,circleId,isActivity,isNotUserIssue,email));
    }


    @RequestMapping(value = "/deleteUserByUserId/{userId}", method = RequestMethod.POST)
    @ApiOperation("删除用户")
    @ResponseBody
    public Result deleteUserByUserId(@PathVariable("userId") Long userId) {
        messageService.updateMessageStatus(userId);
        userService.removeById(userId);
        return Result.success();
    }

    @RequestMapping(value = "/updateUserByUserId", method = RequestMethod.POST)
    @ApiOperation("修改用户")
    @ResponseBody
    public Result updateUserByUserId(@RequestBody UserEntity userEntity) {
        UserEntity userEntity1 = userService.selectUserById(userEntity.getUserId());
        if (StringUtils.isNotBlank(userEntity.getInvitationCode())) {
            userService.update(null, Wrappers.<UserEntity>lambdaUpdate()
                    .set(UserEntity::getInviterCode, userEntity.getInvitationCode())
                    .eq(UserEntity::getInviterCode, userEntity1.getInvitationCode()));
        }
        userService.updateById(userEntity);
        return Result.success();
    }

    @PostMapping("/updateUserIntInviterCode")
    @ApiOperation("修改用户邀请人邀请码")
    public Result updateUserIntInviterCode(Long userId, String inviterCode) {
        UserEntity userEntity = userService.selectUserById(userId);
        UserEntity userEntity1 = userService.queryByInvitationCode(inviterCode);
        if (userEntity1 == null) {
            return Result.error("10074");
        }
        userEntity.setInviterCode(inviterCode);
        userService.updateById(userEntity);
        return Result.success();
    }


    @PostMapping("/updateOnLine")
    @ApiOperation("修改在线状态")
    public Result updateOnLine(Long userId, Integer onLine) {
        UserEntity user = userService.getById(userId);
        user.setOnLine(onLine);
        userService.updateById(user);
        return Result.success();
    }

    @RequestMapping(value = "/updateUserIsAuthentication", method = RequestMethod.POST)
    @ApiOperation("开启或关闭用户实名认证")
    @ResponseBody
    public Result updateUserIsAuthentication(@RequestBody UserCertification userCertification) {
        UserEntity byId = userService.getById(userCertification.getUserId());
        if (byId.getIsAuthentication() == null || byId.getIsAuthentication() == 0) {
            userCertificationService.remove(new QueryWrapper<UserCertification>().eq("user_id", userCertification.getUserId()));
            byId.setIsAuthentication(1);
            userCertification.setStatus(1);
            userCertificationService.save(userCertification);
        } else {
            byId.setIsAuthentication(0);
            userCertificationService.remove(new QueryWrapper<UserCertification>().eq("user_id", userCertification.getUserId()));
        }
        userService.updateById(byId);
        return Result.success();
    }

    @PostMapping("/updateUserVip")
    @ApiOperation("修改用户会员")
    @SysLog(value = "修改用户会员",type = "1")
    public Result updateUserVip(Long userId) {
        UserVip userVip = userVipService.getOne(new QueryWrapper<UserVip>().eq("user_id", userId));
        Date time = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        if (userVip != null) {
            if (userVip.getIsVip() == 1) {
                try {
                    time = sdf.parse(userVip.getEndTime());
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
        } else {
            userVip = new UserVip();
            userVip.setCreateTime(sdf.format(new Date()));
            userVip.setUserId(userId);
            userVip.setVipNameType(0);
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(time);
        cal.add(Calendar.MONTH, 1);
        userVip.setEndTime(sdf.format(cal.getTime()));
        userVip.setIsVip(1);
        if (userVip.getVipId() != null) {
            userVipService.updateById(userVip);
        } else {
            userVipService.save(userVip);
        }
        return Result.success();
    }


    @RequestMapping(value = "/updateUserStatusByUserId", method = RequestMethod.GET)
    @ApiOperation("禁用或启用用户")
    @ResponseBody
    public Result updateUserByUserId(Long userId) {
        UserEntity byId = userService.getById(userId);
        if (byId.getStatus().equals(1)) {
            byId.setStatus(2);
            //动态下架
            talkRepository.updateTalkStatusByUserId(byId.getUserId());
        } else {
            byId.setStatus(1);
        }
        userService.updateById(byId);
        return Result.success();
    }


    /**
     * 获取openid
     *
     * @param code 微信code
     * @return openid
     */
    @GetMapping("/openId/{code:.+}/{userId}")
    @ApiOperation("根据code获取openid")
    public Result getOpenid(@PathVariable("code") String code, @PathVariable("userId") Long userId) {
        return userService.getOpenId(code, userId);
    }

    /**
     * 信息分析
     *
     * @return
     */
    @GetMapping("/homeMessage")
    @ApiOperation("信息分析")
    public Result homeMessage() {
        HomeMessageResponse homeMessageResponse = new HomeMessageResponse();
        //   0查总   1查天  2查月  3查年
        //设置总用户人数
        homeMessageResponse.setTotalUsers(userService.queryUserCount(0, null));
        //设置今日新增
        homeMessageResponse.setNewToday(userService.queryUserCount(1, null));
        //设置本月新增
        homeMessageResponse.setNewMonth(userService.queryUserCount(2, null));
        //设置本年新增
        homeMessageResponse.setNewYear(userService.queryUserCount(3, null));

        //设置总收入
        homeMessageResponse.setTotalRevenue(userService.queryPayMoney(0));
        //设置今日收入
        homeMessageResponse.setTodayRevenue(userService.queryPayMoney(1));
        //设置本月收入
        homeMessageResponse.setMonthRevenue(userService.queryPayMoney(2));
        //设置本年收入
        homeMessageResponse.setYearRevenue(userService.queryPayMoney(3));

        return Result.success().put("data", homeMessageResponse);
    }

    /**
     * 接单分析
     *
     * @return
     */
    @GetMapping("/takingOrdersMessage")
    @ApiOperation("接单分析")
    public Result takingOrdersMessage(Long page, Long limit, String date, Long type) {
        Page<Map<String, Object>> iPage = new Page<>(page, limit);
        return userService.takingOrdersMessage(iPage, type, date);
    }

    /**
     * 用户分析
     */
    @GetMapping("/userMessage")
    @ApiOperation("用户分析")
    public Result userMessage(String date, int type) {
        UserMessageResponse userMessageResponse = new UserMessageResponse();
        userMessageResponse.setTotalNumber(userService.queryUserCount(type, date));
        userMessageResponse.setVipUserNumber(userService.userMessage(date, type));
        userMessageResponse.setUserNumber(userService.queryUserCount(type, date) - userService.userMessage(date, type));
        return Result.success().put("data", userMessageResponse);
    }

    @GetMapping("/userPlatform")
    @ApiOperation("用户来源统计")
    public Result userPlatForm(String data, Integer type) {
        int appCount = userService.userPlatform("app", data, type);
        int wxCount = userService.userPlatform("小程序", data, type);
        int qq = userService.userPlatform("qq", data, type);
        int wx = userService.userPlatform("微信", data, type);
        int userCount = userService.queryUserCount(type, data);
        int userPhoneCount = userService.queryUserByPhoneCount(type, data);
        int manCount = userService.queryUserBySexCount(type, data, 1);
        int girlCount = userService.queryUserBySexCount(type, data, 2);

        Map<String, Object> result = new HashMap<>();
        result.put("appCount", appCount);
        result.put("wxCount", wxCount);
        result.put("userCount", userCount);
        result.put("userPhoneCount", userPhoneCount);
        result.put("qq", qq);
        result.put("wx", wx);
        result.put("manCount", manCount);
        result.put("girlCount", girlCount);
        return Result.success().put("data", result);
    }

    @GetMapping("/selectUserByOrdersCount")
    @ApiOperation("根据接单数量进行排序")
    public Result selectUserByOrdersCount(Integer page, Integer limit) {
        return userService.selectUserByOrdersCount(page, limit);
    }



}