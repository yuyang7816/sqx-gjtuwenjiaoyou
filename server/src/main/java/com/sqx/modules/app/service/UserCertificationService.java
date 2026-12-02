package com.sqx.modules.app.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.entity.UserCertification;

import java.util.HashMap;

public interface UserCertificationService extends IService<UserCertification> {
    Result insert(UserCertification userCertification);

    Result isInsert(Long userId);

    Result queryCertification(Long page, Long limit, String status, String name,String userName,
                              String phone,String idNumber);

    Result queryUserCertification(IPage iPage, String name,String phone);

    Result auditorUserCertification(Integer status, Long id, String remek);

    Result queryInsert(Long userId);

    IPage<UserCertification> getAgentUserList(Integer page, Integer limit, Long agentUserId, UserCertification userCertification);

    HashMap<String,Object> getAgentAuthCount(Long userId);
}
