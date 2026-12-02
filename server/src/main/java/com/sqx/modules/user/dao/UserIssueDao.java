package com.sqx.modules.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.modules.user.entity.UserIssue;
import org.apache.ibatis.annotations.Mapper;


@Mapper
public interface UserIssueDao extends BaseMapper<UserIssue> {

    IPage<UserIssue> selectUserIssueList(Page<UserIssue> page, Long userId, String nickName, String phone, String userName,
                                         Integer sex, String address, Integer status,String city,String label,Integer isAuthentication,
                                         String longitude,String latitude,Integer isRecommend,Integer sort,Integer isVoiceChat,
                                         Integer isVideoChat,Integer isPreference,Integer maxAge,Integer minAge,Integer isBeautiful);

    UserIssue selectUserIssueById(Long userIssueId,Long userId);

    UserIssue selectUserIssueDetailsByUserId(Long userId);

}
