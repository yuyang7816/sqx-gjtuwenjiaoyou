package com.sqx.modules.helpCenter.mapper;

import com.sqx.modules.helpCenter.entity.HelpWord;
import com.sqx.modules.helpCenter.entity.HelpWordI18n;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author Administrator
* @description 针对表【help_word_i18n(帮助文档国际化)】的数据库操作Mapper
* @createDate 2025-02-26 19:40:38
* @Entity com.sqx.modules.helpCenter.entity.HelpWordI18n
*/
@Mapper
public interface HelpWordI18nMapper extends BaseMapper<HelpWordI18n> {

    List<HelpWord> getList(@Param("helpClassifyId") Long helpClassifyId, @Param("languageType") String languageType);

    HelpWord getById(@Param("helpWordId") Long helpWordId, @Param("languageType") String languageType);
}




