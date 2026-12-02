package com.sqx.modules.app.controller.app;


import cn.hutool.extra.qrcode.QrCodeUtil;
import cn.hutool.extra.qrcode.QrConfig;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.github.wxpay.sdk.WXPayUtil;
import com.sqx.common.annotation.SysLog;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.dao.MsgDao;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.form.LoginForm;
import com.sqx.modules.app.service.IAppleService;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.app.utils.JwtUtils;
import com.sqx.modules.app.utils.UserConstantInterface;
import com.sqx.modules.app.utils.WxPhone;
import com.sqx.modules.common.entity.CommonInfo;
import com.sqx.modules.common.service.CommonInfoService;
import com.sqx.modules.utils.GoogleMapUtil;
import com.sqx.modules.utils.HttpClientUtil;
import com.sqx.modules.utils.InvitationCodeUtil;
import com.sqx.modules.utils.SenInfoCheckUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;
import weixin.popular.api.SnsAPI;
import weixin.popular.bean.sns.SnsToken;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * APP登录授权
 *
 */
@RestController
@RequestMapping("/app/Login")
@Api("APP登录接口")
@Slf4j
public class AppLoginController {
    @Autowired
    private UserService userService;
    @Autowired
    private IAppleService appleService;
    @Autowired
    private CommonInfoService commonInfoService;
    @Resource
    private QrConfig qrconig;
    @Autowired
    private MsgDao msgDao;
    @Autowired
    private JwtUtils jwtUtils;

    @GetMapping("/sysnUserInvitationCode")
    public Result sysnUserInvitationCode(){
        List<UserEntity> invitationCode = userService.list(new QueryWrapper<UserEntity>().isNull("invitation_code"));
        for(UserEntity userEntity:invitationCode){
            userEntity.setInvitationCode(InvitationCodeUtil.toSerialCode());
            userEntity.setPlatform("app");
            userService.updateById(userEntity);
        }
        return Result.success();
    }

    @ApiOperation("微信小程序登陆")
    @RequestMapping(value = "/wxLogin", method = RequestMethod.GET)
    @SysLog(value = "微信小程序登陆",type = "2")
    public Result wxLogin(@ApiParam("小程序code码") String code){
        return userService.wxLogin(code);
    }


    @ApiOperation("小程序登录新增或修改个人信息")
    @RequestMapping(value = "/insertWxUser", method = RequestMethod.POST)
    @SysLog(value = "小程序登录新增或修改个人信息",type = "2")
    public Result insertWxUser(@RequestBody UserEntity userInfo){
        return userService.wxRegister(userInfo);
    }

    @RequestMapping(value = "/dyLogin", method = RequestMethod.POST)
    @ApiOperation("抖音登录")
    @ResponseBody
    public Result dyLogin(String code,String anonymous_code) {
        return userService.dyLogin(code,anonymous_code);
    }

    @ApiOperation("抖音登录新增或修改个人信息")
    @RequestMapping(value = "/dyRegister", method = RequestMethod.POST)
    public Result dyRegister(@RequestBody UserEntity userInfo){
        return userService.dyRegister(userInfo);
    }

    @RequestMapping(value = "/appleLogin", method = RequestMethod.GET)
    @ApiOperation("苹果登陆获取appleUserId")
    @SysLog(value = "苹果登陆获取appleUserId",type = "2")
    public Result loginVerify(@RequestParam("identityToken") String identityToken) {
        try {
            log.info("苹果token：{}", identityToken);
            JSONObject jsonObject = JSON.parseObject(identityToken);
            JSONObject userInfo = jsonObject.getJSONObject("userInfo");
            String identityTokens = userInfo.getString("identityToken");
            return appleService.getAppleUserInfo(identityTokens);
        } catch (Exception e) {
            log.error("苹果token校验失败：{}", identityToken, e);
            return Result.error("10084");
        }
    }


    @ApiOperation("苹果登录")
    @RequestMapping(value = "/insertAppleUser", method = RequestMethod.GET)
    @SysLog(value = "苹果登录",type = "2")
    public Result insertAppleUser(@RequestParam String appleId){
        return userService.iosRegister(appleId);
    }

    @RequestMapping(value = "/iosBindMobile", method = RequestMethod.POST)
    @ApiOperation("苹果登录绑定手机号")
    @ResponseBody
    @SysLog(value = "苹果登录绑定手机号",type = "2")
    public Result iosBindMobile(@RequestParam String phone,@RequestParam String code,@RequestParam String appleId,@RequestParam String platform,@RequestParam Integer sysPhone) {
        return userService.iosBindMobile(phone, code, appleId, platform, sysPhone);
    }


