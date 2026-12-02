package com.sqx.modules.search.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.modules.search.entity.Search;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface AppSearchDao extends BaseMapper<Search> {

    /**
     * 经常搜索的名称
     *
     * @return
     */
    List<String> selectAppSearchNum();

    /**
     * 删除用户的搜索记录
     */
    int deleteAppSearch(Long userId);

    IPage<Search> selectSearchList(Page<Search> page, String searchName, String userName, String phone, String startTime, String endTime);

}
