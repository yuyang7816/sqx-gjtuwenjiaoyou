package com.sqx.modules.translation.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.sqx.common.exception.SqxException;
import com.sqx.modules.common.entity.CommonInfo;
import com.sqx.modules.common.service.CommonInfoService;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Objects;

@Slf4j
@Component
public class TranslationService {
    // 常量定义
    private static final String TRANS_API_HOST = "https://aip.baidubce.com/rpc/2.0/mt/texttrans/v1";
    private static final String OAUTH_API_HOST = "https://aip.baidubce.com/oauth/2.0/token";
    private static final String CONTENT_TYPE_JSON = "application/json";
    private static final String CONTENT_TYPE_FORM = "application/x-www-form-urlencoded";
    private static final String GRANT_TYPE = "client_credentials";

    private final OkHttpClient httpClient = new OkHttpClient().newBuilder().build();

    @Autowired
    private CommonInfoService commonInfoService;

    /**
     * 获取翻译结果
     *
     * @param query 需要翻译的文本
     * @param from  源语言
     * @param to    目标语言
     * @return 翻译后的文本
     */
    public String getTransResult(String query, String from, String to) throws SqxException {
        try {
            // 构建请求体
            JSONObject requestBody = new JSONObject();
            requestBody.put("from", from);
            requestBody.put("to", to);
            requestBody.put("q", query);

            // 发送请求
            Request request = buildPostRequest(TRANS_API_HOST, requestBody.toJSONString(), getAccessToken());
            Response response = httpClient.newCall(request).execute();

            // 解析响应
            if (!response.isSuccessful()) {
                throw new SqxException("翻译请求失败: " + response.message());
            }

            JSONObject jsonObject = JSONObject.parseObject(Objects.requireNonNull(response.body()).string());
            log.info("百度翻译响应: {}", jsonObject.toJSONString());

            JSONObject result = jsonObject.getJSONObject("result");
            JSONArray transResult = result.getJSONArray("trans_result");
            JSONObject firstTransResult = transResult.getJSONObject(0);
            return firstTransResult.getString("dst");
        } catch (IOException e) {
            log.error("翻译请求失败", e);
            throw new SqxException("翻译请求失败", e);
        }
    }

    /**
     * 获取访问令牌
     *
     * @return 访问令牌
     * @throws SqxException 获取令牌异常
     */
    private String getAccessToken() throws SqxException {
        try {
            String appKey = getCommonInfoByType(425);
            String securityKey = getCommonInfoByType(426);

            // 构建请求体
            String formData = String.format("grant_type=%s&client_id=%s&client_secret=%s", GRANT_TYPE, appKey, securityKey);

            // 发送请求
            Request request = buildPostRequest(OAUTH_API_HOST, formData, null);
            Response response = httpClient.newCall(request).execute();

            // 解析响应
            if (!response.isSuccessful()) {
                throw new SqxException("获取access token失败: " + response.message());
            }

            JSONObject json = JSONObject.parseObject(Objects.requireNonNull(response.body()).string());
            log.info("百度翻译 Token 响应: {}", json.toJSONString());

            return json.getString("access_token");
        } catch (IOException e) {
            log.error("获取访问令牌失败", e);
            throw new SqxException("获取访问令牌失败", e);
        }
    }

    private String getCommonInfoByType(int type) {
        CommonInfo commonInfo = commonInfoService.findOne(type);
        if (Objects.isNull(commonInfo) || StringUtils.isBlank(commonInfo.getValue())) {
            throw new SqxException("配置错误，请检查");
        }

        return commonInfo.getValue();
    }

    /**
     * 构建 POST 请求
     *
     * @param url        请求 URL
     * @param body       请求体
     * @param accessToken 访问令牌（可选）
     * @return 构建的请求
     */
    private Request buildPostRequest(String url, String body, String accessToken) {
        MediaType mediaType = MediaType.parse(accessToken == null ? CONTENT_TYPE_FORM : CONTENT_TYPE_JSON);
        RequestBody requestBody = RequestBody.create(mediaType, body);

        if (StringUtils.isNotBlank(accessToken)) {
            url = url + "?access_token=" + accessToken;
        }

        Request.Builder requestBuilder = new Request.Builder()
                .url(url)
                .method("POST", requestBody)
                .addHeader("Content-Type", accessToken == null ? CONTENT_TYPE_FORM : CONTENT_TYPE_JSON)
                .addHeader("Accept", CONTENT_TYPE_JSON);

        //if (accessToken != null) {
        //    requestBuilder.addHeader("Authorization", "Bearer " + accessToken);
        //}

        return requestBuilder.build();
    }
}