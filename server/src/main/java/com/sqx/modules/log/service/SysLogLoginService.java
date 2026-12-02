package com.sqx.modules.log.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.common.utils.Result;
import com.sqx.modules.log.entity.SysLogLoginEntity;

import java.util.List;
import java.util.Map;

/**
 * 登录日志
 *
 * @author fang
 *
 */
public interface SysLogLoginService extends IService<SysLogLoginEntity> {

    Result page(JSONObject params);

    List<SysLogLoginEntity> list(Map<String, Object> params);

    void insertSysLogLogin(SysLogLoginEntity entity);
}