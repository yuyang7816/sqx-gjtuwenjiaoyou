package com.sqx.modules.helpCenter.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.modules.helpCenter.dao.HelpClassifyDao;
import com.sqx.modules.helpCenter.entity.HelpClassify;
import com.sqx.modules.helpCenter.entity.HelpClassifyI18n;
import com.sqx.modules.helpCenter.mapper.HelpClassifyI18nMapper;
import com.sqx.modules.helpCenter.service.HelpClassifyService;
import com.sqx.modules.languageType.entity.LanguageType;
import com.sqx.modules.languageType.service.LanguageTypeService;
import com.sqx.modules.translation.service.TranslationService;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class HelpClassifyServiceImpl extends ServiceImpl<HelpClassifyDao, HelpClassify> implements HelpClassifyService {

    @Autowired
    private HelpClassifyI18nMapper helpClassifyI18nMapper;
    @Autowired
    private LanguageTypeService languageTypeService;
    @Autowired
    private TranslationService translationService;

    @Override
    public void saveBody(HelpClassify helpClassify) {
        this.saveBody(helpClassify);

        // 保存当前语言翻译
        HelpClassifyI18n helpClassifyI18n = new HelpClassifyI18n();
        helpClassifyI18n.setHelpClassifyId(helpClassify.getHelpClassifyId());
        helpClassifyI18n.setClassifyName(helpClassify.getClassifyName());
        helpClassifyI18n.setLanguageType(helpClassify.getLanguageType());
        helpClassifyI18n.setLanguageName(languageTypeService.getLanguageTypeName(helpClassify.getLanguageType()));
        helpClassifyI18nMapper.insert(helpClassifyI18n);

        // 异步翻译其他语言
        saveHelpClassifyTranslation(helpClassify);
    }

    @Override
    public void updateBody(HelpClassify helpClassify) {
        this.updateById(helpClassify);

        if (StringUtils.isNotBlank(helpClassify.getClassifyName())) {
            UpdateWrapper<HelpClassifyI18n> updateWrapper = new UpdateWrapper<>();
            updateWrapper.lambda()
                    .eq(HelpClassifyI18n::getHelpClassifyId, helpClassify.getHelpClassifyId())
                    .eq(HelpClassifyI18n::getLanguageType, helpClassify.getLanguageType())
                    .set(StringUtils.isNotBlank(helpClassify.getClassifyName()), HelpClassifyI18n::getClassifyName, helpClassify.getClassifyName());
            helpClassifyI18nMapper.update(new HelpClassifyI18n(),  updateWrapper);

            // 异步翻译
            updateHelpClassifyTranslation(helpClassify);
        }
    }

    @Override
    public void deleteById(Long helpClassifyId) {
        this.deleteById(helpClassifyId);

        helpClassifyI18nMapper.delete(new LambdaQueryWrapper<HelpClassifyI18n>().eq(HelpClassifyI18n::getHelpClassifyId, helpClassifyId));
    }

    @Async
    public void updateHelpClassifyTranslation(HelpClassify helpClassify) {
        List<LanguageType> enableLanguageTypeList = languageTypeService.getEnableLanguageTypeList();
        if (CollectionUtils.isEmpty(enableLanguageTypeList)) {
            return;
        }
        enableLanguageTypeList.removeIf(item -> Objects.equals(helpClassify.getLanguageType(), item.getLanguage()));

        for (LanguageType languageType : enableLanguageTypeList) {
            String nameTransResult = "";
            if (StringUtils.isNotBlank(helpClassify.getClassifyName())) {
                nameTransResult = translationService.getTransResult(helpClassify.getClassifyName(), helpClassify.getLanguageType(), languageType.getLanguage());
            }

            if (StringUtils.isBlank(nameTransResult)) {
                continue;
            }

            UpdateWrapper<HelpClassifyI18n> updateWrapper = new UpdateWrapper<>();
            updateWrapper.lambda()
                    .eq(HelpClassifyI18n::getHelpClassifyId, helpClassify.getHelpClassifyId())
                    .eq(HelpClassifyI18n::getLanguageType, languageType.getLanguage())
                    .set(StringUtils.isNotBlank(helpClassify.getClassifyName()), HelpClassifyI18n::getClassifyName, nameTransResult);
            helpClassifyI18nMapper.update(new HelpClassifyI18n(), updateWrapper);
        }
    }

    @Async
    public void saveHelpClassifyTranslation(HelpClassify helpClassify) {
        List<LanguageType> enableLanguageTypeList = languageTypeService.getEnableLanguageTypeList();
        if (CollectionUtils.isEmpty(enableLanguageTypeList)) {
            return;
        }
        enableLanguageTypeList.removeIf(item -> Objects.equals(helpClassify.getLanguageType(), item.getLanguage()));

        for (LanguageType languageType : enableLanguageTypeList) {
            String nameTransResult = "";
            String describesTransResult = "";
            if (StringUtils.isNotBlank(helpClassify.getClassifyName())) {
                nameTransResult = translationService.getTransResult(helpClassify.getClassifyName(), helpClassify.getLanguageType(), languageType.getLanguage());
            }

            if (StringUtils.isBlank(nameTransResult) && StringUtils.isBlank(describesTransResult)) {
                continue;
            }

            HelpClassifyI18n helpClassifyI18n = new HelpClassifyI18n();
            helpClassifyI18n.setHelpClassifyId(helpClassify.getHelpClassifyId());
            helpClassifyI18n.setClassifyName(nameTransResult);
            helpClassifyI18n.setLanguageType(languageType.getLanguage());
            helpClassifyI18n.setLanguageName(languageTypeService.getLanguageTypeName(languageType.getLanguage()));
            helpClassifyI18nMapper.insert(helpClassifyI18n);
        }
    }
}







