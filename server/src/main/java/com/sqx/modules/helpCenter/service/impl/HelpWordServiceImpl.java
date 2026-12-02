package com.sqx.modules.helpCenter.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.modules.helpCenter.dao.HelpWordDao;
import com.sqx.modules.helpCenter.entity.HelpWord;
import com.sqx.modules.helpCenter.entity.HelpWordI18n;
import com.sqx.modules.helpCenter.mapper.HelpWordI18nMapper;
import com.sqx.modules.helpCenter.service.HelpWordService;
import com.sqx.modules.languageType.entity.LanguageType;
import com.sqx.modules.languageType.service.LanguageTypeService;
import com.sqx.modules.translation.service.TranslationService;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class HelpWordServiceImpl extends ServiceImpl<HelpWordDao, HelpWord> implements HelpWordService {

    @Autowired
    private HelpWordI18nMapper helpWordI18nMapper;
    @Autowired
    private LanguageTypeService languageTypeService;
    @Autowired
    private TranslationService translationService;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveBody(HelpWord helpWord) {
        this.save(helpWord);

        // 保存当前语言翻译
        HelpWordI18n helpWordI18n = new HelpWordI18n();
        helpWordI18n.setWordId(helpWord.getHelpWordId());
        helpWordI18n.setWordTitle(helpWord.getWordTitle());
        helpWordI18n.setWordContent(helpWord.getWordContent());
        helpWordI18n.setLanguageType(helpWord.getLanguageType());
        helpWordI18n.setLanguageName(languageTypeService.getLanguageTypeName(helpWordI18n.getLanguageType()));
        helpWordI18nMapper.insert(helpWordI18n);

        // 异步翻译其他语言
        saveHelpWordTranslation(helpWord);
    }

    @Override
    public void updateBody(HelpWord helpWord) {
        this.updateById(helpWord);

        if (StringUtils.isNotBlank(helpWord.getWordTitle()) && StringUtils.isNotBlank(helpWord.getWordContent())) {
            UpdateWrapper<HelpWordI18n> updateWrapper = new UpdateWrapper<>();
            updateWrapper.lambda()
                    .eq(HelpWordI18n::getWordId, helpWord.getHelpWordId())
                    .eq(HelpWordI18n::getLanguageType, helpWord.getLanguageType())
                    .set(StringUtils.isNotBlank(helpWord.getWordTitle()), HelpWordI18n::getWordTitle, helpWord.getWordTitle());
            helpWordI18nMapper.update(new HelpWordI18n(),  updateWrapper);

            // 异步翻译
            updateHelpWordTranslation(helpWord);
        }
    }

    @Override
    public void deleteById(Long helpWordId) {
        this.removeById(helpWordId);
        helpWordI18nMapper.delete(new LambdaQueryWrapper<HelpWordI18n>().eq(HelpWordI18n::getWordId, helpWordId));
    }

    @Async
    public void updateHelpWordTranslation(HelpWord helpWord) {
        List<LanguageType> enableLanguageTypeList = languageTypeService.getEnableLanguageTypeList();
        if (CollectionUtils.isEmpty(enableLanguageTypeList)) {
            return;
        }
        enableLanguageTypeList.removeIf(item -> Objects.equals(helpWord.getLanguageType(), item.getLanguage()));

        for (LanguageType languageType : enableLanguageTypeList) {
            String titleTransResult = "";
            String contentTransResult = "";
            if (StringUtils.isNotBlank(helpWord.getWordTitle())) {
                titleTransResult = translationService.getTransResult(helpWord.getWordTitle(), helpWord.getLanguageType(), languageType.getLanguage());
            }

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }

            if (StringUtils.isNotBlank(helpWord.getHelpWordContent())) {
                contentTransResult = translationService.getTransResult(helpWord.getHelpWordContent(), helpWord.getLanguageType(), languageType.getLanguage());
            }

            if (StringUtils.isBlank(titleTransResult) && StringUtils.isBlank(contentTransResult)) {
                continue;
            }

            UpdateWrapper<HelpWordI18n> updateWrapper = new UpdateWrapper<>();
            updateWrapper.lambda()
                    .eq(HelpWordI18n::getWordId, helpWord.getHelpClassifyId())
                    .eq(HelpWordI18n::getLanguageType, languageType)
                    .set(StringUtils.isNotBlank(helpWord.getWordTitle()), HelpWordI18n::getWordTitle, titleTransResult);
            helpWordI18nMapper.update(new HelpWordI18n(), updateWrapper);
        }
    }

    @Async
    public void saveHelpWordTranslation(HelpWord helpWord) {
        List<LanguageType> enableLanguageTypeList = languageTypeService.getEnableLanguageTypeList();
        if (CollectionUtils.isEmpty(enableLanguageTypeList)) {
            return;
        }
        enableLanguageTypeList.removeIf(item -> Objects.equals(helpWord.getLanguageType(), item.getLanguage()));

        for (LanguageType languageType : enableLanguageTypeList) {
            String titleTransResult = "";
            String contentTransResult = "";
            if (StringUtils.isNotBlank(helpWord.getHelpWordTitle())) {
                titleTransResult = translationService.getTransResult(helpWord.getHelpWordTitle(), helpWord.getLanguageType(), languageType.getLanguage());
            }

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }

            if (StringUtils.isNotBlank(helpWord.getHelpWordContent())) {
                contentTransResult = translationService.getTransResult(helpWord.getHelpWordContent(), helpWord.getLanguageType(), languageType.getLanguage());
            }


            if (StringUtils.isBlank(titleTransResult) && StringUtils.isBlank(contentTransResult)) {
                continue;
            }

            HelpWordI18n helpWordI18n = new HelpWordI18n();
            helpWordI18n.setWordId(helpWord.getHelpWordId());
            helpWordI18n.setWordTitle(titleTransResult);
            helpWordI18n.setWordContent(contentTransResult);
            helpWordI18n.setLanguageType(languageType.getLanguage());
            helpWordI18n.setLanguageName(languageTypeService.getLanguageTypeName(languageType.getLanguage()));
            helpWordI18nMapper.insert(helpWordI18n);
        }
    }
}