    @RequestMapping(value = "/wxAppLogin", method = RequestMethod.POST)
    @ApiOperation("微信APP登录")
    @ResponseBody
    @SysLog(value = "微信APP登录",type = "2")
    public Result wxAppLogin(@RequestParam String wxOpenId,@RequestParam String token) {
        return userService.wxAppLogin(wxOpenId,token);
    }


    @RequestMapping(value = "/wxBindMobile", method = RequestMethod.POST)
    @ApiOperation("微信登录绑定手机号")
    @ResponseBody
    @SysLog(value = "微信登录绑定手机号",type = "2")
    public Result wxBindMobile(@RequestParam String phone,@RequestParam String code,@RequestParam String wxOpenId,@RequestParam String token,@RequestParam String platform,@RequestParam Integer sysPhone) {
        return userService.wxBindMobile(phone, code, wxOpenId, token, platform, sysPhone);
    }

    @ApiOperation("用户端openid登录呢")
    @RequestMapping(value = "/openid/login", method = RequestMethod.GET)
    @ResponseBody
    @SysLog(value = "用户端openid登录呢",type = "2")
    public Result loginByOpenId(@RequestParam String openId) {
        return userService.loginByOpenId(openId);
    }


    @PostMapping("/phoneLogin")
    @ApiOperation("手机号一键登录")
    @ResponseBody
    @SysLog(value = "手机号一键登录",type = "2")
    public Result phoneLogin(String phone){
        return userService.phoneLogin(phone);
    }


    @PostMapping("/bindMobile")
    @ApiOperation("手机号一键登录")
    @ResponseBody
    @SysLog(value = "手机号一键登录",type = "2")
    public Result bindMobile(String phone,String password,String platform, Integer sysPhone,String inviterCode){
        return userService.bindMobile(phone,password, platform, sysPhone, inviterCode);
    }

    @RequestMapping(value = "/registerCode", method = RequestMethod.POST)
    @ApiOperation("app或h5注册或登录")
    @ResponseBody
    @SysLog(value = "app或h5注册或登录",type = "2")
    public Result registerCode( String phone, String msg,String platform, Integer sysPhone,String openId,String inviterCode) {
        return userService.registerCode(phone,msg,platform,sysPhone,openId,inviterCode);
    }

    @ApiOperation("用户端发送验证码")
    @RequestMapping(value = "/sendMsg/{phone}/{state}", method = RequestMethod.GET)
    @ResponseBody
    @SysLog(value = "用户端发送验证码",type = "2")
    public Result sendMsg(@PathVariable String phone, @PathVariable String state) {
        return userService.sendMsg(phone, state);
    }

    @ApiOperation("解密手机号")
    @RequestMapping(value = "/selectPhone",method = RequestMethod.POST)
    @SysLog(value = "解密手机号",type = "2")
    public Result getPhoneNumberBeanS5(@RequestBody WxPhone wxPhone) {
        return UserConstantInterface.decryptS5(wxPhone.getDecryptData(), wxPhone.getKey(), wxPhone.getIv());
    }
    @ApiParam("登录app")
    @RequestMapping(value = "/loginApp",method = RequestMethod.POST)
    @SysLog(value = "登录app",type = "2")
    public  Result loginApp(String phone,String password,String openId){
        return userService.loginApp(phone,password,openId);
    }
    @CrossOrigin
    @ApiParam("注册app")
    @RequestMapping(value = "/registApp",method = RequestMethod.POST)
    @SysLog(value = "注册app",type = "2")
    public  Result registApp(@RequestParam String userName,@RequestParam String phone,@RequestParam String password,String msg,@RequestParam String platform,String inviterCode,String groupId){
       return userService.registApp(userName,phone,password,msg,platform,inviterCode,groupId);
    }

    @ApiOperation("用户端忘记密码")
    @RequestMapping(value = "/forgetPwd", method = RequestMethod.POST)
    @ResponseBody
    @SysLog(value = "用户端忘记密码",type = "2")
    public Result forgetPwd(String pwd, String phone, String msg) {
        return userService.forgetPwd(pwd, phone, msg);
    }

