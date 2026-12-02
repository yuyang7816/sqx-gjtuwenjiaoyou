package com.sqx.modules.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.user.entity.UserIssue;


public interface UserIssueService extends IService<UserIssue> {

    Result insertUserIssue(UserEntity user, UserIssue userIssue);

    Result adminInsertUserIssue(UserIssue userIssue);

    Result updateInsertUserIssue(UserEntity user,UserIssue userIssue);

    Result selectUserIssueList(Integer page, Integer limit,Long userId, String nickName, String phone, String userName,
                               Integer sex, String address, Integer status,String city,String label,Integer isAuthentication,
                               String longitude,String latitude,Integer isRecommend,Integer sort,Integer isVoiceChat,
                               Integer isVideoChat,Integer isPreference,Integer maxAge,Integer minAge,Integer isBeautiful);

    UserIssue selectUserIssueById(Long userIssueId,Long userId);

    UserIssue selectUserIssueDetailsByUserId(Long userId);

}
