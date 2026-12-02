package com.sqx.modules.app.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.oss.ClientException;
import com.aliyuncs.CommonRequest;
import com.aliyuncs.CommonResponse;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.http.MethodType;
import com.aliyuncs.profile.DefaultProfile;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.getui.push.v2.sdk.ApiHelper;
import com.getui.push.v2.sdk.GtApiConfiguration;
import com.getui.push.v2.sdk.api.PushApi;
import com.getui.push.v2.sdk.common.ApiResult;
import com.getui.push.v2.sdk.dto.req.Audience;
import com.getui.push.v2.sdk.dto.req.message.PushChannel;
import com.getui.push.v2.sdk.dto.req.message.PushDTO;
import com.getui.push.v2.sdk.dto.req.message.PushMessage;
import com.getui.push.v2.sdk.dto.req.message.android.GTNotification;
import com.getui.push.v2.sdk.dto.req.message.ios.Alert;
import com.getui.push.v2.sdk.dto.req.message.ios.Aps;
import com.getui.push.v2.sdk.dto.req.message.ios.IosDTO;
import com.github.qcloudsms.SmsSingleSender;
import com.github.qcloudsms.SmsSingleSenderResult;
import com.github.qcloudsms.httpclient.HTTPException;
import com.sqx.common.exception.SqxException;
import com.sqx.common.utils.DateUtils;
import com.sqx.common.utils.PageUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.dao.MsgDao;
import com.sqx.modules.app.dao.UserDao;
import com.sqx.modules.app.dao.UserMoneyDao;
import com.sqx.modules.app.entity.*;
import com.sqx.modules.app.entity.dto.SearchUserDTO;
import com.sqx.modules.app.entity.dto.UserDTO;
import com.sqx.modules.app.form.LoginForm;
import com.sqx.modules.app.service.RiskService;
import com.sqx.modules.app.service.UserFollowService;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.app.utils.JwtUtils;
import com.sqx.modules.app.utils.UserConstantInterface;
import com.sqx.modules.common.entity.CommonInfo;
import com.sqx.modules.common.service.CommonInfoService;
import com.sqx.modules.configI18n.service.impl.ConfigI18nCacheService;
import com.sqx.modules.email.service.JavaMailService;
import com.sqx.modules.file.utils.Md5Utils;
import com.sqx.modules.invite.service.InviteService;
import com.sqx.modules.message.entity.MessageInfo;
import com.sqx.modules.message.service.MessageService;
import com.sqx.modules.sys.entity.SysUserEntity;
import com.sqx.modules.talk.dao.GoodTalkRepository;
import com.sqx.modules.utils.CusAccessObjectUtil;
import com.sqx.modules.utils.HttpClientUtil;
import com.sqx.modules.utils.InvitationCodeUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import weixin.popular.api.SnsAPI;
import weixin.popular.util.JsonUtil;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.*;


/**
 * 用户
 *
 * @author fang
 * @date 2021/2/27
 */

