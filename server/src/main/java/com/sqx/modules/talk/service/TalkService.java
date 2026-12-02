package com.sqx.modules.talk.service;

import com.alibaba.fastjson.JSONObject;
import com.sqx.modules.talk.entity.Talk;
import com.sqx.modules.talk.entity.dto.TalkDTO;
import com.sqx.modules.talk.utils.Result;

import java.util.List;
import java.util.Map;

public interface TalkService {

    Talk saveTalk(Talk talk);

    Talk updateTalk(Talk talk);

    Result updateTalkBrowseCount(Long talkId,Integer adminBrowseCount);

    Result updateTalkIsRecommend(Long talkId,Integer isRecommend);

    Result updateTalkStatus(Long talkId);

    Result updateTalkStatus(Long talkId,Integer status,String auditContent);

    Result updateTalkGoodNum(Long talkId,Integer goodNum);

    Result deleteTalk(Long talkId);

    void deleteTalkById(Long id);

    Map<String,Object> selectTalkPage(Integer page, Integer size, Integer status, Long userId, Long byUserId,
                                      Long followUserId,Integer isDelete,String city,Integer sex,Integer sort,
                                      String longitude,String latitude,String address,Long goodUserId,String userName,
                                      String content,Integer isRecommend,String circleId,String circleName);

    Map<String,Object> selectTalkByTalkId(Long talkId, Integer status, Long userId, Long byUserId,String longitude,String latitude);

    Talk selectById(Long talk);

    int addShare(Long talkId);


    Result queryUserFollow(Long userId);

    Result editPopularValue(JSONObject params);


    List<Map<String, Object>> queryByContent(String content,Long byUserId);

    Result queryTalkMap(JSONObject params);

    void sendTalkForTask(Long talkId);

    List<Map<String, Object>> queryList(String startTime,String endTime);
    List<Map<String, Object>> randomCommnet();

    void updateTalkNum(Integer talkId,Integer goodNum);
    void updateTalkViewNum(Integer talkId,Integer viewCount);

    /**
     * 修改动态的圈子id
     * @param talkId
     * @param circleId
     */
    void setTaliCircleId(Integer talkId,Integer circleId);

}
