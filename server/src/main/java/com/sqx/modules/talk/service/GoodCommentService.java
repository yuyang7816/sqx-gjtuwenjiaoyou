package com.sqx.modules.talk.service;


import com.sqx.modules.talk.entity.GoodComment;
import com.sqx.modules.talk.entity.GoodTalk;

public interface GoodCommentService {

    GoodComment saveGoodComment(GoodComment goodsComment);

    void deleteGoodCommentById(Long id);


}