@Service("userService")
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserDao, UserEntity> implements UserService {

    @Autowired
    private CommonInfoService commonInfoService;
    @Autowired
    private MsgDao msgDao;
    @Autowired
    private JwtUtils jwtUtils;
    private int number = 1;
    @Autowired
    private InviteService inviteService;
    @Autowired
    private UserMoneyDao userMoneyDao;
    @Autowired
    private MessageService messageService;
    @Autowired
    private RiskService riskService;
    @Autowired
    private UserFollowService userFollowService;
    @Autowired
    private GoodTalkRepository goodTalkRepository;
    @Autowired
    private ConfigI18nCacheService configI18nCacheService;
    @Autowired
    private JavaMailService mailService;

    @Override
    public Result insertUserList(List<UserEntity> userEntityList, SysUserEntity sysUserEntity){
        UserEntity userEntity1 = queryBySystemPhone();
        for (UserEntity userEntity:userEntityList){
            userEntity.setSysUserId(sysUserEntity.getUserId());
            userEntity.setCreateTime(DateUtils.format(new Date()));
            userEntity.setInviterCode(commonInfoService.findOne(88).getValue());

            //没有则生成新账号
            userEntity.setPlatform("系统");
            userEntity.setStatus(1);
            //获取最后一条创建的系统用户的手机号 给尾号加1 如果没有 则从12345678910开始
            if(userEntity1==null){
                userEntity.setPhone("12345678910");
            }else{
                userEntity.setPhone(String.valueOf(Long.parseLong(userEntity1.getPhone())+1));
            }
            userEntity.setPassword(DigestUtils.sha256Hex(userEntity.getPhone()));
            String value2 = commonInfoService.findOne(209).getValue();
            if ("是".equals(value2)) {
                userEntity.setRate(new BigDecimal(commonInfoService.findOne(206).getValue()));
                userEntity.setZhiRate(new BigDecimal(commonInfoService.findOne(207).getValue()));
                userEntity.setFeiRate(new BigDecimal(commonInfoService.findOne(208).getValue()));
                userEntity.setConsortiaGiftRate(new BigDecimal(commonInfoService.findOne(945).getValue()));
            }
            userEntity.setInvitationCode(InvitationCodeUtil.toSerialCode());
            baseMapper.insert(userEntity);
            userEntity1=userEntity;
            //给用户创建钱包
            UserMoney userMoney = new UserMoney();
            userMoney.setUserId(userEntity.getUserId());
            userMoney.setMoney(BigDecimal.valueOf(0));
            userMoneyDao.insert(userMoney);
        }
        return Result.success();
    }

    @Override
    public Result selectConsortiaPersonList(Integer page, Integer limit, String userName, String phone, Long consortiaId) {
        return Result.success().put("data", new PageUtils(baseMapper.selectPage(new Page<UserEntity>(page, limit),
                new QueryWrapper<UserEntity>()
                        .eq("consortia_id", consortiaId)
                        .eq(StringUtils.isNotBlank(userName), "user_name", userName)
                        .eq(StringUtils.isNotBlank(phone), "phone", phone))));
    }

    @Override
    public int updateUserConsortiaIsNullByUserId(Long userId) {
        return baseMapper.updateUserConsortiaIsNullByUserId(userId);
    }

    @Override
    public int updateUserConsortiaIsNullByConsortiaId(Long consortiaId) {
        return baseMapper.updateUserConsortiaIsNullByConsortiaId(consortiaId);
    }

    @Override
    public UserEntity queryBySystemPhone() {
        return baseMapper.selectOne(new QueryWrapper<UserEntity>().isNotNull("sys_user_id").last(" order by create_time desc limit 1"));
    }

    @Override
    public UserEntity queryByPhone(String phone) {
        return baseMapper.selectOne(new QueryWrapper<UserEntity>().eq("phone", phone));
    }

    @Override
    public UserEntity queryByOpenId(String openId) {
        return baseMapper.selectOne(new QueryWrapper<UserEntity>().eq("open_id", openId));
    }

    @Override
    public UserEntity queryByWxOpenId(String openId) {
        return baseMapper.selectOne(new QueryWrapper<UserEntity>().eq("wx_open_id", openId));
    }

    @Override
    public UserEntity queryByAppleId(String appleId) {
        return baseMapper.selectOne(new QueryWrapper<UserEntity>().eq("apple_id", appleId));
    }

    @Override
    public UserEntity queryByDyOpenId(String dyOpenId) {
        return baseMapper.selectOne(new QueryWrapper<UserEntity>().eq("dy_open_id", dyOpenId));
    }

    @Override
    public UserEntity queryByUserId(Long userId) {
        UserEntity userEntity = baseMapper.selectOne(new QueryWrapper<UserEntity>().eq("user_id", userId));
        /*if(userEntity.getIsAuthentication()==null || userEntity.getIsAuthentication()!=1){
            UserCertification userCertification = userCertificationDao.selectOne(new QueryWrapper<UserCertification>().eq("user_id", userId));
            if(userCertification!=null && userCertification.getStatus()==1){
                userEntity.setIsAuthentication(1);
                baseMapper.updateById(userEntity);
            }
        }*/
        return userEntity;
    }

    @Override
    public UserEntity queryByInvitationCode(String invitationCode) {
        return baseMapper.selectOne(new QueryWrapper<UserEntity>().eq("invitation_code", invitationCode));
    }

    @Override
    public Result updatePhone(String phone, String msg, Long userId) {
        Msg msg1 = msgDao.findByPhoneAndCode(phone, msg);
        //校验短信验证码
        if (msg1 != null) {
            UserEntity userInfo = queryByPhone(phone);
            if (userInfo != null) {
                return Result.error("10101");
            } else {
                UserEntity one = baseMapper.selectById(userId);
                one.setPhone(phone);
                baseMapper.updateById(one);
                return Result.success();
            }
        }
        return Result.error("10102");
    }

    @Override
    public Result iosRegister(String appleId) {
        if (StringUtils.isEmpty(appleId)) {
            return Result.error("10103");
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String date = sdf.format(new Date());
        // 根据返回的user实体类，判断用户是否是新用户，不是的话，更新最新登录时间，是的话，将用户信息存到数据库
        UserEntity userInfo = queryByAppleId(appleId);
        if (userInfo != null) {
            if (userInfo.getStatus().equals(2)) {
                return Result.error("10104");
            }
            userInfo.setUpdateTime(date);
            baseMapper.updateById(userInfo);
            //返回用户信息
            UserEntity user = queryByAppleId(appleId);
            return getResult(user);
        } else {
            return Result.error(-200, "10105");
        }
    }

    @Override
    public Result wxLogin(String code) {
        try {
            //微信小程序APPID
            String appid = commonInfoService.findOne(45).getValue();
            //微信小程序秘钥
            String secret = commonInfoService.findOne(46).getValue();
            // 配置请求参数
            Map<String, String> param = new HashMap<>();
            param.put("appid", appid);
            param.put("secret", secret);
            param.put("js_code", code);
            param.put("grant_type", UserConstantInterface.WX_LOGIN_GRANT_TYPE);
            param.put("scope", "snsapi_userinfo");
            // 发送请求
            String wxResult = HttpClientUtil.doGet(UserConstantInterface.WX_LOGIN_URL, param);
            log.info(wxResult);
            JSONObject jsonObject = JSONObject.parseObject(wxResult);
            // 获取参数返回的
            String session_key = jsonObject.get("session_key").toString();
            //返回微信小程序openId
            String open_id = jsonObject.get("openid").toString();
            //判断是否注册过
            UserEntity userEntity = queryByOpenId(open_id);
            Map<String, String> map = new HashMap<>();
            // 封装返回小程序
            map.put("session_key", session_key);
            map.put("open_id", open_id);
            if (jsonObject.get("unionid") != null) {
                String unionid = jsonObject.get("unionid").toString();
                map.put("unionid", unionid);
            } else {
                map.put("unionid", "-1");
            }

            if (userEntity == null) {
                map.put("flag", "1");
            } else {
                String phone = userEntity.getPhone();
                if (StringUtils.isEmpty(phone)){
                    map.put("flag", "1");
                }else {
                    map.put("flag", phone);
                }
            }
            return Result.success("10106").put("data", map);
        } catch (Exception e) {
            log.error("登陆失败：" + e.getMessage(), e);
            return Result.success("10107");
        }
    }


    @Override
    public Result wxRegister(UserEntity userInfo1) {
        if (StringUtils.isEmpty(userInfo1.getOpenId())) {
            return Result.error("10103");
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String date = sdf.format(new Date());
        // 根据返回的user实体类，判断用户是否是新用户，不是的话，更新最新登录时间，是的话，将用户信息存到数据库
        UserEntity userInfo = queryByOpenId(userInfo1.getOpenId());
        if (userInfo != null) {
            if (userInfo.getStatus().equals(2)) {
                return Result.error("10104");
            }
            if (StringUtils.isNotEmpty(userInfo1.getPhone())) {
                userInfo.setPhone(userInfo1.getPhone());

            }
            userInfo.setUpdateTime(date);
            baseMapper.updateById(userInfo);
        } else {
            //判断是否在app登陆过  手机号是否有账号
            UserEntity userByMobile = queryByPhone(userInfo1.getPhone());
            if (userByMobile != null) {
                //有账号则绑定账号
                userByMobile.setOpenId(userInfo1.getOpenId());
                baseMapper.updateById(userByMobile);
                MessageInfo messageInfo = new MessageInfo();
                //messageInfo.setContent("小程序账号绑定成功！");
                //messageInfo.setTitle("系统通知");
                messageInfo.setState(String.valueOf(5));
                messageInfo.setUserName(userByMobile.getUserName());
                messageInfo.setUserId(String.valueOf(userByMobile.getUserId()));
                messageInfo.setCreateAt(sdf.format(new Date()));
                messageInfo.setIsSee("0");
                messageService.saveTranslation(messageInfo, "10108", null, "10109", null);
                if (userByMobile.getStatus().equals(2)) {
                    return Result.error("10104");
                }
            } else {
                if (StringUtils.isEmpty(userInfo1.getInviterCode())) {
                    userInfo1.setInviterCode(commonInfoService.findOne(88).getValue());
                }
                /*String value = commonInfoService.findOne(852).getValue();
                if ("否".equals(value)) {
                    userInfo1.setConsortiaId(1L);
                    userInfo1.setIsAuthentication(1);
                }*/
                //没有则生成新账号
                userInfo1.setCreateTime(date);
                userInfo1.setPlatform("小程序");
                userInfo1.setStatus(1);
                if(StringUtils.isNotEmpty(userInfo1.getPhone())){
                    userInfo1.setUserName(userInfo1.getPhone().replaceAll("(\\d{3})\\d*([0-9a-zA-Z]{4})", "$1****$2"));
                }else{
                    userInfo1.setUserName("游客");
                }
                if (StringUtils.isNotEmpty(userInfo1.getPhone())) {
                    userInfo1.setPassword(DigestUtils.sha256Hex(userInfo1.getPhone()));
                } else {
                    userInfo1.setPassword(DigestUtils.sha256Hex(userInfo1.getOpenId()));
                }
                String value2 = commonInfoService.findOne(209).getValue();
                if ("是".equals(value2)) {
                    userInfo1.setRate(new BigDecimal(commonInfoService.findOne(206).getValue()));
                    userInfo1.setZhiRate(new BigDecimal(commonInfoService.findOne(207).getValue()));
                    userInfo1.setFeiRate(new BigDecimal(commonInfoService.findOne(208).getValue()));
                    userInfo1.setConsortiaGiftRate(new BigDecimal(commonInfoService.findOne(945).getValue()));
                }
                userInfo1.setInvitationCode(InvitationCodeUtil.toSerialCode());
                baseMapper.insert(userInfo1);
                //给用户创建钱包
                UserMoney userMoney = new UserMoney();
                userMoney.setUserId(userInfo1.getUserId());
                userMoney.setMoney(BigDecimal.valueOf(0));
                userMoneyDao.insert(userMoney);
                MessageInfo messageInfo = new MessageInfo();
                //messageInfo.setContent("恭喜您，账号注册成功！");
                //messageInfo.setTitle("系统通知");
                messageInfo.setState(String.valueOf(5));
                messageInfo.setUserName(userInfo1.getUserName());
                messageInfo.setUserId(String.valueOf(userInfo1.getUserId()));
                messageInfo.setCreateAt(sdf.format(new Date()));
                messageInfo.setIsSee("0");
                messageService.saveTranslation(messageInfo, "10108", null, "10110", null);
                UserEntity userEntity = queryByInvitationCode(userInfo1.getInviterCode());
                if (userEntity != null) {
                    inviteService.saveBody(userInfo1.getUserId(), userEntity);
                }
            }
        }
        //返回用户信息
        UserEntity user = queryByOpenId(userInfo1.getOpenId());
        return getResult(user);
    }

    @Override
    public Result dyLogin(String code,String anonymous_code) {
        String appid = commonInfoService.findOne(1031).getValue();
        String secret = commonInfoService.findOne(1032).getValue();
        // 配置请求参数
        JSONObject param = new JSONObject();
        param.put("appid", appid);
        param.put("secret", secret);
        param.put("code", code);
        param.put("anonymous_code", anonymous_code);
        // 发送请求
        String wxResult = HttpClientUtil.doPostJson("https://developer.toutiao.com/api/apps/v2/jscode2session", param.toJSONString());
        log.info(wxResult);
        JSONObject jsonObject = JSONObject.parseObject(wxResult);
        String err_no = jsonObject.getString("err_no");
        if(!"0".equals(err_no)){
            return Result.error(jsonObject.getString("err_tips"));
        }
        JSONObject data = jsonObject.getJSONObject("data");
        String openid = data.getString("openid");

        if(StringUtils.isEmpty(openid)) {
            openid = data.getString("anonymous_openid");
        }
        UserEntity userEntity = queryByDyOpenId(openid);
        Map<String,String> resultMap=new HashMap<>();
        resultMap.put("dyOpenId",openid);
        String value = commonInfoService.findOne(1033).getValue();
        if("是".equals(value)){
            if (userEntity == null || StringUtils.isEmpty(userEntity.getPhone())) {
                resultMap.put("flag", "1");
            } else {
                resultMap.put("flag", "2");
            }
        }else{
            resultMap.put("flag", "2");
        }
        return Result.success("10106").put("data", resultMap);
    }

    @Override
    public Result dyRegister(UserEntity userInfo1) {
        if (StringUtils.isEmpty(userInfo1.getDyOpenId())) {
            return Result.error("10103");
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String date = sdf.format(new Date());
        // 根据返回的user实体类，判断用户是否是新用户，不是的话，更新最新登录时间，是的话，将用户信息存到数据库
        UserEntity userInfo = queryByDyOpenId(userInfo1.getDyOpenId());
        if (userInfo != null) {
            if (userInfo.getStatus().equals(2)) {
                return Result.error("10104");
            }
            userInfo.setUpdateTime(date);
            baseMapper.updateById(userInfo);
        } else {
            //判断是否在app登陆过  手机号是否有账号
            UserEntity userByMobile = null;
            if(StringUtils.isNotEmpty(userInfo1.getPhone())){
                userByMobile = queryByPhone(userInfo1.getPhone());
            }
            if (userByMobile != null) {
                //有账号则绑定账号
                userByMobile.setDyOpenId(userInfo1.getDyOpenId());
                baseMapper.updateById(userByMobile);
                if (userByMobile.getStatus().equals(2)) {
                    return Result.error("10104");
                }
            } else {
                if(StringUtils.isEmpty(userInfo1.getInviterCode())){
                    userInfo1.setInviterCode(commonInfoService.findOne(88).getValue());
                }
                UserEntity userEntity = queryByInvitationCode(userInfo1.getInviterCode());
                //没有则生成新账号
                userInfo1.setCreateTime(date);
                userInfo1.setPlatform("抖音");
                userInfo1.setStatus(1);
                if (StringUtils.isNotEmpty(userInfo1.getPhone())) {
                    userInfo1.setPassword(DigestUtils.sha256Hex(userInfo1.getPhone()));
                } else {
                    userInfo1.setPassword(DigestUtils.sha256Hex(userInfo1.getDyOpenId()));
                }
//                userInfo1.setRate(new BigDecimal(commonInfoService.findOne(206).getValue()));
//
//
                String value2 = commonInfoService.findOne(209).getValue();
                if ("是".equals(value2)) {
                    userInfo1.setRate(new BigDecimal(commonInfoService.findOne(206).getValue()));
                    userInfo1.setZhiRate(new BigDecimal(commonInfoService.findOne(207).getValue()));
                    userInfo1.setFeiRate(new BigDecimal(commonInfoService.findOne(208).getValue()));
                    userInfo1.setConsortiaGiftRate(new BigDecimal(commonInfoService.findOne(945).getValue()));
                }
                userInfo1.setInvitationCode(InvitationCodeUtil.toSerialCode());
                baseMapper.insert(userInfo1);
                //给用户创建钱包
                UserMoney userMoney = new UserMoney();
                userMoney.setUserId(userInfo1.getUserId());
                userMoney.setMoney(BigDecimal.valueOf(0));
                userMoneyDao.insert(userMoney);
                MessageInfo messageInfo = new MessageInfo();
                //messageInfo.setContent("恭喜您，账号注册成功！");
                //messageInfo.setTitle("系统通知");
                messageInfo.setState(String.valueOf(5));
                messageInfo.setUserName(userInfo1.getUserName());
                messageInfo.setUserId(String.valueOf(userInfo1.getUserId()));
                messageInfo.setCreateAt(sdf.format(new Date()));
                messageInfo.setIsSee("0");
                messageService.saveTranslation(messageInfo, "10108", null, "10110", null);
                if (userEntity != null) {
                    inviteService.saveBody(userInfo1.getUserId(), userEntity);
                }
//                userMoneyService.selectUserMoneyByUserId(userInfo1.getUserId());
            }
        }
        //返回用户信息
        UserEntity user = queryByDyOpenId(userInfo1.getDyOpenId());
        return getResult(user);
    }


    @Override
    public Result wxBindMobile(String phone, String code, String wxOpenId, String token, String platform, Integer sysPhone) {
        Msg byPhoneAndCode = msgDao.findByPhoneAndCode(phone, code);
        if (byPhoneAndCode == null) {
            //return Result.error("验证码错误");
            return Result.error("10102");
        }
        msgDao.deleteById(byPhoneAndCode.getId());
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String time = simpleDateFormat.format(new Date());
        UserEntity userInfo = queryByPhone(phone);
        if (userInfo != null) {
            if (StringUtils.isNotEmpty(userInfo.getWxOpenId())) {
                return Result.error("10111");
            }
            //小程序登陆过
            userInfo.setWxOpenId(wxOpenId);
            String s = HttpClientUtil.doGet("https://api.weixin.qq.com/sns/userinfo?access_token=" + token + "&openid=" + wxOpenId);
            AppUserInfo user = JsonUtil.parseObject(s, AppUserInfo.class);
            if (user != null && user.getNickname() != null) {
                if (user.getHeadimgurl() != null) {
                    userInfo.setAvatar(user.getHeadimgurl());
                }
                userInfo.setSex(user.getSex());
                if (user.getNickname() != null) {
                    userInfo.setUserName(user.getNickname().replaceAll("(\\d{3})\\d*([0-9a-zA-Z]{4})", "$1****$2"));
                }
            }
            baseMapper.updateById(userInfo);
        } else {
            //小程序没有登陆过
            userInfo = new UserEntity();
            String s = HttpClientUtil.doGet("https://api.weixin.qq.com/sns/userinfo?access_token=" + token + "&openid=" + wxOpenId);
            AppUserInfo user = JsonUtil.parseObject(s, AppUserInfo.class);
            if (user != null && user.getNickname() != null) {
                if (user.getHeadimgurl() != null) {
                    userInfo.setAvatar(user.getHeadimgurl());
                }
                userInfo.setSex(user.getSex());
                if (user.getNickname() != null) {
                    userInfo.setUserName(user.getNickname().replaceAll("(\\d{3})\\d*([0-9a-zA-Z]{4})", "$1****$2"));
                }
            }
            userInfo.setWxOpenId(wxOpenId);
            userInfo.setPhone(phone);
            userInfo.setPlatform(platform);
            userInfo.setCreateTime(time);
            userInfo.setSysPhone(sysPhone);
            userInfo.setStatus(1);
            userInfo.setUpdateTime(time);
            baseMapper.insert(userInfo);
        }
        UserEntity userEntity = queryByWxOpenId(userInfo.getWxOpenId());
        return getResult(userEntity);
    }

    @Override
    public Result iosBindMobile(String phone, String code, String appleId, String platform, Integer sysPhone) {
        Msg byPhoneAndCode = msgDao.findByPhoneAndCode(phone, code);
        if (byPhoneAndCode == null) {
            //return Result.error("验证码错误");
            return Result.error("10102");
        }
        msgDao.deleteById(byPhoneAndCode.getId());
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String time = simpleDateFormat.format(new Date());
        UserEntity userInfo = queryByPhone(phone);
        if (userInfo != null) {
            if (StringUtils.isNotEmpty(userInfo.getAppleId())) {
                return Result.error("10112");
            }
            userInfo.setAppleId(appleId);
            userInfo.setUpdateTime(simpleDateFormat.format(new Date()));
            baseMapper.updateById(userInfo);
        } else {
            userInfo = new UserEntity();
            userInfo.setSex(0);
            userInfo.setUserName(phone.replaceAll("(\\d{3})\\d*([0-9a-zA-Z]{4})", "$1****$2"));
            userInfo.setPhone(phone);
            userInfo.setPlatform(platform);
            userInfo.setCreateTime(time);
            userInfo.setSysPhone(sysPhone);
            userInfo.setStatus(1);
            userInfo.setUpdateTime(time);
            baseMapper.insert(userInfo);
        }
        UserEntity userEntity = queryByAppleId(userInfo.getAppleId());
        return getResult(userEntity);
    }


    @Override
    public Result wxAppLogin(String wxOpenId, String token) {
        UserEntity userEntity = queryByWxOpenId(wxOpenId);
        if (userEntity != null) {
            if (userEntity.getStatus().equals(2)) {
                return Result.error("10104");
            }
            String s = HttpClientUtil.doGet("https://api.weixin.qq.com/sns/userinfo?access_token=" + token + "&openid=" + wxOpenId);
            AppUserInfo user = JsonUtil.parseObject(s, AppUserInfo.class);
            if (user != null && user.getNickname() != null) {
                if (user.getHeadimgurl() != null) {
                    userEntity.setAvatar(user.getHeadimgurl());
                }
                userEntity.setSex(user.getSex());
                if (user.getNickname() != null) {
                    userEntity.setUserName(user.getNickname().replaceAll("(\\d{3})\\d*([0-9a-zA-Z]{4})", "$1****$2"));
                }
            }
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            userEntity.setUpdateTime(sdf.format(new Date()));
            baseMapper.updateById(userEntity);
            return getResult(userEntity);
        } else {
            return Result.error(-200, "10113");
        }
    }


    @Override
    public Result loginByOpenId(String openId) {
        UserEntity userEntity = queryByWxOpenId(openId);
        if (userEntity == null) {
            //return Result.error(-200, "未注册！");
            return Result.error(-200, "10114");
        }
        String token = jwtUtils.generateToken(userEntity.getUserId());
        Map<String, Object> map = new HashMap<>();
        map.put("token", token);
        map.put("expire", jwtUtils.getExpire());
        map.put("user", userEntity);
        return Result.success(map);
    }

    @Override
    public Result phoneLogin(String phone){
        UserEntity userInfo = queryByPhone(phone);
        if(userInfo!=null){
            if(userInfo.getStatus().equals(2)){
                return Result.error(500,"10104");
            }
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            userInfo.setUpdateTime(sdf.format(new Date()));
            baseMapper.updateById(userInfo);
            return getResult(userInfo);
        }else{
            //return Result.error(201,"请绑定密码！");
            return Result.error(201,"10115");
        }
    }

    @Override
    public Result bindMobile(String phone,String password,String platform, Integer sysPhone,String inviterCode) {
        UserEntity userInfo = queryByPhone(phone);
        if(userInfo!=null){
            if(userInfo.getStatus().equals(2)){
                //return Result.error(500,"账号已被禁用，请联系客服处理！");
                return Result.error(500,"10104");
            }
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            userInfo.setUpdateTime(sdf.format(new Date()));
            baseMapper.updateById(userInfo);
            return getResult(userInfo);
        }
        userInfo = new UserEntity();
        if(StringUtils.isEmpty(inviterCode)){
            inviterCode=commonInfoService.findOne(88).getValue();
        }
        userInfo.setPhone(phone);
        userInfo.setPassword(DigestUtils.sha256Hex(password));
        userInfo.setInviterCode(inviterCode);
        userInfo.setUserName(phone.replaceAll("(\\d{3})\\d*([0-9a-zA-Z]{4})", "$1****$2"));
        userInfo.setPlatform(platform);
        userInfo.setCreateTime(DateUtils.format(new Date()));
        userInfo.setSysPhone(sysPhone);
        userInfo.setStatus(1);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        userInfo.setUpdateTime(sdf.format(new Date()));
        userInfo.setInvitationCode(InvitationCodeUtil.toSerialCode());
        baseMapper.insert(userInfo);

        //给用户创建钱包
        UserMoney userMoney = new UserMoney();
        userMoney.setUserId(userInfo.getUserId());
        userMoney.setMoney(BigDecimal.valueOf(0));
        userMoneyDao.insert(userMoney);
        MessageInfo messageInfo = new MessageInfo();
        //messageInfo.setContent("恭喜您，账号注册成功！");
        //messageInfo.setTitle("系统通知");
        messageInfo.setState(String.valueOf(5));
        messageInfo.setUserName(userInfo.getUserName());
        messageInfo.setUserId(String.valueOf(userInfo.getUserId()));
        messageInfo.setCreateAt(sdf.format(new Date()));
        messageInfo.setIsSee("0");
        messageService.saveTranslation(messageInfo, "10108", null, "10110", null);
        UserEntity userEntity = queryByInvitationCode(userInfo.getInviterCode());
        if (userEntity != null) {
            inviteService.saveBody(userInfo.getUserId(), userEntity);
        }
        return getResult(userInfo);
    }


    @Override
    public Result registerCode(String phone, String msg, String platform, Integer sysPhone, String openId, String inviterCode) {
        //校验手机号是否存在
        UserEntity userInfo = queryByPhone(phone);
        if (userInfo != null) {
            if (userInfo.getStatus().equals(2)) {
                return Result.error("10104");
            }
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            userInfo.setUpdateTime(sdf.format(new Date()));
            if (StringUtils.isNotBlank(openId)) {
                userInfo.setWxOpenId(openId);
            }

            baseMapper.updateById(userInfo);
            return getResult(userInfo);
        } else {
            Msg msg1 = msgDao.findByPhoneAndCode(phone, msg);
            //校验短信验证码
            if (msg1 == null) {
                return Result.error("10102");
            }
            msgDao.deleteById(msg1.getId());

            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String time = simpleDateFormat.format(new Date());
            userInfo = new UserEntity();
            userInfo.setPhone(phone);
            userInfo.setInviterCode(inviterCode);
            if (StringUtils.isEmpty(userInfo.getInviterCode())) {
                userInfo.setInviterCode(commonInfoService.findOne(88).getValue());
            }
            userInfo.setUserName(phone.replaceAll("(\\d{3})\\d*([0-9a-zA-Z]{4})", "$1****$2"));
            userInfo.setPlatform(platform);
            userInfo.setCreateTime(time);
            userInfo.setSysPhone(sysPhone);
            userInfo.setStatus(1);
            userInfo.setWxOpenId(openId);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            userInfo.setUpdateTime(sdf.format(new Date()));
            baseMapper.insert(userInfo);
            msgDao.deleteById(msg1.getId());
            //给用户创建钱包
            UserMoney userMoney = new UserMoney();
            userMoney.setUserId(userInfo.getUserId());
            userMoney.setMoney(BigDecimal.valueOf(0));
            userMoneyDao.insert(userMoney);
            MessageInfo messageInfo = new MessageInfo();
            //messageInfo.setContent("恭喜您，账号注册成功！");
            //messageInfo.setTitle("系统通知");
            messageInfo.setState(String.valueOf(5));
            messageInfo.setUserName(userInfo.getUserName());
            messageInfo.setUserId(String.valueOf(userInfo.getUserId()));
            messageInfo.setCreateAt(sdf.format(new Date()));
            messageInfo.setIsSee("0");
            messageService.saveTranslation(messageInfo, "10108", null, "10110", null);
            UserEntity userEntity = queryByInvitationCode(userInfo.getInviterCode());
            if (userEntity != null) {
                inviteService.saveBody(userInfo.getUserId(), userEntity);
            }

            return getResult(userInfo);
        }
    }



    @Override
    public Result login(String phone, String pwd) {
        UserEntity userEntity = queryByPhone(phone);
        if (userEntity == null) {
            return Result.error("10116");
        }
        if (!userEntity.getPassword().equals(DigestUtils.sha256Hex(pwd))) {
            //return Result.error("密码不正确！");
            return Result.error("10117");
        }
        if (userEntity.getStatus().equals(2)) {
            //return Result.error("账号已被禁用，请联系客服处理！");
            return Result.error("10104");
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        userEntity.setUpdateTime(sdf.format(new Date()));
        baseMapper.updateById(userEntity);
        return getResult(userEntity);
    }


    @Override
    public Result getResult(UserEntity user) {
        //生成token
        String token = jwtUtils.generateToken(user.getUserId());
        Map<String, Object> map = new HashMap<>();
        map.put("token", token);
        map.put("expire", jwtUtils.getExpire());
        map.put("user", user);
        return Result.success(map);
    }


    @Override
    public Result sendMsg(String phone, String state) {
        int codes = (int) ((Math.random() * 9 + 1) * 100000);
        String code = String.valueOf(codes);
        System.out.println("sendMsg code is " + code);
        SmsSingleSenderResult result = null;
        /*if ("bindWx".equals(state)) {
            UserEntity userByPhone = queryByPhone(phone);
            if (userByPhone != null && StringUtils.isNotEmpty(userByPhone.getWxOpenId())) {
                return Result.error("当前手机号已被其他微信账号绑定");
            }
        } else if ("bindIos".equals(state)) {
            UserEntity userByPhone = queryByPhone(phone);
            if (userByPhone != null && StringUtils.isNotEmpty(userByPhone.getAppleId())) {
                return Result.error("当前手机号已被其他苹果账号绑定");
            }
        }*/
        if (phone != null) {
            if ("forget".equals(state)) {
                UserEntity userByPhone = queryByPhone(phone);
                if (userByPhone == null) {
                    //return Result.error("手机号未注册");
                    return Result.error("10116");
                }
            } else if ("activity".equals(state) || "newPhone".equals(state)) {

            } else {
                UserEntity userByPhone = queryByPhone(phone);
                if (userByPhone != null) {
                    //return Result.error("当前手机号已被其他账号绑定");
                    return Result.error("10101");
                }
            }

        }
        CommonInfo three = commonInfoService.findOne(79);
        //默认使用腾讯云
        if (three == null || "1".equals(three.getValue())) {
            //腾讯云短信发送
            return sendMsgTencent(phone, state, code);
        } else if ("2".equals(three.getValue())) {
            //阿里云短信发送
            return sendMsgAlibaba(phone, code);
        } else {
            return sendMsgDXB(phone, state, code);
        }
    }

    @Override
    public Result sendMsg(String phone, String state, String code) {
        CommonInfo three = commonInfoService.findOne(79);
        //默认使用腾讯云
        if (three == null || "1".equals(three.getValue())) {
            //腾讯云短信发送
            return sendMsgTencent(phone, state, code);
        } else if ("2".equals(three.getValue())) {
            //阿里云短信发送
            return sendMsgAlibaba(phone, code);
        } else {
            return sendMsgDXB(phone, state, code);
        }
    }


    private Result sendMsgAlibaba(String phone, String code) {
        //阿里云短信accessKeyId
        CommonInfo three = commonInfoService.findOne(83);
        String accessKeyId = three.getValue();
        //阿里云短信accessSecret
        CommonInfo four = commonInfoService.findOne(84);
        String accessSecret = four.getValue();
        DefaultProfile profile = DefaultProfile.getProfile("cn-hangzhou", accessKeyId, accessSecret);
        IAcsClient client = new DefaultAcsClient(profile);
        CommonInfo name = commonInfoService.findOne(6);
        CommonRequest request = new CommonRequest();
        request.setSysMethod(MethodType.POST);
        request.setSysDomain("dysmsapi.aliyuncs.com");
        request.setSysVersion("2017-05-25");
        request.setSysAction("SendSms");
        request.putQueryParameter("RegionId", "cn-hangzhou");
        request.putQueryParameter("PhoneNumbers", phone);
        request.putQueryParameter("SignName", name.getValue());
        String value = commonInfoService.findOne(80).getValue();
        request.putQueryParameter("TemplateCode", value);
        request.putQueryParameter("TemplateParam", "{\"code\":\"" + code + "\"}");
        try {
            CommonResponse response = client.getCommonResponse(request);
            System.out.println(response.getData());
            String data = response.getData();
            JSONObject jsonObject = JSON.parseObject(data);
            if ("OK".equals(jsonObject.get("Code"))) {
                Msg byPhone = msgDao.findByPhone(phone);
                if (byPhone != null) {
                    byPhone.setCode(String.valueOf(code));
                    byPhone.setPhone(phone);
                    msgDao.updateById(byPhone);
                } else {
                    Msg msg = new Msg();
                    msg.setCode(String.valueOf(code));
                    msg.setPhone(phone);
                    msgDao.insert(msg);
                }
                return Result.success("login");
            } else {
                if (jsonObject.get("Message").toString().contains("分钟")) {
                    //return Result.error("短信发送过于频繁，请一分钟后再试！");
                    return Result.error("10118");
                } else if (jsonObject.get("Message").toString().contains("小时")) {
                    //return Result.error("短信发送过于频繁，请一小时后再试！");
                    return Result.error("10119");
                } else if (jsonObject.get("Message").toString().contains("天")) {
                    return Result.error("10120");
                }
                log.info(jsonObject.get("Message").toString());
                return Result.error("10121");
            }
        } catch (ClientException | com.aliyuncs.exceptions.ClientException e) {
            e.printStackTrace();
        }
        return Result.error("10122");
    }


    private Result sendMsgTencent(String phone, String state, String code) {
        SmsSingleSenderResult result = null;
        try {
            CommonInfo three = commonInfoService.findOne(31);
            String clientId = three.getValue();

            CommonInfo four = commonInfoService.findOne(32);
            String clientSecret = four.getValue();
            CommonInfo name = commonInfoService.findOne(6);
            /**
             * 发送短信验证码的状态、
             *
             * 在h5登录环境中 传的状态不是以下三种状态
             */
            SmsSingleSender ssender = new SmsSingleSender(Integer.parseInt(clientId), clientSecret);
            String content;
            switch (state) {
                case "register":
                    content = configI18nCacheService.getConfigI18nValueFromCache("10123", new String[]{name.getValue(), code});
                    //result = ssender.send(0, "86", phone, "【" + name.getValue() + "】验证码: " + code + "，此验证码可用于登录或注册，10分钟内有效，如非您本人操作，可忽略本条消息", "", "");
                    result = ssender.send(0, "86", phone, content, "", "");
                    break;
                case "forget":
                    content = configI18nCacheService.getConfigI18nValueFromCache("10124", new String[]{name.getValue(), code});
                    //result = ssender.send(0, "86", phone, "【" + name.getValue() + "】验证码: " + code + "，您正在执行找回密码操作，10分钟内有效，如非您本人操作，可忽略本条消息", "", "");
                    result = ssender.send(0, "86", phone, content, "", "");
                    break;
                case "bind":
                    content = configI18nCacheService.getConfigI18nValueFromCache("10125", new String[]{name.getValue(), code});
                    //result = ssender.send(0, "86", phone, "【" + name.getValue() + "】验证码: " + code + "，您正在执行绑定手机号操作，10分钟内有效，如非您本人操作，可忽略本条消息", "", "");
                    result = ssender.send(0, "86", phone, content, "", "");
                    break;
                case "dx":
                    content = configI18nCacheService.getConfigI18nValueFromCache("10127", new String[]{name.getValue(), code});
                    //result = ssender.send(0, "86", phone, "【" + name.getValue() + "】您有" + code + "条未读消息，赶快上线查看吧！", "", "");
                    result = ssender.send(0, "86", phone, content, "", "");
                    break;
                case "activity":
                    content = configI18nCacheService.getConfigI18nValueFromCache("10126", new String[]{name.getValue(), code});
                    //result = ssender.send(0, "86", phone, "【" + name.getValue() + "】您报名的活动：" + code + "即将开始，请按时参加！", "", "");
                    result = ssender.send(0, "86", phone, content, "", "");
                    break;
                case "newPhone":
                    content = configI18nCacheService.getConfigI18nValueFromCache("10128", new String[]{name.getValue(), code});
                    //result = ssender.send(0, "86", phone, "【" + name.getValue() + "】好友给您拨打了音视频通话，赶快上线查看吧！", "", "");
                    result = ssender.send(0, "86", phone, content, "", "");
                    break;
                default:
                    content = configI18nCacheService.getConfigI18nValueFromCache("10123", new String[]{name.getValue(), code});
                    //result = ssender.send(0, "86", phone, "【" + name.getValue() + "】验证码: " + code + "，此验证码可用于登录或注册，10分钟内有效，如非您本人操作，可忽略本条消息", "", "");
                    result = ssender.send(0, "86", phone, content, "", "");
                    break;
            }

            if (result.result == 0) {
                if ("activity".equals(state)) {
                    return Result.success();
                } else {
                    Msg byPhone = msgDao.findByPhone(phone);
                    if (byPhone != null) {
                        byPhone.setCode(String.valueOf(code));
                        byPhone.setPhone(phone);
                        msgDao.updateById(byPhone);
                    } else {
                        Msg msg = new Msg();
                        msg.setCode(String.valueOf(code));
                        msg.setPhone(phone);
                        msgDao.insert(msg);
                    }
                    UserEntity userByPhone = queryByPhone(phone);
                    if (userByPhone != null) {
                        return Result.success("login");
                    } else {
                        return Result.success("register");
                    }
                }
            } else {
                return Result.error(6, result.errMsg);
            }
        } catch (HTTPException | JSONException | IOException e) {
            // HTTP 响应码错误
            e.printStackTrace();
        }
        //return Result.error("验证码发送失败");
        return Result.error("10122");
    }


    private Result sendMsgDXB(String phone, String state, String code) {
        CommonInfo three = commonInfoService.findOne(164);
        CommonInfo four = commonInfoService.findOne(165);
        CommonInfo name = commonInfoService.findOne(6);
        String testUsername = three.getValue(); //在短信宝注册的用户名
        String testPassword = four.getValue(); //在短信宝注册的密码
        String value = "";
        switch (state) {
            case "register":
                value = configI18nCacheService.getConfigI18nValueFromCache("10123", new String[]{name.getValue(), code});
                //result = ssender.send(0, "86", phone, "【" + name.getValue() + "】验证码: " + code + "，此验证码可用于登录或注册，10分钟内有效，如非您本人操作，可忽略本条消息", "", "");
                break;
            case "forget":
                value = configI18nCacheService.getConfigI18nValueFromCache("10124", new String[]{name.getValue(), code});
                //value = "【" + name.getValue() + "】验证码: " + code + "，您正在执行找回密码操作，10分钟内有效，如非您本人操作，可忽略本条消息";
                break;
            case "bind":
                value = configI18nCacheService.getConfigI18nValueFromCache("10125", new String[]{name.getValue(), code});
                //value = "【" + name.getValue() + "】验证码: " + code + "，您正在执行绑定手机号操作，10分钟内有效，如非您本人操作，可忽略本条消息";
                break;
            case "dx":
                value = configI18nCacheService.getConfigI18nValueFromCache("10127", new String[]{name.getValue(), code});
                //value = "【" + name.getValue() + "】您有" + code + "条未读消息，赶快上线查看吧！";
                break;
            case "weiGui":
                value = configI18nCacheService.getConfigI18nValueFromCache("10129", new String[]{name.getValue(), code});
                //value = "【" + name.getValue() + "】您好，您的账号存在违规，原因：" + code;
                break;
            case "activity":
                value = configI18nCacheService.getConfigI18nValueFromCache("10126", new String[]{name.getValue(), code});
                //value = "【" + name.getValue() + "】您报名的活动：" + code + "即将开始，请按时参加！";
                break;
            case "newPhone":
                value = configI18nCacheService.getConfigI18nValueFromCache("10128", new String[]{name.getValue(), code});
                //value = "【" + name.getValue() + "】好友给您拨打了音视频通话，赶快上线查看吧！";
                break;
            default:
                value = configI18nCacheService.getConfigI18nValueFromCache("10123", new String[]{name.getValue(), code});
                //value = "【" + name.getValue() + "】验证码: " + code + "，此验证码可用于登录或注册，10分钟内有效，如非您本人操作，可忽略本条消息";
                break;
        }

        String url = "https://api.smsbao.com/wsms";
        String targetPhone = phone;
        if (phone.contains("+86") || !phone.contains("+")) {
            targetPhone = phone.replace("+86", "");

            url = "https://api.smsbao.com/sms";
        }

        StringBuilder httpArg = new StringBuilder();
        httpArg.append("u=").append(testUsername).append("&");
        httpArg.append("p=").append(Md5Utils.md5s(testPassword)).append("&");
        httpArg.append("m=").append(targetPhone).append("&");
        httpArg.append("c=").append(Md5Utils.encodeUrlString(value, "UTF-8"));
        String result = Md5Utils.request(url, httpArg.toString());
        log.error("短信包返回值：" + result);
        if ("0".equals(result)) {
            if ("activity".equals(state)) {
                return Result.success();
            } else {
                Msg byPhone = msgDao.findByPhone(phone);
                if (byPhone != null) {
                    byPhone.setCode(String.valueOf(code));
                    byPhone.setPhone(phone);
                    msgDao.updateById(byPhone);
                } else {
                    Msg msg = new Msg();
                    msg.setCode(String.valueOf(code));
                    msg.setPhone(phone);
                    msgDao.insert(msg);
                }
                UserEntity userByPhone = queryByPhone(phone);
                if (userByPhone != null) {
                    return Result.success("login");
                } else {
                    return Result.success("register");
                }
            }
        } else {
//            return ResultUtil.error(6, result.errMsg);
            if ("30".equals(result)) {
                //return Result.error("错误密码");
                return Result.error("10130");
            } else if ("40".equals(result)) {
                //return Result.error("账号不存在");
                return Result.error("10131");
            } else if ("41".equals(result)) {
                //return Result.error("余额不足");
                return Result.error("10132");
            } else if ("43".equals(result)) {
                //return Result.error("IP地址限制");
                return Result.error("10133");
            } else if ("50".equals(result)) {
                //return Result.error("内容含有敏感词");
                return Result.error("10134");
            } else if ("51".equals(result)) {
                //return Result.error("手机号码不正确");
                return Result.error("10135");
            }
        }

        //return Result.error("验证码发送失败");
        return Result.error("10122");
    }


    @Override
    public Result getOpenId(String code, Long userId) {
        try {
            //微信appid
            CommonInfo one = commonInfoService.findOne(5);
            //微信秘钥
            CommonInfo two = commonInfoService.findOne(21);
            String openid = SnsAPI.oauth2AccessToken(one.getValue(), two.getValue(), code).getOpenid();
            if (StringUtils.isNotEmpty(openid)) {
                UserEntity userEntity = new UserEntity();
                userEntity.setUserId(userId);
                userEntity.setOpenId(openid);
                baseMapper.updateById(userEntity);
                return Result.success().put("data", openid);
            }
            //return Result.error("获取失败");
            return Result.error("10136");
        } catch (Exception e) {
            log.error("GET_OPENID_FAIL");
            //return Result.error("获取失败,出错了！");
            return Result.error("10136");
        }
    }

    @Override
    public UserEntity selectUserById(Long userId) {
        UserEntity userEntity = baseMapper.selectById(userId);
        if (userEntity != null) {
            String value2 = commonInfoService.findOne(209).getValue();
            if ("是".equals(value2)) {
                if (userEntity.getRate() == null) {
                    userEntity.setRate(new BigDecimal(commonInfoService.findOne(206).getValue()));
                }
                if (userEntity.getZhiRate() == null) {
                    userEntity.setZhiRate(new BigDecimal(commonInfoService.findOne(207).getValue()));
                }
                if (userEntity.getFeiRate() == null) {
                    userEntity.setFeiRate(new BigDecimal(commonInfoService.findOne(208).getValue()));
                }
                userEntity.setConsortiaGiftRate(new BigDecimal(commonInfoService.findOne(945).getValue()));
            }
            baseMapper.updateById(userEntity);
        }
        return userEntity;
    }


    @Override
    public PageUtils selectUserPage(Integer page, Integer limit, String search, Integer sex, String platform, String sysPhone,
                                    Integer status, Integer member, String startTime, String endTime, String userName,
                                    String inviterCode, Integer isAuthentication, Integer isVip, Integer isAgent,Integer sysUser,
                                    String province,String city,String circleId,Integer isActivity,Integer isNotUserIssue,String email) {
        Page<UserEntity> pages = new Page<>(page, limit);
        return new PageUtils(baseMapper.selectUserPage(pages, search, sex, platform, sysPhone, status, member, startTime, endTime,
                userName, inviterCode, isAuthentication, isVip, isAgent,sysUser,province,city,circleId,isActivity,isNotUserIssue,email));
    }

    @Override
    public int queryInviterCount(String inviterCode) {
        return baseMapper.queryInviterCount(inviterCode);
    }

    @Override
    public int queryUserCount(int type, String date) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:ss:mm");
        if (date == null || date == "") {
            date = simpleDateFormat.format(new Date());
        }
        return baseMapper.queryUserCount(type, date);
    }

    @Override
    public int queryUserBySexCount(int type, String date, Integer sex) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:ss:mm");
        if (StringUtils.isEmpty(date)) {
            date = simpleDateFormat.format(new Date());
        }
        return baseMapper.queryUserBySexCount(type, date, sex);
    }


    @Override
    public int queryUserByPhoneCount(int type, String date) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:ss:mm");
        if (StringUtils.isEmpty(date)) {
            date = simpleDateFormat.format(new Date());
        }
        return baseMapper.queryUserByPhoneCount(type, date);
    }

    @Override
    public Double queryPayMoney(int type) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:ss:mm");
        String date = simpleDateFormat.format(new Date());
        return baseMapper.queryPayMoney(type, date);
    }

    @Override
    public IPage<Map<String, Object>> queryCourseOrder(Page<Map<String, Object>> iPage, int type, String date) {
        return baseMapper.queryCourseOrder(iPage, type, date);
    }

    @Override
    public int userMessage(String date, int type) {
        return baseMapper.userMessage(date, type);
    }


    @Override
    public void pushToSingle(String title, String content, String clientId) {
        try {
            if (StringUtils.isNotEmpty(clientId)) {
                UserEntity userEntity = baseMapper.selectOne(new QueryWrapper<UserEntity>().eq("clientid", clientId));
                GtApiConfiguration apiConfiguration = new GtApiConfiguration();
                //填写应用配置
                apiConfiguration.setAppId(commonInfoService.findOne(61).getValue());
                apiConfiguration.setAppKey(commonInfoService.findOne(60).getValue());
                apiConfiguration.setMasterSecret(commonInfoService.findOne(62).getValue());
                // 接口调用前缀，请查看文档: 接口调用规范 -> 接口前缀, 可不填写appId
                apiConfiguration.setDomain("https://restapi.getui.com/v2/");
                // 实例化ApiHelper对象，用于创建接口对象
                ApiHelper apiHelper = ApiHelper.build(apiConfiguration);
                // 创建对象，建议复用。目前有PushApi、StatisticApi、UserApi
                PushApi pushApi = apiHelper.creatApi(PushApi.class);
                //根据cid进行单推
                PushDTO<Audience> pushDTO = new PushDTO<Audience>();
                // 设置推送参数
                pushDTO.setRequestId(System.currentTimeMillis() + "");
                PushMessage pushMessage = new PushMessage();
                if (userEntity == null || userEntity.getSysPhone() == null || userEntity.getSysPhone() == 1) {
                    //安卓推送
                    GTNotification notification = new GTNotification();
                    pushDTO.setPushMessage(pushMessage);
                    // 配置通知栏图标
                    notification.setLogo(commonInfoService.findOne(19).getValue() + "/logo.png"); //配置通知栏图标，需要在客户端开发时嵌入，默认为push.png
                    // 配置通知栏网络图标
                    notification.setLogoUrl(commonInfoService.findOne(19).getValue() + "/logo.png");
                    notification.setTitle(title);
                    notification.setBody(content);
                    notification.setClickType("startapp");
                    notification.setUrl(commonInfoService.findOne(19).getValue());
                    notification.setChannelLevel("3");
                    pushMessage.setNotification(notification);
                } else {
                    pushMessage.setTransmission(title);
                    pushDTO.setPushMessage(pushMessage);
                    PushChannel pushChannel = new PushChannel();
                    IosDTO iosDTO = new IosDTO();
                    Aps aps = new Aps();
                    Alert alert = new Alert();
                    alert.setTitle(title);
                    alert.setBody(content);
                    aps.setAlert(alert);
                    aps.setSound("default");
                    iosDTO.setAps(aps);
                    pushChannel.setIos(iosDTO);
                    pushDTO.setPushChannel(pushChannel);
                }
                // 设置接收人信息
                Audience audience = new Audience();
                audience.addCid(clientId);
                pushDTO.setAudience(audience);
                // 进行cid单推
                ApiResult<Map<String, Map<String, String>>> apiResult = pushApi.pushToSingleByCid(pushDTO);
                if (apiResult.isSuccess()) {
                    // success
                    log.error("消息推送成功：" + apiResult.getData());
                } else {
                    // failed
                    log.error("消息推送成功失败：code:" + apiResult.getCode() + ", msg: " + apiResult.getMsg());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("消息推送异常：" + e.getMessage(), e);
        }
    }

    @Override
    public Result loginApp(String phone, String password, String openId) {
        //md5加密
        String pwd = DigestUtils.sha256Hex(password);
        QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", phone);
        UserEntity userEntity = baseMapper.selectOne(queryWrapper);
        if (userEntity == null) {
            //return Result.error("手机号未注册！");
            return Result.error("10116");
        }
        if (!userEntity.getPassword().equals(pwd)) {
            //return Result.error("密码不正确！");
            return Result.error("10117");
        }
        if (userEntity.getStatus().equals(2)) {
            //return Result.error("账号已被禁用，请联系客服处理！");
            return Result.error("10104");
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        userEntity.setUpdateTime(sdf.format(new Date()));
        if (StringUtils.isNotEmpty(openId)) {
            userEntity.setWxOpenId(openId);
        }
        baseMapper.updateById(userEntity);
        return getResult(userEntity);

    }

    // TODO
    @Transactional
    @Override
    public Result registApp(String userName, String phone, String password, String msg, String platform, String inviterCode,String groupId) {
        Msg msg1 = msgDao.findByPhoneAndCode(phone, msg);
        //校验短信验证码
        if (msg1 == null) {
            //return Result.error("验证码不正确");
            return Result.error("10102");
        }
        msgDao.deleteById(msg1.getId());
        //校验手机号是否存在
        UserEntity userInfo = queryByPhone(phone);
        if (userInfo != null) {
            //return Result.error("手机号已经被注册！");
            return Result.error("10138");

        } else {
            UserEntity userEntity = null;
            if (StringUtils.isEmpty(inviterCode)) {
                inviterCode = commonInfoService.findOne(88).getValue();
            }else {
                userEntity = queryByInvitationCode(inviterCode);
                if (userEntity == null) {
                    //return Result.error("邀请码不正确");
                    return Result.error("10139");
                }
            }
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String time = simpleDateFormat.format(new Date());
            userInfo = new UserEntity();
            userInfo.setPhone(phone);
            userInfo.setUserName(userName);
            //对密码进行MD5加密
            userInfo.setPassword(DigestUtils.sha256Hex(password));
            userInfo.setPlatform(platform);
            userInfo.setCreateTime(time);
            userInfo.setStatus(1);
            userInfo.setInviterCode(inviterCode);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            userInfo.setCreateTime(sdf.format(new Date()));
            userInfo.setInvitationCode(InvitationCodeUtil.toSerialCode());
            baseMapper.insert(userInfo);
            //设置自己邀请码
            baseMapper.updateById(userInfo);
            //给用户创建钱包
            UserMoney userMoney = new UserMoney();
            userMoney.setUserId(userInfo.getUserId());
            userMoney.setMoney(BigDecimal.valueOf(0));
            userMoneyDao.insert(userMoney);
            MessageInfo messageInfo = new MessageInfo();
            //messageInfo.setContent("恭喜您，账号注册成功！");
            //messageInfo.setTitle("系统通知");
            messageInfo.setState(String.valueOf(5));
            messageInfo.setUserName(userInfo.getUserName());
            messageInfo.setUserId(String.valueOf(userInfo.getUserId()));
            messageInfo.setCreateAt(sdf.format(new Date()));
            messageInfo.setIsSee("0");
            messageService.saveTranslation(messageInfo, "10108", null, "10110", null);
            if (ObjectUtil.isNotEmpty(userEntity)){
                inviteService.saveBody(userInfo.getUserId(), userEntity);
            }
            return getResult(userInfo);
        }

    }


    @Override
    public Result forgetPwd(String pwd, String phone, String msg) {
        try {
            Msg byPhoneAndCode = msgDao.findByPhoneAndCode(phone, msg);
            //校验短信验证码
            if (byPhoneAndCode == null) {
                //return Result.error("验证码不正确");
                return Result.error("10102");
            }
            UserEntity userByPhone = queryByPhone(phone);
            userByPhone.setPassword(DigestUtils.sha256Hex(pwd));
            msgDao.deleteById(byPhoneAndCode.getId());
            baseMapper.updateById(userByPhone);
            return Result.success();
        } catch (Exception e) {
            e.printStackTrace();
            //return Result.error("服务器内部错误");
            return Result.error("10057");
        }
    }

    @Override
    public Result takingOrdersMessage(Page<Map<String, Object>> iPage, Long type, String date) {
        //接单分析
        return Result.success().put("data", new PageUtils(baseMapper.takingOrdersMessage(iPage, type, date)));
    }

    @Override
    public Result selectUserByUserId(Long userId, Long byUserId) {
        UserEntity userEntity = baseMapper.selectUserByUserId(userId, byUserId);
        userEntity.setOpenId(null);
        userEntity.setZhiFuBao(null);
        userEntity.setZhiFuBaoName(null);
        userEntity.setWxImg(null);
        userEntity.setUserIp(null);
        userEntity.setIpAddress(null);
        userEntity.setPhone(null);
        userEntity.setPassword(null);
        int fans = userFollowService.count(new QueryWrapper<UserFollow>().eq("follow_user_id", userId));
        int attention = userFollowService.count(new QueryWrapper<UserFollow>().eq("user_id", userId));
        Integer goodCount = goodTalkRepository.selectGoodTalkCountByTalkUserId(userId);
        userEntity.setFans(fans);
        userEntity.setAttention(attention);
        userEntity.setGoodCount(goodCount);
        if(StringUtils.isNotEmpty(userEntity.getBirthday())){
            LocalDate birthDate = LocalDate.parse(userEntity.getBirthday(), DateTimeFormatter.ISO_LOCAL_DATE);;
            int age = calculateAge(birthDate);
            userEntity.setAge(age);
        }
        return Result.success().put("data",userEntity);
    }

    @Override
    public UserEntity selectUserEntityByUserId(Long userId, Long byUserId) {
        return baseMapper.selectUserByUserId(userId, byUserId);
    }

    @Override
    public int updateUserClientIdIsNull(String clientid) {
        return baseMapper.updateUserClientIdIsNull(clientid);
    }

    @Override
    public Result selectUserDetailsByUserId(Long userId,Long byUserId) {
        UserEntity userEntity = baseMapper.selectById(userId);
        userEntity.setOpenId(null);
        userEntity.setZhiFuBao(null);
        userEntity.setZhiFuBaoName(null);
        userEntity.setWxImg(null);
        userEntity.setUserIp(null);
        userEntity.setIpAddress(null);
        userEntity.setPhone(null);
        userEntity.setPassword(null);
        //粉丝  获赞  关注
        int fans = userFollowService.count(new QueryWrapper<UserFollow>().eq("follow_user_id", userId));
        int attention = userFollowService.count(new QueryWrapper<UserFollow>().eq("user_id", userId));
        Integer goodCount = goodTalkRepository.selectGoodTalkCountByTalkUserId(userId);
        userEntity.setFans(fans);
        userEntity.setAttention(attention);
        userEntity.setGoodCount(goodCount);
        if(StringUtils.isNotEmpty(userEntity.getBirthday())){
            LocalDate birthDate = LocalDate.parse(userEntity.getBirthday(), DateTimeFormatter.ISO_LOCAL_DATE);;
            int age = calculateAge(birthDate);
            userEntity.setAge(age);
        }
        return Result.success().put("data", userEntity);
    }

    @Override
    public Result selectUserDetails(UserEntity user, HttpServletRequest request) {
        /*if (user.getRate() == null) {
            user.setRate(new BigDecimal(commonInfoService.findOne(206).getValue()));
        }
        */

        String value2 = commonInfoService.findOne(209).getValue();
        if ("是".equals(value2)) {
            if (user.getRate() == null) {
                user.setRate(new BigDecimal(commonInfoService.findOne(206).getValue()));
            }
            if (user.getZhiRate() == null) {
                user.setZhiRate(new BigDecimal(commonInfoService.findOne(207).getValue()));
            }
            if (user.getFeiRate() == null) {
                user.setFeiRate(new BigDecimal(commonInfoService.findOne(208).getValue()));
            }
            if (user.getConsortiaGiftRate()==null){
                user.setConsortiaGiftRate(new BigDecimal(commonInfoService.findOne(945).getValue()));
            }
        }
        String format = DateUtils.formatY(new Date());
        //每日获取一次ip地址
        if (StringUtils.isEmpty(user.getRecentlyData()) || !format.equals(user.getRecentlyData())) {
            user.setRecentlyData(format);
            try {
                String ip = CusAccessObjectUtil.getIpAddrs(request);
                String ip1 = CusAccessObjectUtil.getIp(request);
                log.error("用户名：" + user.getUserName() + "------" + ip + ",,,," + ip1);
                String key = commonInfoService.findOne(807).getValue();
                JSONObject result = CusAccessObjectUtil.getAddress(ip, key);
                String country = result.getString("country");
                String prov = result.getString("prov");
                String city = result.getString("city");
                String isp = result.getString("isp");
                if("中国".equals(country)){
                    //如果为中国则不需要拼接国家
                    country="";
                }
                String address=country+prov+city+" "+isp;
                user.setUserIp(ip);
                user.setIpAddress(address);
                user.setProvince(prov);
                user.setCity(city);

                /*log.error("用户名：" + user.getUserName() + "------" + ip + ",,,," + ip1);
                String key = commonInfoService.findOne(807).getValue();
                JSONObject result = CusAccessObjectUtil.getAddress(ip, key);
                String country = result.getString("country");
                String prov = result.getString("prov");
                String city = result.getString("city");
                String isp = result.getString("isp");

                user.setUserIp(ip);
                user.setIpAddress(address);
                user.setProvince(prov);
                user.setCity(city);

                if("中国".equals(country)){
                    //如果为中国则不需要拼接国家
                    country="";
                }
                String address=country+prov+city+" "+isp;
                String[] privinces = {"北京市", "天津市", "河北省", "山西省", "内蒙古", "辽宁省", "吉林省", "黑龙江省", "上海市", "江苏省", "浙江省", "安徽省", "福建省", "江西省", "山东省", "河南省", "湖北省", "湖南省", "广东省", "广西", "海南省", "重庆市", "四川省", "贵州省", "云南省", "西藏", "陕西省", "甘肃省", "青海省", "宁夏", "新疆", "台湾省", "香港", "澳门"};
                //判断是否属于国内 再判断是否为高风险地区  如果是
                Integer china = 2, riskGrade = 2;
                for (String privince : privinces) {
                    if (address.startsWith(privince)) {
                        china = 1;
                        //如果是国内 在判断是否是风险地区
                        String value = commonInfoService.findOne(701).getValue();
                        String[] split = value.split(",");
                        if (StringUtils.isNotBlank(value)) {
                            for (String str : split) {
                                if (address.startsWith(str)) {
                                    riskGrade = 1;
                                    break;
                                }
                            }
                        }
                        break;
                    }
                }
                user.setUserIp(ip);
                user.setIpAddress(address);
                user.setProvince(prov);
                user.setCity(city);
                String value1 = commonInfoService.findOne(806).getValue();
                if ("是".equals(value1)) {
                    if (china == 2) {
                        user.setStatus(china);
                        Risk risk = new Risk();
                        risk.setUserId(user.getUserId());
                        risk.setContent("ip归属地为国外，已封号：" + address);
                        risk.setRiskType(1);
                        risk.setCreateTime(DateUtils.format(new Date()));
                        riskService.save(risk);
                    }

                    if (riskGrade == 1) {
                        user.setRisk(riskGrade);
                        Risk risk = new Risk();
                        risk.setUserId(user.getUserId());
                        risk.setContent("ip归属地为风险地区，已标记为风险账号：" + address);
                        risk.setRiskType(1);
                        risk.setCreateTime(DateUtils.format(new Date()));
                        riskService.save(risk);
                    }
                }*/

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        if(StringUtils.isNotEmpty(user.getBirthday())){
            LocalDate birthDate = LocalDate.parse(user.getBirthday(), DateTimeFormatter.ISO_LOCAL_DATE);;
            int age = calculateAge(birthDate);
            user.setAge(age);
        }

        baseMapper.updateById(user);
        user.setOpenId(null);
        user.setUserIp(null);
        user.setIpAddress(null);
        user.setPassword(null);
        int fans = userFollowService.selectFansCount(user.getUserId());
        int attention = userFollowService.selectMyFollowCount(user.getUserId());
        user.setFans(fans);
        user.setAttention(attention);
        return Result.success().put("data", user);
    }

    public static int calculateAge(LocalDate birthDate) {
        LocalDate currentDate = LocalDate.now();
        Period period = Period.between(birthDate, currentDate);
        return period.getYears();
    }

    @Override
    public Result selectUserByOrdersCount(Integer page, Integer limit) {
        return Result.success().put("data", new PageUtils(baseMapper.selectUserByOrdersCount(new Page<UserEntity>(page, limit))));
    }

    @Override
    public int userPlatform(String platform, String date, Integer type) {
        return baseMapper.userPlatform(platform, date, type);
    }

    @Override
    public Result selectUserByActivityUserId(Integer page, Integer limit, Long userId) {
        return Result.success().put("data", baseMapper.selectUserByActivityUserId(new Page<>(page, limit), userId));
    }

    @Override
    public Result selectTeamUserList(Integer page, Integer limit, String invitationCode, Integer type, Long userId) {
        return Result.success().put("data", new PageUtils(baseMapper.selectTeamUserList(new Page<>(page, limit), invitationCode, type, userId)));
    }

    @Override
    public Double selectOrdersMoneyCountByUserId(Long userId,Integer type) {
        return baseMapper.selectOrdersMoneyCountByUserId(userId,type);
    }

    @Override
    public Integer selectUserCountByInvitationCode(String invitationCode, Integer type) {
        return baseMapper.selectUserCountByInvitationCode(invitationCode, type);
    }

    @Override
    public int updateArea(UserEntity userEntity) {
        return baseMapper.updateArea(userEntity);


    }

    @Override
    public int updateRestrict(UserEntity userEntity) {

        return baseMapper.updateRestrict(userEntity);
    }

    @Override
    public List<SearchUserDTO> queryByContent(String content,Long loginUserId) {
        List<SearchUserDTO> searchUserDTOS = baseMapper.queryByContent(content);
        if(searchUserDTOS.size()>0){
            for (SearchUserDTO searchUserDTO : searchUserDTOS) {
                //搜索出来的用户id
                Long userId = searchUserDTO.getUserId();
                //校验我是否关注他
                if (ObjectUtil.isNull(loginUserId)){
                    searchUserDTO.setFollowTag(0);
                }else {
                    int i = userFollowService.queryCount(loginUserId, userId);
                    if (i>0){
                        searchUserDTO.setFollowTag(1);
                    }else {
                        searchUserDTO.setFollowTag(0);
                    }
                }
            }
        }
        return searchUserDTOS;
    }

    @Override
    public int queryTodayCount(String inviterCode, String todayTime) {
        int i = baseMapper.queryTodayInviterCount(inviterCode, todayTime);
        return i;
    }

    @Override
    public UserDTO querySysUserForRand() {
        UserDTO userDTO = baseMapper.querySysUserForRand();
        return userDTO;
    }

    @Override
    public List<UserEntity> queryUserList(String startTime, String endTime) {
        List<UserEntity> userEntities = baseMapper.queryAllList(startTime, endTime);
        return userEntities;
    }

    @Override
    public Result selectNearbyFriend(Integer page,Integer limit,String longitude,String latitude,
                                     Integer maxAge,Integer minAge,Integer maxDistance,Integer minDistance,Integer sex){
        return Result.success().put("data",new PageUtils(baseMapper.selectNearbyFriend(new Page<>(page,limit), longitude, latitude,
                maxAge,minAge,maxDistance,minDistance,sex)));
    }

    @Override
    public Result emailRegister(UserEntity userInfo) {
        Msg msg1 = msgDao.findByPhoneAndCode(userInfo.getEmail(), userInfo.getCode());
        //校验短信验证码
        if (msg1 == null) {
            //return Result.error("验证码不正确");
            return Result.error("10102");
        }
        msgDao.deleteById(msg1.getId());

        //校验手机号是否存在
        boolean emailExist = checkEmailExist(userInfo.getEmail());
        if (emailExist) {
            //return Result.error("手机号已经被注册！");
            return Result.error("10138");

        }

        UserEntity userEntity = null;
        String inviterCode = userEntity.getInviterCode();
        if (StringUtils.isBlank(inviterCode)) {
            inviterCode = commonInfoService.findOne(88).getValue();
        }else {
            userEntity = queryByInvitationCode(inviterCode);
            if (userEntity == null) {
                //return Result.error("邀请码不正确");
                return Result.error("10139");
            }
        }

        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String time = simpleDateFormat.format(new Date());
        userInfo = new UserEntity();
        userInfo.setEmail(userInfo.getEmail());
        userInfo.setUserName(userInfo.getUserName());
        //对密码进行MD5加密
        userInfo.setPassword(DigestUtils.sha256Hex(userInfo.getPassword()));
        userInfo.setPlatform(userInfo.getPlatform());
        userInfo.setCreateTime(time);
        userInfo.setStatus(1);
        userInfo.setInviterCode(inviterCode);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        userInfo.setCreateTime(sdf.format(new Date()));
        userInfo.setInvitationCode(InvitationCodeUtil.toSerialCode());
        baseMapper.insert(userInfo);
        //设置自己邀请码
        baseMapper.updateById(userInfo);
        //给用户创建钱包
        UserMoney userMoney = new UserMoney();
        userMoney.setUserId(userInfo.getUserId());
        userMoney.setMoney(BigDecimal.valueOf(0));
        userMoneyDao.insert(userMoney);
        MessageInfo messageInfo = new MessageInfo();
        //messageInfo.setContent("恭喜您，账号注册成功！");
        //messageInfo.setTitle("系统通知");
        messageInfo.setState(String.valueOf(5));
        messageInfo.setUserName(userInfo.getUserName());
        messageInfo.setUserId(String.valueOf(userInfo.getUserId()));
        messageInfo.setCreateAt(sdf.format(new Date()));
        messageInfo.setIsSee("0");
        messageService.saveTranslation(messageInfo, "10108", null, "10110", null);
        if (ObjectUtil.isNotEmpty(userEntity)){
            inviteService.saveBody(userInfo.getUserId(), userEntity);
        }

        return getResult(userEntity);
    }

    @Override
    public Result emailLogin(LoginForm form) {
        UserEntity userInfo = queryByEmail(form.getEmail());
        if (Objects.isNull(userInfo)) {
            return Result.error(201, "10115");
        }

        if(userInfo.getStatus().equals(2)){
            return Result.error(500,"10104");
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        userInfo.setUpdateTime(sdf.format(new Date()));
        baseMapper.updateById(userInfo);
        return getResult(userInfo);
    }

    @Override
    public Result emailSendMsg(String email, String state) {
        Integer sendCode = mailService.sendCodeI18n(email);

        Msg oldMsg = msgDao.findByPhone(email);
        if (Objects.nonNull(oldMsg)) {
            oldMsg.setCode(String.valueOf(sendCode));
            msgDao.updateById(oldMsg);
        } else {
            Msg msg = new Msg();
            msg.setPhone(email);
            msg.setCode(String.valueOf(sendCode));

            msgDao.insert(msg);
        }

        return Result.success("50205");
    }

    @Override
    public Result emailForgetPwd(String pwd, String email, String msg) {
        try {
            Msg byPhoneAndCode = msgDao.findByPhoneAndCode(email, msg);
            //校验短信验证码
            if (byPhoneAndCode == null) {
                return Result.error("10102");
            }

            msgDao.delete(new LambdaQueryWrapper<Msg>()
                    .eq(Msg::getPhone, email)
                    .eq(Msg::getCode, msg)
            );

            UserEntity user = this.getOne(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getEmail, email));
            if (Objects.isNull(user)) {
                throw new SqxException("10083");
            }
            user.setPassword(DigestUtils.sha256Hex(pwd));
            msgDao.deleteById(byPhoneAndCode.getId());
            baseMapper.updateById(user);
            return Result.success();
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("10057");
        }
    }

    private UserEntity queryByEmail(String email) {
        return this.getOne(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getEmail, email));
    }

    private boolean checkEmailExist(String email) {
        int count = this.count(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getEmail, email));

        return 0 < count;
    }

}
