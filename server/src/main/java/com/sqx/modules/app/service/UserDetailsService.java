package com.sqx.modules.app.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.entity.UserCertification;
import com.sqx.modules.app.entity.UserDetails;

public interface UserDetailsService extends IService<UserDetails> {

    Result insertUserDetails(UserDetails userDetails);

    Result auditUserDetails(String ids,Integer status,String auditContent);


}
