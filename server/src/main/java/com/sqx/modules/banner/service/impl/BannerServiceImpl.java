package com.sqx.modules.banner.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.common.utils.PageUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.banner.dao.BannerDao;
import com.sqx.modules.banner.entity.Banner;
import com.sqx.modules.banner.entity.BannerI18n;
import com.sqx.modules.banner.mapper.BannerI18nMapper;
import com.sqx.modules.banner.service.BannerService;
import com.sqx.modules.languageType.entity.LanguageType;
import com.sqx.modules.languageType.service.LanguageTypeService;
import com.sqx.modules.translation.service.TranslationService;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * banner图
 */
@Service
public class BannerServiceImpl extends ServiceImpl<BannerDao, Banner> implements BannerService {

    @Autowired
    private BannerDao bannerDao;
    @Autowired
    private BannerI18nMapper bannerI18nMapper;
    @Autowired
    private LanguageTypeService languageTypeService;
    @Autowired
    private TranslationService translationService;


    @Override
    public List<Banner> selectBannerList(Integer classify,String city,String languageType) {
        return bannerDao.selectList(classify,city,languageType);
    }

    @Override
    public List<Banner> selectBannerLists(Integer classify, String languageType) {
        return bannerDao.selectLists(classify, languageType);
    }

    @Override
    public PageUtils selectPage(Integer page, Integer limit, Integer classify, Integer state,String city, String languageType){
        IPage<Banner> pages=new Page<>(page,limit);
        return new PageUtils(bannerDao.selectPage(pages,classify,state,city, languageType));
    }

    @Override
    public int deleteBannerById(List<String> list) {
        bannerDao.deleteBatchIds(list);

        int deleted = bannerI18nMapper.delete(new LambdaQueryWrapper<BannerI18n>().in(BannerI18n::getBannerId, list));
        return deleted;
    }


    @Override
    public int saveBody(String image, String url, Integer sort) {
        Banner banner = new Banner();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date now = new Date();
        banner.setImageUrl(image);
        banner.setCreateTime(sdf.format(now));
        banner.setState(1);
        banner.setUrl(url);
        banner.setSort(sort == null ? 1 : sort);
        return bannerDao.insert(banner);
    }

    @Override
    public int insertBanner(Banner banner) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date now = new Date();
        banner.setCreateTime(sdf.format(now));
        banner.setState(2);
        int inserted = bannerDao.insert(banner);

        // 保存当前语言翻译
        BannerI18n bannerI18n = new BannerI18n();
        bannerI18n.setBannerId(banner.getId());
        bannerI18n.setBannerName(banner.getName());
        bannerI18n.setBannerDescribes(banner.getDescribes());
        bannerI18n.setLanguageType(banner.getLanguageType());
        bannerI18n.setLanguageName(languageTypeService.getLanguageTypeName(banner.getLanguageType()));
        bannerI18nMapper.insert(bannerI18n);

        // 异步翻译其他语言
        saveBannerTranslation(banner);

        return inserted;
    }

    @Async
    public void saveBannerTranslation(Banner banner) {
        List<LanguageType> enableLanguageTypeList = languageTypeService.getEnableLanguageTypeList();
        if (CollectionUtils.isEmpty(enableLanguageTypeList)) {
            return;
        }
        enableLanguageTypeList.removeIf(item -> Objects.equals(banner.getLanguageType(), item.getLanguage()));

        for (LanguageType languageType : enableLanguageTypeList) {
            String nameTransResult = "";
            String describesTransResult = "";
            if (StringUtils.isNotBlank(banner.getName())) {
                nameTransResult = translationService.getTransResult(banner.getName(), banner.getLanguageType(), languageType.getLanguage());
            }

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }

            if (StringUtils.isNotBlank(banner.getDescribes())) {
                describesTransResult = translationService.getTransResult(banner.getDescribes(), banner.getLanguageType(), languageType.getLanguage());
            }

            if (StringUtils.isBlank(nameTransResult) && StringUtils.isBlank(describesTransResult)) {
                continue;
            }

            BannerI18n bannerI18n = new BannerI18n();
            bannerI18n.setBannerId(banner.getId());
            bannerI18n.setBannerName(nameTransResult);
            bannerI18n.setBannerDescribes(describesTransResult);
            bannerI18n.setLanguageType(languageType.getLanguage());
            bannerI18n.setLanguageName(languageType.getRemark());

            bannerI18nMapper.insert(bannerI18n);
        }
    }


    @Override
    public Banner selectBannerById(Long id, String languageType) {
        return bannerDao.getById(id, languageType);
    }

    @Override
    public Result updateBannerStateById(Long id) {
        Banner banner = getById(id);
        if (banner != null) {
            if (banner.getState() == 1) {
                banner.setState(2);
            } else {
                banner.setState(1);
            }
            bannerDao.updateById(banner);
            return Result.success();
        } else {
            //return Result.error("修改对象为空！");
            return Result.error("10141");
        }
    }

    @Override
    public int updateBannerById(Banner banner) {
        int updated = bannerDao.updateById(banner);

        if (StringUtils.isNotBlank(banner.getName()) || StringUtils.isNotBlank(banner.getDescribes())) {
            UpdateWrapper<BannerI18n> updateWrapper = new UpdateWrapper<>();
            updateWrapper.lambda()
                    .eq(BannerI18n::getBannerId, banner.getId())
                    .eq(BannerI18n::getLanguageType, banner.getLanguageType())
                    .set(StringUtils.isNotBlank(banner.getName()), BannerI18n::getBannerName, banner.getName())
                    .set(StringUtils.isNotBlank(banner.getDescribes()), BannerI18n::getBannerDescribes, banner.getDescribes());
            bannerI18nMapper.update(new BannerI18n(),  updateWrapper);

            // 异步翻译activity
            updateBannerTranslation(banner);
        }

        return updated;
    }

    @Async
    public void updateBannerTranslation(Banner banner) {
        List<LanguageType> enableLanguageTypeList = languageTypeService.getEnableLanguageTypeList();
        if (CollectionUtils.isEmpty(enableLanguageTypeList)) {
            return;
        }
        enableLanguageTypeList.removeIf(item -> Objects.equals(banner.getLanguageType(), item.getLanguage()));

        for (LanguageType languageType : enableLanguageTypeList) {
            String nameTransResult = "";
            String describesTransResult = "";
            if (StringUtils.isNotBlank(banner.getName())) {
                nameTransResult = translationService.getTransResult(banner.getName(), banner.getLanguageType(), languageType.getLanguage());
            }

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }

            if (StringUtils.isNotBlank(banner.getDescribes())) {
                describesTransResult = translationService.getTransResult(banner.getDescribes(), banner.getLanguageType(), languageType.getLanguage());
            }

            if (StringUtils.isBlank(nameTransResult) && StringUtils.isBlank(describesTransResult)) {
                continue;
            }

            UpdateWrapper<BannerI18n> updateWrapper = new UpdateWrapper<>();
            updateWrapper.lambda()
                    .eq(BannerI18n::getBannerId, banner.getId())
                    .eq(BannerI18n::getLanguageType, languageType.getLanguage())
                    .set(StringUtils.isNotBlank(nameTransResult), BannerI18n::getBannerName, nameTransResult)
                    .set(StringUtils.isNotBlank(describesTransResult), BannerI18n::getBannerName, describesTransResult);

            bannerI18nMapper.update(new BannerI18n(), updateWrapper);
        }
    }
}