    @GetMapping("/selectCity")
    @ApiOperation("根据经纬度获取城市")
    public Result selectCity(HttpServletRequest request, String lat, String lng) {
        String languageType = request.getHeader(HttpHeaders.ACCEPT_LANGUAGE);

        log.info("lat："+lat+",lng:"+lng);
        String way = commonInfoService.findOne(414).getValue();
        if("1".equals(way)){
            CommonInfo one = commonInfoService.findOne(217);
            String url = "https://apis.map.qq.com/ws/geocoder/v1/";
            Map<String, String> maps = new HashMap<>();
            maps.put("location", lat + "," + lng);
            maps.put("key", one.getValue());
            String data = HttpClientUtil.doGet(url, maps);
            JSONObject jsonObject = JSON.parseObject(data);
            String status = jsonObject.getString("status");
            if ("0".equals(status)) {
                JSONObject result = jsonObject.getJSONObject("result");
                JSONObject adInfo = result.getJSONObject("ad_info");
                return Result.success().put("data", adInfo);
            } else {
                log.error("转换失败！！！原因:" + jsonObject.getString("message"));
            }
            return Result.error("10088");
        }else if ("2".equals(way)){
            String value = commonInfoService.findOne(415).getValue();
            String url="http://api.tianditu.gov.cn/geocoder";
            Map<String,String> param=new HashMap<>();
            JSONObject postStr=new JSONObject();
            postStr.put("lon",lng);
            postStr.put("lat",lat);
            postStr.put("ver","1");
            param.put("postStr",postStr.toJSONString());
            param.put("type","geocode");
            param.put("tk",value);
            String s = HttpClientUtil.doGet(url,param);
            log.info("天地图返回值："+s);
            JSONObject jsonObject = JSONObject.parseObject(s);
            String status = jsonObject.getString("status");
            if("0".equals(status)){
                JSONObject result = jsonObject.getJSONObject("result");
                JSONObject addressComponent = result.getJSONObject("addressComponent");
                String province = addressComponent.getString("province");
                String city = addressComponent.getString("city");
                String county = addressComponent.getString("county");
                if(StringUtils.isEmpty(city)){
                    if("新疆维吾尔自治区".equals(province) || "台湾省".equals(province)){
                        city = addressComponent.getString("county");
                    }else{
                        city = addressComponent.getString("province");
                    }
                }
                JSONObject jsonObject1=new JSONObject();
                jsonObject1.put("province",province);
                jsonObject1.put("city",city);
                jsonObject1.put("district",county);
                return Result.success().put("data", jsonObject1);
            }
            return Result.error("10088");
        } else if ("3".equals(way)) {
            // 谷歌地图
            CommonInfo keyCommonInfo = commonInfoService.findOne(416);
            String key = keyCommonInfo.getValue();
            Map<String, String> addressMap = GoogleMapUtil.getGenCode(lat, lng, languageType, key);

            return Result.success().put("data", addressMap);
        }

        return Result.error();
    }


    @GetMapping("/selectAddress")
    @ApiOperation("根据经纬度获取详细地址")
    public Result selectAddress(HttpServletRequest request, String lat, String lng) {
        String languageType = request.getHeader(HttpHeaders.ACCEPT_LANGUAGE);

        String way = commonInfoService.findOne(414).getValue();
        if("1".equals(way)){
            CommonInfo one = commonInfoService.findOne(217);
            String url = "https://apis.map.qq.com/ws/geocoder/v1/";
            Map<String, String> maps = new HashMap<>();
            maps.put("location", lat + "," + lng);
            maps.put("key", one.getValue());
            String data = HttpClientUtil.doGet(url, maps);
            JSONObject jsonObject = JSON.parseObject(data);
            String status = jsonObject.getString("status");
            if ("0".equals(status)) {
                JSONObject result = jsonObject.getJSONObject("result");
                JSONObject adInfo = result.getJSONObject("ad_info");
                return Result.success().put("data", result);
            } else {
                log.error("转换失败！！！原因:" + jsonObject.getString("message"));
            }
            return Result.error("10088");
        }else if("2".equals(way)){
            String value = commonInfoService.findOne(415).getValue();
            String url="http://api.tianditu.gov.cn/geocoder";
            Map<String,String> param=new HashMap<>();
            JSONObject postStr=new JSONObject();
            postStr.put("lon",lng);
            postStr.put("lat",lat);
            postStr.put("ver","1");
            param.put("postStr",postStr.toJSONString());
            param.put("type","geocode");
            param.put("tk",value);
            String s = HttpClientUtil.doGet(url,param);
            JSONObject jsonObject = JSONObject.parseObject(s);
            String status = jsonObject.getString("status");
            if("0".equals(status)){
                JSONObject result = jsonObject.getJSONObject("result");
                JSONObject addressComponent = result.getJSONObject("addressComponent");
                String province = addressComponent.getString("province");
                String city = addressComponent.getString("city");
                if(StringUtils.isEmpty(city)){
                    if("新疆维吾尔自治区".equals(province) || "台湾省".equals(province)){
                        city = addressComponent.getString("county");
                    }else{
                        city = addressComponent.getString("province");
                    }
                }
                addressComponent.put("city",city);
                return Result.success().put("data", result);
            }
            return Result.error("10088");
        } else if ("3".equals(way)) {
            // 谷歌地图
            CommonInfo keyCommonInfo = commonInfoService.findOne(416);
            String key = keyCommonInfo.getValue();
            Map<String, String> addressMap = GoogleMapUtil.getGenCode(lat, lng, languageType, key);

            return Result.success().put("data", addressMap);
        }

        return Result.error();
    }



