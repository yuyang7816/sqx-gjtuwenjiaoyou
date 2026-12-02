package com.sqx.modules.banArea.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.common.utils.Result;
import com.sqx.modules.banArea.entity.BanArea;
import com.sqx.modules.utils.WMPoint;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author wuChang
 * @since 2023-08-28
 */
public interface IBanAreaService extends IService<BanArea> {

    Result saveBanArea(BanArea banArea);

    IPage<BanArea> getBanAreaList(Integer page, Integer limit, BanArea banArea,Integer user);

    BanArea selectBanAreaLikeAddress(String province,String city,String district,String address);

    boolean isInBanArea(WMPoint point);
}
