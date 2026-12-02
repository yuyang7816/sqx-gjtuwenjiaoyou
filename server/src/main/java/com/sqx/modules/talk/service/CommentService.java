package com.sqx.modules.talk.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.modules.talk.entity.Comment;
import com.sqx.modules.talk.utils.Result;
import org.springframework.data.domain.Page;

import java.time.LocalDateTime;
import java.util.Map;

public interface CommentService {

    Page<Map<String,Object>> selectCommentPage(Integer page, Integer size, Long userId, Long talkId,Long byUserId);

    Result selectCommentPageV1(Integer page,Integer size,Long userId,Long talkId,Long byUserId);

    IPage<Map<String,Object>> selectCommentPage(Integer page, Integer limit, Long userId, Long talkId, String userName, String phone, String content,Long parentId);

    Page<Map<String,Object>> selectCommentParentIdPage(Integer page, Integer size, Long userId, Long talkId, Long parentId,Long byUserId);

    Result updateCommentGoodNum(Long commentId, Integer goodNum);

    Result removeCommentById(Long commentId);

    Comment saveComment(Comment comment);

    void deleteComment(Long id);

    void updateCommentIsRecommend(Long id);

    void autoTaskSaveComment(Integer talkId, String content, int randomInterval, LocalDateTime now, int isAutoCommont);



}
