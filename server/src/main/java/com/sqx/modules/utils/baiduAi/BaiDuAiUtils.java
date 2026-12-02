package com.sqx.modules.utils.baiduAi;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.sqx.modules.common.service.CommonInfoService;
import com.sqx.modules.utils.HttpClientUtil;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * @description：TODO
 * @author： qiao
 * @create： 2024/5/29 20:15
 */
@Component
@Slf4j
public class BaiDuAiUtils {

        private static String MODEL_URLS1="https://aip.baidubce.com/rpc/2.0/ai_custom/v1/wenxinworkshop/chat/completions?access_token=";

        private static String MODEL_URLS2="https://aip.baidubce.com/rpc/2.0/ai_custom/v1/wenxinworkshop/chat/eb-instant?access_token=";

        private static String MODEL_URLS3="https://aip.baidubce.com/rpc/2.0/ai_custom/v1/wenxinworkshop/chat/bloomz_7b1?access_token=";

        private static String MODEL_URLS4="https://aip.baidubce.com/rpc/2.0/ai_custom/v1/wenxinworkshop/chat/completions_pro?access_token=";

    private static CommonInfoService commonInfoService;

    public BaiDuAiUtils(CommonInfoService commonInfoService) {
        this.commonInfoService = commonInfoService;
    }


    public static void main(String[] args) {
        JsonArray messages = new JsonArray();
        JsonObject message = new JsonObject();
        message.addProperty("role", "user");
        message.addProperty("content", "今天抽空爬了一下宝石山，虽然很累，但是爬上山顶的那一刻真的美极了，断桥残雪尽收眼底！");
        messages.add(message);
        JsonObject root = new JsonObject();
        root.add("messages", messages);
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String aiAnswer = getAiAnswer(gson.toJson(root));
        JSONObject parse = (JSONObject) JSON.parse(aiAnswer);
        System.out.println(parse);
        String string = parse.getString("result");
        System.out.println("结果："+string);
    }

    public static String getResult(String content){
        JsonArray messages = new JsonArray();
        JsonObject message = new JsonObject();
        message.addProperty("role", "user");
        message.addProperty("content", content);
        messages.add(message);
        JsonObject root = new JsonObject();
        root.add("messages", messages);
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String aiAnswer = getAiAnswer(gson.toJson(root));
        return aiAnswer;
    }


    public static String getAiAnswer(String json){
        String APIKEY = commonInfoService.findOne(1025).getValue();
        String SECRETKEY = commonInfoService.findOne(1024).getValue();
        String accessToken = getAccessToken(APIKEY, SECRETKEY);
        String reqUri=MODEL_URLS1+accessToken;
        String s = HttpClientUtil.doPostJson(reqUri, json);
        log.info("AI评论回复："+s);
        JSONObject parse = (JSONObject) JSON.parse(s);
        String comment = parse.getString("result");
        return comment;
    }

    /*
    *
    *
    *         String APIKEY="FNIubihbsl7K8zZBD20yPcAi";
        String SECRETKEY="DhZYa1BZKwYrgmtPNPVCifDHtGabDGOe";
        String accessToken = getAccessToken(APIKEY, SECRETKEY);
        String reqUri=MODEL_URLS1+accessToken;
        OkHttpClient HTTP_CLIENT = new OkHttpClient().newBuilder().build();
        MediaType mediaType = MediaType.parse("application/json");
        RequestBody body = RequestBody.create(mediaType, "{\"messages\":[{\"role\":\"user\",\"content\":\"你好\"}]}");
        Request request = new Request.Builder()
                .url(reqUri)
                .method("POST", body)
                .addHeader("Content-Type", "application/json")
                .build();
        Response response = HTTP_CLIENT.newCall(request).execute();
        ResponseBody body1 = response.body();
        String string = body1.string();
        System.out.println(string);
    * */


    /**
     * 从用户的AK，SK生成鉴权签名（Access Token）
     *
     * @return 鉴权签名（Access Token）
     * @throws IOException IO异常
     */
    public static String getAccessToken(String apiKey, String secretKey) {
        OkHttpClient HTTP_CLIENT = new OkHttpClient().newBuilder().build();
        MediaType mediaType = MediaType.parse("application/x-www-form-urlencoded");
        RequestBody body = RequestBody.create(mediaType, "grant_type=client_credentials&client_id=" + apiKey
                + "&client_secret=" + secretKey);
        Request request = new Request.Builder()
                .url("https://aip.baidubce.com/oauth/2.0/token")
                .method("POST", body)
                .addHeader("Content-Type", "application/x-www-form-urlencoded")
                .build();
        Response response = null;
        try {
            response = HTTP_CLIENT.newCall(request).execute();
            return new org.json.JSONObject(response.body().string()).getString("access_token");
        } catch (IOException e) {
            e.printStackTrace();
            log.error("获取百度token失败：" + e.getMessage(), e);
        }
        return null;
    }
}
