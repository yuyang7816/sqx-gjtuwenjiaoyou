package com.sqx.modules.languageType.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.common.exception.SqxException;
import com.sqx.common.utils.Result;
import com.sqx.modules.languageType.dao.LanguageTypeDao;
import com.sqx.modules.languageType.entity.LanguageType;
import com.sqx.modules.languageType.service.LanguageTypeService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * 语种 服务实现类
 * @author wuChang
 * @since 2023-12-13
 */
@Service
public class LanguageTypeServiceImp extends ServiceImpl<LanguageTypeDao, LanguageType> implements LanguageTypeService {


    @Override
    public Result saveLanguageType(LanguageType languageType) {
        if (languageType.getLanguageId() != null) {
            return Result.upStatus(baseMapper.updateById(languageType));
        } else {
            languageType.setCreateTime(DateUtil.now());
            return Result.upStatus(baseMapper.insert(languageType));
        }
    }

    @Override
    public IPage<LanguageType> getLanguageTypeList(Integer page, Integer limit, LanguageType languageType) {
        Page<LanguageType> pages;
        if (page != null && limit != null) {
            pages = new Page<>(page, limit);
        } else {
            pages = new Page<>();
            pages.setSize(-1);
        }
        return baseMapper.selectPage(pages, new QueryWrapper<>(languageType).orderByAsc("sort"));
    }

    @Override
    public List<LanguageType> getEnableLanguageTypeList() {
        return baseMapper.selectList(new LambdaQueryWrapper<LanguageType>()
                .eq(LanguageType::getIsEnable, 1)
        );
    }

    @Override
    public String getLanguageTypeName(String language) {
        LanguageType languageType = baseMapper.selectOne(new LambdaQueryWrapper<LanguageType>()
                .eq(LanguageType::getLanguage, language)
                .eq(LanguageType::getIsEnable, 1)
        );
        if (Objects.isNull(languageType)) {
            throw new SqxException("语言类型不存在");
        }

        return languageType.getRemark();
    }
}
