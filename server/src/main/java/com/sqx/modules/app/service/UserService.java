package com.sqx.modules.app.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.common.utils.PageUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.entity.dto.SearchUserDTO;
import com.sqx.modules.app.entity.dto.UserDTO;
import com.sqx.modules.app.form.LoginForm;
import com.sqx.modules.sys.entity.SysUserEntity;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 用户
 *
 * @author fang
 * @date 2021/2/27
 */
public interface UserService extends IService<UserEntity> {


    Result insertUserList(List<UserEntity> userEntityList, SysUserEntity sysUserEntity);

    int updateUserConsortiaIsNullByConsortiaId(Long consortiaId);

    int updateUserConsortiaIsNullByUserId(Long userId);


    Result selectConsortiaPersonList(Integer page, Integer limit, String userName, String phone, Long consortiaId);

    /**
     * 根据手机号查询用户
     *
     * @param phone 手机号
     * @return
     */
    UserEntity queryByPhone(String phone);

    UserEntity queryBySystemPhone();

    /**
     * 根据小程序微信openId查询用户
     *
     * @param openId 微信小程序openId
     * @return
     */
    UserEntity queryByOpenId(String openId);

    /**
     * 根据微信APP openId查询用户
     *
     * @param openId 微信APP openId
     * @return
     */
    UserEntity queryByWxOpenId(String openId);

    /**
     * 根据userId查询用户
     *
     * @param userId userId
     * @return
     */
    UserEntity queryByUserId(Long userId);

    UserEntity queryByInvitationCode(String invitationCode);

    /**
     * 根据用户appleId查询用户
     *
     * @param appleId
     * @return
     */
    UserEntity queryByAppleId(String appleId);

    UserEntity queryByDyOpenId(String dyOpenId);

    Result wxLogin(String code);

    /**
     * 注册或更新用户信息
     *
     * @param userInfo1 用户信息
     * @return 用户信息
     */
    Result wxRegister(UserEntity userInfo1);

    Result dyLogin(String code,String anonymous_code);

    Result dyRegister(UserEntity userInfo1);

    /**
     * 注册或更新用户信息
     *
     * @param appleId 苹果账号id
     * @return 用户信息
     */
    Result iosRegister(String appleId);

    /**
     * 发送验证码
     *
     * @param phone 手机号
     * @param state 验证码类型
     * @return
     */
    Result sendMsg(String phone, String state);

    Result sendMsg(String phone, String state, String code);

    /**
     * 绑定手机号
     *
     * @param phone 手机号
     * @param code  验证码
     * @return
     */
    Result wxBindMobile(String phone, String code, String wxOpenId, String token, String platform, Integer sysPhone);

    /**
     * @param phone
     * @param code
     * @param appleId
     * @param platform
     * @param sysPhone
     * @return
     */
    Result iosBindMobile(String phone, String code, String appleId, String platform, Integer sysPhone);

    /**
     * 换绑手机号
     *
     * @param phone  手机号
     * @param msg    验证码
     * @param userId 用户id
     * @return
     */
    Result updatePhone(String phone, String msg, Long userId);

    /**
     * 登录token
     *
     * @param user 用户信息
     * @return
     */
    Result getResult(UserEntity user);


    Result phoneLogin(String phone);

    Result bindMobile(String phone,String password,String platform, Integer sysPhone,String inviterCode);


    /**
     * app注册或h5注册
     *
     * @param phone    手机号
     * @param msg      验证按
     * @param platform 来源 app  h5
     * @return
     */
    Result registerCode(String phone, String msg, String platform, Integer sysPhone, String openId, String inviterCode);


    Result loginByOpenId(String openId);


    Result wxAppLogin(String wxOpenId, String token);


    /**
     * app或h5登录
     *
     * @param phone 手机号
     * @param pwd   密码
     * @return
     */
    Result login(String phone, String pwd);


    /**
     * 根据 code 获取openId
     *
     * @param code
     * @param userId
     * @return
     */
    Result getOpenId(String code, Long userId);


    /**
     * 根据用户id查询用户
     *
     * @param userId 用户id
     * @return
     */
    UserEntity selectUserById(Long userId);

    void pushToSingle(String title, String content, String clientId);

    PageUtils selectUserPage(Integer page, Integer limit, String search, Integer sex, String platform, String sysPhone, Integer status,
                             Integer member, String startTime, String endTime, String userName, String inviterCode, Integer isAuthentication,
                             Integer isVip, Integer isAgent,Integer sysUser,String province,String city,String circleId,Integer isActivity,Integer isNotUserIssue,String email);

    int queryInviterCount(String inviterCode);

    int queryUserCount(int type, String date);

    int queryUserBySexCount(int type, String date, Integer sex);

    int queryUserByPhoneCount(int type, String date);

    Double queryPayMoney(int type);

    IPage<Map<String, Object>> queryCourseOrder(Page<Map<String, Object>> iPage, int type, String date);

    int userMessage(String date, int type);

    Result loginApp(String phone, String password, String openId);

    Result registApp(String userName, String phone, String password, String msg, String platform, String inviterCode,String groupId);

    Result takingOrdersMessage(Page<Map<String, Object>> iPage, Long type, String date);

    Result forgetPwd(String pwd, String phone, String msg);

    Result selectUserByUserId(Long userId, Long byUserId);

    UserEntity selectUserEntityByUserId(Long userId, Long byUserId);

    int updateUserClientIdIsNull(String clientid);

    Result selectUserDetailsByUserId(Long userId,Long byUserId);

    Result selectUserDetails(UserEntity user, HttpServletRequest request);

    Result selectUserByOrdersCount(Integer page, Integer limit);

    int userPlatform(String platform, String date, Integer type);

    Result selectUserByActivityUserId(Integer page, Integer limit, Long userId);

    Result selectTeamUserList(Integer page, Integer limit, String invitationCode, Integer type, Long userId);

    Double selectOrdersMoneyCountByUserId(Long userId,Integer type);

    Integer selectUserCountByInvitationCode(String invitationCode, Integer type);

    int updateArea(UserEntity userEntity);

    int updateRestrict(UserEntity userEntity);

    List<SearchUserDTO> queryByContent(String content,Long loginUserId);

    int queryTodayCount(String inviterCode,String todayTime);

    UserDTO querySysUserForRand();

    List<UserEntity> queryUserList(String startTime,String endTime);

    Result selectNearbyFriend(Integer page,Integer limit,String longitude,String latitude,
                              Integer maxAge,Integer minAge,Integer maxDistance,Integer minDistance,Integer sex);

    Result emailRegister(UserEntity userInfo);

    Result emailLogin(LoginForm form);

    Result emailSendMsg(String email, String state);

    Result emailForgetPwd(String pwd, String email, String msg);
}
