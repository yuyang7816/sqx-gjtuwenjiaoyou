package com.sqx.modules.utils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.sqx.common.exception.SqxException;
import com.sqx.common.utils.SpringContextUtils;
import com.sqx.modules.configI18n.service.impl.ConfigI18nCacheService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author chengming
 * @since 2024/8/29
 * 谷歌地图工具类
 */
@Slf4j
public class GoogleMapUtil {

    /**
     * 根据经纬度获取地址url
     */
    public static final String GOOGLE_MAP_GEOCODE_URL = "https://maps.googleapis.com/maps/api/geocode/json";

    /**
     * 根据经纬度获取地址
     * @param lat 纬度
     * @param lng 经度
     * @return
     */
    public static Map<String, String> getGenCode(String lat, String lng, String language, String key) {
        Map<String, String> paramMap = new HashMap<>();
        paramMap.put("latlng", lat + "," + lng);
        paramMap.put("key", key);
        paramMap.put("language", language);
        String res = HttpClientUtil.doGet(GOOGLE_MAP_GEOCODE_URL, paramMap);
        if (StringUtils.isBlank(res)) {
            //谷歌地图请求失败
            ConfigI18nCacheService configI18nCacheService = SpringContextUtils.getBean(ConfigI18nCacheService.class);
            throw new SqxException(configI18nCacheService.getConfigI18nValueFromCache("10221"));
        }

        JSONObject resJson = JSONObject.parseObject(res);
        log.info("谷歌地图返回结果解析: {}", resJson);

        Map<String, String> responseMap = new HashMap<>();
        // 初始化返回结果
        responseMap.put("country", "");
        responseMap.put("province", "");
        responseMap.put("city", "");
        responseMap.put("district", "");

        // 从结果中获取信息
        JSONArray resArray = resJson.getJSONArray("results");
        String node = resArray.get(0).toString();
        JSONObject nodeJson = JSONObject.parseObject(node);
        JSONArray addressComponentArray = nodeJson.getJSONArray("address_components");

        String neighborhood = "";
        String route = "";
        String streetNumber = "";
        for (Object addressNode : addressComponentArray) {
            JSONObject addressNodeJson = JSONObject.parseObject(addressNode.toString());
            List<String> typeList = addressNodeJson.getJSONArray("types").toJavaList(String.class);
            // 国家
            if (typeList.contains("country")) {
                String country = addressNodeJson.getString("long_name");
                responseMap.put("country", country);
            }

            // 省
            if (typeList.contains("administrative_area_level_1")) {
                String province = addressNodeJson.getString("long_name");
                responseMap.put("province", province);
            }

            // 市
            if (typeList.contains("locality")) {
                String city = addressNodeJson.getString("long_name");
                responseMap.put("city", city);
            }

            // 区
            if (typeList.contains("sublocality_level_1")) {
                String district = addressNodeJson.getString("long_name");
                responseMap.put("district", district);
            }

            // 社区
            if (typeList.contains("neighborhood")) {
                neighborhood = addressNodeJson.getString("long_name");
            }

            // 街道
            if (typeList.contains("route")) {
                route = addressNodeJson.getString("long_name");
            }

            // 街道号
            if (typeList.contains("street_number")) {
                streetNumber = addressNodeJson.getString("long_name");
            }
        }

        responseMap.put("addressDetails", neighborhood + route + streetNumber);
        log.info("处理谷歌地图返回值： {}", responseMap);
        return responseMap;
    }
}
