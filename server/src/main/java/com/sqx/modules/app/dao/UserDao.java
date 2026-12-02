package com.sqx.modules.app.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.entity.dto.SearchUserDTO;
import com.sqx.modules.app.entity.dto.UserDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 用户
 */
@Mapper
public interface UserDao extends BaseMapper<UserEntity> {


    IPage<UserEntity> selectUserPage(@Param("page") Page<UserEntity> page, @Param("search") String search, @Param("sex") Integer sex,
                                     @Param("platform") String platform, @Param("sysPhone")String sysPhone, @Param("status") Integer status,
                                     @Param("member")Integer member, @Param("startTime")String startTime, @Param("endTime")String endTime,
                                     @Param("userName")String userName, @Param("inviterCode")String inviterCode,
                                     @Param("isAuthentication") Integer isAuthentication, @Param("isVip") Integer isVip,
                                     @Param("isAgent") Integer isAgent,@Param("sysUser") Integer sysUser,
                                     @Param("province") String province,@Param("city") String city,@Param("circleId") String circleId,
                                     @Param("isActivity") Integer isActivity,@Param("isNotUserIssue") Integer isNotUserIssue,
                                     @Param("email") String email
    );

    int queryInviterCount(@Param("inviterCode") String inviterCode);

    int queryUserCount(@Param("type") int type, @Param("date") String date);

    int queryUserBySexCount(@Param("type") int type, @Param("date") String date,@Param("sex") Integer sex);

    int queryUserByPhoneCount(@Param("type") int type, @Param("date") String date);

    Double queryPayMoney(@Param("type") int type, @Param("date") String date);

    IPage<Map<String, Object>> queryCourseOrder(Page iPage, @Param("type") int type, @Param("date") String date);

    int userMessage(String date, int type);

    int insertUser(UserEntity userEntity);

    IPage<Map<String, Object>> takingOrdersMessage(Page<Map<String, Object>> iPage, @Param("type") Long type, @Param("date") String date);

    UserEntity selectUserByUserId(@Param("userId") Long userId,@Param("byUserId") Long byUserId);

    int updateUserConsortiaIsNullByUserId(Long userId);

    int updateUserConsortiaIsNullByConsortiaId(Long consortiaId);

    int updateUserClientIdIsNull(String clientid);

    IPage<UserEntity> selectUserByOrdersCount(Page<UserEntity> page);

    int userPlatform(String platform,String date,Integer type);

    IPage<UserEntity> selectUserByActivityUserId(Page<UserEntity> page,Long userId);

    IPage<Map<String,Object>> selectTeamUserList(Page<Map<String,Object>> page,@Param("invitationCode") String invitationCode,@Param("type") Integer type,@Param("userId") Long userId);

    Double selectOrdersMoneyCountByUserId(Long userId,Integer type);

    Integer selectUserCountByInvitationCode(String invitationCode,Integer type);


    int updateArea(@Param("userEntity") UserEntity userEntity);

    UserEntity getArent(@Param("province") String province, @Param("city") String city, @Param("district") String district);

    IPage<UserEntity> getAgentUserList(@Param("pages") Page<UserEntity> pages, @Param("agentProvince") String agentProvince, @Param("agentCity") String agentCity, @Param("agentDistrict") String agentDistrict, @Param("userEntity") UserEntity userEntity);

    int updateRestrict(@Param("userEntity") UserEntity userEntity);

    List<SearchUserDTO> queryByContent(@Param("content")String content);

    int queryTodayInviterCount(@Param("inviterCode")String inviterCode,@Param("todayTime")String todayTime);

    UserDTO querySysUserForRand();

    List<UserEntity> queryAllList(@Param("startTime")String startTime,@Param("endTime")String endTime);

    int updateUserCreateCount(@Param("type") Integer type,@Param("userId") Long userId,@Param("createCount") Integer createCount);

    IPage<UserEntity> selectNearbyFriend(Page<UserEntity> pages,String longitude,String latitude,
                                         Integer maxAge,Integer minAge,Integer maxDistance,Integer minDistance,Integer sex);

}
