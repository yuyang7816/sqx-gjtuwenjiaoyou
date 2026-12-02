package com.sqx.modules.search.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.common.utils.PageUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.search.dao.AppSearchDao;
import com.sqx.modules.search.entity.Search;
import com.sqx.modules.search.service.SearchService;
import org.springframework.stereotype.Service;

@Service
public class SearchServiceImpl extends ServiceImpl<AppSearchDao, Search> implements SearchService {
    @Override
    public Result insertSearch(Search search) {
        baseMapper.insert(search);
        return Result.success();
    }

    @Override
    public Result selectByUserId(Long userId) {
        QueryWrapper<Search> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id",userId);
        return Result.success().put("data",baseMapper.selectList(queryWrapper));
    }

    @Override
    public Result deleteById(Long id) {
        baseMapper.deleteById(id);
        return Result.success();
    }

    @Override
    public Result selectSearchList(Integer page,Integer limit, String searchName, String userName, String phone, String startTime, String endTime){
        return Result.success().put("data",new PageUtils(baseMapper.selectSearchList(new Page<>(page,limit),searchName,userName,phone,startTime,endTime)));
    }

}
