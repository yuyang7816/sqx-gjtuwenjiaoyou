package com.sqx.modules.sysUserAddress.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.common.utils.Result;
import com.sqx.modules.sysUserAddress.entity.SysUserAddress;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author wuChang
 * @since 2023-08-10
 */
public interface ISysUserAddressService extends IService<SysUserAddress> {

    Result saveAddress(SysUserAddress sysUserAddress);

    IPage<SysUserAddress> getAddressList(Integer page, Integer limit, SysUserAddress sysUserAddress);
}
