package com.sqx.modules.app.controller.app;


import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sqx.common.annotation.SysLog;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.app.annotation.LoginUser;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.service.AppService;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.configI18n.service.impl.ConfigI18nCacheService;
import com.sqx.modules.user.entity.UserIssue;
import com.sqx.modules.user.service.UserIssueService;
import com.sqx.modules.utils.BaiDuUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * APP登录授权
 */
@Slf4j
@RestController
@RequestMapping("/app/user")
@Api(value = "APP管理", tags = {"APP管理"})
public class AppController {

    @Autowired
    private UserService userService;
    @Autowired
    private AppService appService;
    @Autowired
    private UserIssueService userIssueService;
    @Autowired
    private ConfigI18nCacheService configI18nCacheService;



    @Login
    @PostMapping("/auditContent")
    @ApiOperation("审核内容")
    public Result auditContent(String content){
        String trim = content.trim();
        if(StringUtils.isEmpty(trim)){
            return Result.error(501,"10075");
        }
        JSONObject jsonObject = BaiDuUtils.auditBaiDuText(content);
        if(jsonObject==null){
            return Result.error("10076");
        }
        log.error("百度云审核活动名称返回值："+jsonObject.toJSONString());
        String conclusionType = jsonObject.getString("conclusionType");
        if(!"1".equals(conclusionType)){
            JSONArray data = jsonObject.getJSONArray("data");
            JSONArray hits = data.getJSONObject(0).getJSONArray("hits");
            JSONArray words = hits.getJSONObject(0).getJSONArray("words");
            if(words.size()>0){
                String string = words.getString(0);
                String value = configI18nCacheService.getConfigI18nValueFromCache("10140");
                return Result.error(value + string);
            }else{
                return Result.error("10078");
            }
        }
        return Result.success();
    }


    @Login
    @PostMapping("/updateUserCity")
    @ApiOperation("修改用户定位")
    @SysLog(value = "修改用户定位",type = "1")
    public Result updateUserCity(@LoginUser UserEntity user, String city,String province) {
        user.setCity(city);
        user.setProvince(province);
        userService.updateById(user);
        return Result.success();
    }

    @Login
    @PostMapping("/updateOnLine")
    @ApiOperation("修改在线状态")
    public Result updateOnLine(@LoginUser UserEntity user, Integer onLine) {
        user.setOnLine(onLine);
        userService.updateById(user);
        return Result.success();
    }

    @Login
    @PostMapping("/updateSendMsg")
    @ApiOperation("修改是否接受消息推送")
    public Result updateSendMsg(@LoginUser UserEntity user,Integer isSendMsg){
        user.setIsSendMsg(isSendMsg);
        userService.updateById(user);
        return Result.success();
    }


    @Login
    @RequestMapping(value = "/updatePwd", method = RequestMethod.POST)
    @ResponseBody
    @ApiOperation("用户端修改密码")
    public Result updatePwd(@LoginUser UserEntity user, String pwd, String oldPwd) {
        if (!user.getPassword().equals(DigestUtils.sha256Hex(oldPwd))) {
            return Result.error("10079");
        }
        if (pwd.equals(oldPwd)) {
            return Result.error("10080");
        }
        user.setPassword(DigestUtils.sha256Hex(pwd));
        userService.updateById(user);
        return Result.success();
    }

    @Login
    @RequestMapping(value = "/updatePhone", method = RequestMethod.POST)
    @ApiOperation("用户端换绑手机号")
    @ResponseBody
    @SysLog(value = "用户端换绑手机号",type = "2")
    public Result updatePhone(@RequestAttribute("userId") Long userId, @RequestParam String phone, @RequestParam String msg) {
        return userService.updatePhone(phone, msg, userId);
    }

