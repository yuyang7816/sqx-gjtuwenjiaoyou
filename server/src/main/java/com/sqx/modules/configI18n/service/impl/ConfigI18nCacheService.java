package com.sqx.modules.configI18n.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.common.exception.SqxException;
import com.sqx.modules.configI18n.dao.ConfigI18nDao;
import com.sqx.modules.configI18n.entity.ConfigI18n;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.PostConstruct;
import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * @author chengming
 * @since 2025/1/6
 */
@Slf4j
@Service
public class ConfigI18nCacheService {

    private static final Map<String, Map<String, String>> LOCAL_CACHE = new ConcurrentHashMap<>();

    @Autowired
    private ConfigI18nDao configI18nDao;

    /**
     * 初始化
     * Java中该注解的说明：@PostConstruct该注解被用来修饰一个非静态的void（）方法。
     * 被@PostConstruct修饰的方法会在服务器加载Servlet的时候运行，并且只会被服务器执行一次。
     * PostConstruct在构造函数之后执行，init（）方法之前执行。
     */
    @PostConstruct
    public void init() {
        this.reload();
    }

    /**
     * 重新将数据库中的国际化配置加载
     */
    public void reload() {
        LOCAL_CACHE.clear();
        loadAllMessageResourcesFromDB();
    }

    /**
     * 从数据库中获取所有国际化配置 这边可以根据自己数据库表结构进行相应的业务实现
     * 对应的语言能够取出来对应的值就行了 无需一定要按照这个方法来
     */
    public void loadAllMessageResourcesFromDB() {
        log.info("正在缓存语言数据...");
        // 获取数据库配置
        List<ConfigI18n> configI18nList = configI18nDao.selectList(new QueryWrapper<ConfigI18n>().lambda().eq(ConfigI18n::getShowType, 1));
        if (CollectionUtils.isEmpty(configI18nList)) {
            return;
        }

        for (ConfigI18n configI18n : configI18nList) {
            String key = configI18n.getPrimaryKey();

            // 如果外层 Map 中没有这个 key，先创建一个内层 Map
            LOCAL_CACHE.computeIfAbsent(key, k -> new HashMap<>())
                    .put(configI18n.getLanguage(), configI18n.getLanguageValue()); // 将 language 和 value 放入内层 Map
        }
    }

    /**
     * 从缓存中获取国际化值
     * @param code configI18n的primaryKey
     * @param params 替换参数
     * @param languageType 语言类型
     * @return
     */
    public String getConfigI18nValueFromCache(String code, String[] params, String languageType) {
        if (StringUtils.isBlank(code)) {
            throw new SqxException("code不能为空");
        }

        if (StringUtils.isBlank(languageType)) {
            throw new SqxException("语言类型不能为空");
        }

        String template = getTemplateFromCache(code, languageType);
        if (StringUtils.isBlank(template)) {
            return code;
        }

        if (ArrayUtils.isEmpty(params)) {
            return template;
        }

        List<String> paramList = Arrays.stream(params).collect(Collectors.toList());
        for (int i = 0; i < paramList.size(); i++) {
            String placeholder = "${" + (i + 1) + "}";
            template = template.replace(placeholder, paramList.get(i));
        }

        return template;
    }

    private String getTemplateFromCache(String code, String languageType) {
        Map<String, String> map = LOCAL_CACHE.getOrDefault(code, null);
        if (Objects.isNull(map)) {
            return code;
        }

        return map.get(languageType);
    }

    /**
     * 从缓存中获取国际化值，使用当前request中的language
     * @param code configI18n的primaryKey
     * @param params 替换参数
     * @return
     */
    public String getConfigI18nValueFromCache(String code, String[] params) {
        String languageType;
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (Objects.isNull(requestAttributes)) {
            // 默认中文
            languageType = "zh";
        } else {
            HttpServletRequest request = requestAttributes.getRequest();
            languageType = request.getHeader(HttpHeaders.ACCEPT_LANGUAGE);
        }

        return getConfigI18nValueFromCache(code, params, languageType);
    }

    /**
     * 从缓存中获取国际化值，使用当前request中的language
     * @param code configI18n的primaryKey
     * @return
     */
    public String getConfigI18nValueFromCache(String code) {
        String languageType;
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (Objects.isNull(requestAttributes)) {
            // 默认中文
            languageType = "zh";
        } else {
            HttpServletRequest request = requestAttributes.getRequest();
            languageType = request.getHeader(HttpHeaders.ACCEPT_LANGUAGE);
        }

        return getConfigI18nValueFromCache(code, new String[]{}, languageType);
    }

    /**
     * 已缓存的数据数量
     * @return
     */
    public Long count() {
        return LOCAL_CACHE.values().stream()
                .mapToLong(Map::size) // 获取每个内层 Map 的大小
                .sum(); // 累加所有内层 Map 的大小
    }
}