    @GetMapping("/getOpenId")
    @ApiOperation("公众号根据code换取openId")
    public Result getOpenId(String code,Long userId) {
        try {
            //微信appid
            CommonInfo one = commonInfoService.findOne(5);
            //微信秘钥
            CommonInfo two = commonInfoService.findOne(21);
            SnsToken snsToken = SnsAPI.oauth2AccessToken(one.getValue(), two.getValue(), code);
            String openid = snsToken.getOpenid();
            return Result.success().put("data",openid);
        } catch (Exception e) {
            throw new RuntimeException("GET_OPENID_FAIL");
        }

    }


    @GetMapping("/bindOpenId")
    @ApiOperation("用户绑定公众号openId")
    @SysLog(value = "用户绑定公众号openId",type = "2")
    public Result bindOpenId(Long userId,String openId){
        UserEntity userEntity=new UserEntity();
        userEntity.setUserId(userId);
        userEntity.setOpenId(openId);
        userService.updateById(userEntity);
        return Result.success();
    }

    @PostMapping("/wxJsApi")
    @ApiOperation("微信公众号jsapi调用参数")
    public Result wxJsApi(@RequestBody JSONObject jsonObject){
        String url = jsonObject.getString("url");

        /**
         * appId: '', // 必填，公众号的唯一标识
         *   timestamp: , // 必填，生成签名的时间戳
         *   nonceStr: '', // 必填，生成签名的随机串
         *   signature: '',// 必填，签名
         */
        String timestamp=(System.currentTimeMillis() / 1000) + "";
        String nonceStr = WXPayUtil.generateNonceStr();

        Map<String,String> result=new HashMap<>();
        result.put("appId",commonInfoService.findOne(5).getValue());
        result.put("timestamp",timestamp);
        result.put("nonceStr", nonceStr);
        //参与签名的字段包括noncestr（随机字符串）, 有效的jsapi_ticket, timestamp（时间戳）, url
        String sign="jsapi_ticket="+ SenInfoCheckUtil.getJsapi_ticket() +"&noncestr="+nonceStr+"&timestamp="+timestamp+"&url="+url;
        result.put("signature", DigestUtils.sha1Hex(sign));
        return Result.success().put("data",result);
    }



    @GetMapping("/insertQrCode")
    @ApiOperation("生成二维码")
    public void selectQrCode(String content, HttpServletResponse servletResponse) throws Exception{
        qrconig.setBackColor(new Color(143,100,244).getRGB());
        qrconig.setForeColor(new Color(33,40,49).getRGB());
        QrCodeUtil.generate(content,qrconig,"png",servletResponse.getOutputStream());
    }

    @RequestMapping(value = "/emailRegister", method = RequestMethod.POST)
    @ApiOperation("邮箱注册")
    @ResponseBody
    public Result emailRegister(UserEntity userInfo) {
        return userService.emailRegister(userInfo);
    }

    @PostMapping("emailLogin")
    @ApiOperation("邮箱登录")
    public Result emailLogin(@RequestBody LoginForm form){
        return userService.emailLogin(form);
    }

    @ApiOperation("邮箱发送验证码")
    @RequestMapping(value = "/emailSendMsg", method = RequestMethod.GET)
    @ResponseBody
    public Result emailSendMsg(String email, String state) {
        return userService.emailSendMsg(email, state);
    }

    @ApiOperation("用户端邮箱忘记密码")
    @RequestMapping(value = "/emailForgetPwd", method = RequestMethod.POST)
    @ResponseBody
    public Result emailForgetPwd(String pwd, String email, String msg) {
        return userService.emailForgetPwd(pwd, email, msg);
    }
}
