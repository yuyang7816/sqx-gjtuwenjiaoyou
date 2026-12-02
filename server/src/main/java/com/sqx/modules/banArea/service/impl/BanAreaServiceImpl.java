package com.sqx.modules.banArea.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.common.utils.DateUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.banArea.dao.BanAreaDao;
import com.sqx.modules.banArea.entity.BanArea;
import com.sqx.modules.banArea.service.IBanAreaService;
import com.sqx.modules.utils.GeoFenceUtil;
import com.sqx.modules.utils.WMPoint;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author wuChang
 * @since 2023-08-28
 */
@Service
public class BanAreaServiceImpl extends ServiceImpl<BanAreaDao, BanArea> implements IBanAreaService {

    @Autowired
    private UserService userService;

    @Override
    public Result saveBanArea(BanArea banArea) {
        if (banArea.getAreaId()==null){
            //判断当前地址是否已经收到保护
            BanArea banArea1 = selectBanAreaLikeAddress(banArea.getProvince(), banArea.getCity(), banArea.getDistrict(),banArea.getAddress());
            if(banArea1!=null){
                return Result.error("10067");
            }
            banArea.setCreateTime(DateUtils.format(new Date()));
            baseMapper.insert(banArea);
            return Result.success().put("data",banArea);
        }else {
            BanArea banArea1 = selectBanAreaLikeAddress(banArea.getProvince(), banArea.getCity(), banArea.getDistrict(),banArea.getAddress());
            if(banArea1!=null){
                return Result.error("10067");
            }
            baseMapper.updateById(banArea);
            if(StringUtils.isEmpty(banArea.getProtectUserIds())){
                baseMapper.update(null,
                        Wrappers.<BanArea>lambdaUpdate()
                                .set(BanArea::getProtectUserIds, null)
                                .eq(BanArea::getAreaId, banArea.getAreaId()));
            }
            return Result.success().put("data",banArea);
        }
    }

    @Override
    public BanArea selectBanAreaLikeAddress(String province,String city,String district,String address){
        return baseMapper.selectOne(new QueryWrapper<BanArea>()
                .eq(StringUtils.isNotEmpty(province),"province",province)
                .eq(StringUtils.isNotEmpty(city),"city",city)
                .eq(StringUtils.isNotEmpty(district),"district",district)
                .like("address",address)
                .isNotNull("protect_user_ids"));
    }


    @Override
    public IPage<BanArea> getBanAreaList(Integer page, Integer limit, BanArea banArea,Integer user) {
        Page<BanArea> pages;
        if (page != null && limit != null) {
            pages = new Page<>(page, limit);
        } else {
            pages = new Page<>();
            pages.setSize(-1);
        }
        IPage<BanArea> banAreaIPage = baseMapper.selectPage(pages, new QueryWrapper<>(banArea).orderByDesc("create_time"));
        List<BanArea> records = banAreaIPage.getRecords();
        if(user==2){
            for (BanArea banArea1:records){
                if(StringUtils.isNotBlank(banArea1.getProtectUserIds())){
                    List<UserEntity> userEntityList=new ArrayList<>();
                    String[] split = banArea1.getProtectUserIds().split(",");
                    for (String id:split){
                        UserEntity userEntity = userService.selectUserById(Long.parseLong(id));
                        if(userEntity!=null){
                            userEntityList.add(userEntity);
                        }
                    }
                    banArea1.setUserEntityList(userEntityList);
                }
            }
        }
        return banAreaIPage;
    }


    @Override
    public boolean isInBanArea(WMPoint point){
        List<BanArea> areaList = baseMapper.selectList(new QueryWrapper<BanArea>().eq("is_enable",1));
        for (BanArea banArea : areaList) {
            if (GeoFenceUtil.isInPolygon(point,banArea.getPoints())){
                return true;
            }
        }
      return false;
    }
}