    @Login
    @RequestMapping(value = "/updateUser", method = RequestMethod.POST)
    @ApiOperation("用户修改个人信息")
    @ResponseBody
    @SysLog(value = "用户修改个人信息",type = "2")
    public Result updateUser(@RequestBody UserEntity userEntity,@RequestAttribute("userId") Long userId) {
        /*userEntity.setUserId(userId);
        if(StringUtils.isNotEmpty(userEntity.getPhone())){
            UserEntity userEntity1 = userService.queryByPhone(userEntity.getPhone());
            if(userEntity1!=null && !userEntity1.getUserId().equals(userEntity.getUserId())){
                return Result.error("手机号已被其他账号绑定！");
            }
        }*/
        //头像 昵称  年龄 性别 电话
        /*if(StringUtils.isBlank(userEntity.getPhone())){
            return Result.error("请授权手机号");
        }
        if(StringUtils.isBlank(userEntity.getAvatar())){
            return Result.error("请上传头像");
        }
        if(StringUtils.isBlank(userEntity.getUserName()) || "微信用户".equals(userEntity.getUserName())){
            return Result.error("请修改昵称");
        }
        if(userEntity.getSex()==null || userEntity.getSex()==0){
            return Result.error("请选择性别");
        }
        if(userEntity.getAge()==null || userEntity.getAge()==0){
            return Result.error("请填写年龄");
        }*/

        StringBuilder stringBuilder=new StringBuilder();
        if(StringUtils.isNotEmpty(userEntity.getUserName())){
            stringBuilder.append(userEntity.getUserName());
        }
        if(StringUtils.isNotEmpty(userEntity.getContent())){
            stringBuilder.append(userEntity.getContent());
        }

        if(StringUtils.isNotEmpty(stringBuilder.toString())){
            JSONObject jsonObject = BaiDuUtils.auditBaiDuText(stringBuilder.toString());
            if(jsonObject==null){
                return Result.error("10081");
            }
            log.error("百度云审核用户信息返回值："+jsonObject.toJSONString());
            String conclusionType = jsonObject.getString("conclusionType");
            if(!"1".equals(conclusionType)){
                JSONArray data = jsonObject.getJSONArray("data");
                JSONArray hits = data.getJSONObject(0).getJSONArray("hits");
                JSONArray words = hits.getJSONObject(0).getJSONArray("words");
                if(words.size()>0){
                    String string = words.getString(0);
                    String value = configI18nCacheService.getConfigI18nValueFromCache("10216");
                    //return Result.error("填写内容不合规，关键词："+string);
                    return Result.error(value+string);
                }else{
                    return Result.error("10082");
                }
            }
        }

        userEntity.setUserId(userId);
        if(StringUtils.isNotEmpty(userEntity.getUserName())){
            userIssueService.update(null, Wrappers.<UserIssue>lambdaUpdate()
                    .eq(UserIssue::getUserName, userEntity.getUserName())
                    .set(UserIssue::getUserId, userEntity.getUserId()));
        }
        userService.updateById(userEntity);

        return Result.success();
    }

    @Login
    @RequestMapping(value = "/updateUserImageUrl", method = RequestMethod.POST)
    @ApiOperation("用户修改头像")
    @ResponseBody
    @SysLog(value = "用户修改头像",type = "2")
    public Result updateUserImageUrl(@LoginUser UserEntity user, String avatar) {
        user.setAvatar(avatar);
        userService.updateById(user);
        return Result.success();
    }

    @Login
    @RequestMapping(value = "/updateUserName", method = RequestMethod.POST)
    @ApiOperation("用户修改昵称")
    @ResponseBody
    @SysLog(value = "用户修改昵称",type = "2")
    public Result updateUserName(@LoginUser UserEntity user, String userName) {
        user.setUserName(userName);
        userService.updateById(user);
        return Result.success();
    }

    @Login
    @RequestMapping(value = "/selectUserById", method = RequestMethod.GET)
    @ApiOperation("获取用户详细信息")
    @ResponseBody
    public Result selectUserById(@LoginUser UserEntity user, HttpServletRequest request) {
        return userService.selectUserDetails(user, request);
    }


    @RequestMapping(value = "/selectNewApp", method = RequestMethod.GET)
    @ApiOperation("升级检测")
    @ResponseBody
    public Result selectNewApp() {
        return Result.success().put("data", appService.selectNewApp());
    }

    @RequestMapping(value = "/updateClientId", method = RequestMethod.POST)
    @ApiOperation("用户端绑定消息推送clientId")
    @ResponseBody
    @Login
    public Result updateClientId(String clientId,@RequestAttribute Long userId,Integer sysPhone) {
        UserEntity userEntity = userService.getById(userId);
        if (userEntity != null) {
            //检查是否有其他用户设置这个clientId 如果有 则清除其他用户
            userService.updateUserClientIdIsNull(clientId);
            userEntity.setClientid(clientId);
            userEntity.setSysPhone(sysPhone);
            userService.updateById(userEntity);
            return Result.success();
        }
        return Result.error("10083");
    }

    @GetMapping("/selectUserByUserId")
    @ApiOperation("查看用户信息")
    @ResponseBody
    @Login
    public Result selectUserByUserId(@LoginUser UserEntity user,Long userId){
        return userService.selectUserByUserId(userId,user.getUserId());
    }

    @GetMapping("/selectUserDetailsByUserId")
    @ApiOperation("查询用户主页信息")
    @ResponseBody
    public Result selectUserDetailsByUserId(Long userId,Long byUserId){
        return userService.selectUserDetailsByUserId(userId,byUserId);
    }

    @GetMapping("/selectUserByOrdersCount")
    @ApiOperation("根据接单数量进行排序")
    public Result selectUserByOrdersCount(Integer page,Integer limit){
        return userService.selectUserByOrdersCount(page, limit);
    }


    @Login
    @ApiOperation("通过手机号查询用户")
    @GetMapping("getUserByPhone")
    public Result getUserByPhone(String phone){
        UserEntity userEntity = userService.queryByPhone(phone);
        return Result.success().put("data",userEntity);
    }

    @GetMapping("/selectNearbyFriend")
    @ApiOperation("查找附近好友")
    public Result selectNearbyFriend(Integer page,Integer limit,String longitude,String latitude,
                                     Integer maxAge,Integer minAge,Integer maxDistance,Integer minDistance,Integer sex){
        if(maxDistance!=null && maxDistance>0){
            maxDistance=maxDistance*1000;
        }
        return userService.selectNearbyFriend(page, limit, longitude, latitude, maxAge, minAge, maxDistance, minDistance,sex);
    }

}
