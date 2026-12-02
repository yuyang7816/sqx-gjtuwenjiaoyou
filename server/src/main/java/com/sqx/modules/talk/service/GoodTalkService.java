package com.sqx.modules.talk.service;


import com.sqx.common.utils.Result;
import com.sqx.modules.talk.entity.GoodTalk;

public interface GoodTalkService {

    GoodTalk saveGoodTalk(GoodTalk goodTalk);

    void deleteGoodTalkById(Long id);

    int queryMyGoodCount(Long userId);

    Result selectGoodTalkCountByTalkIdList(Integer page, Integer size, Long talkId);

}
