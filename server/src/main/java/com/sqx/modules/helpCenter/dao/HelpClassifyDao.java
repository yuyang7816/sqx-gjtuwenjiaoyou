package com.sqx.modules.helpCenter.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.modules.helpCenter.entity.HelpClassify;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface HelpClassifyDao extends BaseMapper<HelpClassify> {


    List<HelpClassify> selectList(Long parentId,String helpClassifyName, String languageType);

    IPage<HelpClassify> pageInfo(Page<HelpClassify> initPage, Long parentId, String helpClassifyName, String languageType);
}
