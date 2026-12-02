package com.sqx.modules.helpCenter.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.modules.helpCenter.entity.HelpWord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface HelpWordDao extends BaseMapper<HelpWord> {


    IPage<HelpWord> pageInfo(Page<HelpWord> initPage, Long helpClassifyId, String helpWordTitle, String languageType);
}
