package com.sqx.modules.talk.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.common.utils.DateUtils;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.entity.dto.UserDTO;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.common.dao.CommonInfoDao;
import com.sqx.modules.message.entity.MessageInfo;
import com.sqx.modules.message.service.MessageService;
import com.sqx.modules.talk.dao.CommentRepository;
import com.sqx.modules.talk.dao.TalkRepository;
import com.sqx.modules.talk.entity.Comment;
import com.sqx.modules.talk.entity.Talk;
import com.sqx.modules.talk.service.CommentService;
import com.sqx.modules.talk.utils.Result;
import com.sqx.modules.talk.utils.ResultUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 点赞
 */
@Slf4j
@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentRepository commentRepository;
    @Autowired
    private UserService userService;
    @Autowired
    private TalkRepository talkRepository;
    @Autowired
    private MessageService messageService;
    @Autowired
    private CommonInfoDao commonInfoDao;


    @Override
    public Page<Map<String, Object>> selectCommentPage(Integer page, Integer size, Long userId, Long talkId, Long byUserId) {
        Pageable pageable = PageRequest.of(page, size);
        return commentRepository.selectCommentPage(pageable, userId == null ? 0L : userId, talkId == null ? 0L : talkId, byUserId == null ? 0L : byUserId);
    }

    @Override
    public Result selectCommentPageV1(Integer page, Integer size, Long userId, Long talkId, Long byUserId) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Map<String, Object>> maps = commentRepository.selectCommentPage(pageable, userId == null ? 0L : userId, talkId == null ? 0L : talkId, byUserId == null ? 0L : byUserId);
        List<Map<String, Object>> list = new ArrayList<>();
        List<Map<String, Object>> content = maps.getContent();
        for (Map<String, Object> map : content) {
            Map<String, Object> newMap = new HashMap<>();
            newMap.putAll(map);
            String commentId = String.valueOf(newMap.get("commentId"));
            Pageable pageableParent = PageRequest.of(0, 3);
            Page<Map<String, Object>> maps1 = commentRepository.selectCommentParentIdPage(pageableParent, userId == null ? 0L : userId, talkId == null ? 0L : talkId, Long.parseLong(commentId), byUserId == null ? 0L : byUserId);
            List<Map<String, Object>> commentList = maps1.getContent();
            newMap.put("commentList", commentList);
            list.add(newMap);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("dataPage", maps);
        result.put("list", list);
        return ResultUtil.success(result);
    }

    @Override
    public IPage<Map<String, Object>> selectCommentPage(Integer page, Integer limit, Long userId, Long talkId, String userName,
                                                        String phone, String content, Long parentId) {
        return commonInfoDao.selectCommentPage(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, limit),
                userId == null ? 0L : userId, talkId == null ? 0L : talkId, userName, phone, content, parentId);
    }

    @Override
    public Page<Map<String, Object>> selectCommentParentIdPage(Integer page, Integer size, Long userId, Long talkId, Long parentId, Long byUserId) {
        Pageable pageable = PageRequest.of(page, size);
        return commentRepository.selectCommentParentIdPage(pageable, userId == null ? 0L : userId, talkId == null ? 0L : talkId, parentId, byUserId == null ? 0L : byUserId);
    }

    @Override
    public Result updateCommentGoodNum(Long commentId, Integer goodNum) {
        Comment comment = commentRepository.findById(commentId).orElse(null);
        comment.setGoodNum(goodNum);
        commentRepository.save(comment);
        return ResultUtil.success();
    }

    @Override
    public Result removeCommentById(Long commentId) {
        Comment comment = commentRepository.findById(commentId).orElse(null);
        comment.setIsDelete(1);
        commentRepository.save(comment);
        return ResultUtil.success();
    }


    @Override
    public Comment saveComment(Comment comment) {
        boolean content = false;
        if (StringUtils.isEmpty(comment.getContent())) {
            comment.setContent("[图片]");
            content = true;
        }
        MessageInfo messageInfo = new MessageInfo();
        messageInfo.setState(String.valueOf(4));
        if (comment.getParentId() == null || comment.getParentId() == 0) {
            comment.setParentId(0);
            Talk talk = talkRepository.findById(comment.getTalkId()).orElse(null);
            UserEntity userEntity = userService.selectUserById(talk.getUserId());
            UserEntity user = userService.selectUserById(comment.getUserId());
            if (userEntity != null && StringUtils.isNotEmpty(userEntity.getClientid())) {
                userService.pushToSingle("新的评论", user.getUserName() + ":" + comment.getContent(), userEntity.getClientid());
            }
            messageInfo.setContent(user.getUserName() + ":" + comment.getContent());
            messageInfo.setTitle("新的评论");
            messageInfo.setUserName(userEntity.getUserName());
            messageInfo.setUserId(String.valueOf(userEntity.getUserId()));
        } else {
            if (comment.getByUserId() == null) {
                Comment comment1 = commentRepository.findById(comment.getParentId().longValue()).orElse(null);
                UserEntity userEntity = userService.selectUserById(comment1.getUserId());
                UserEntity user = userService.selectUserById(comment.getUserId());
                if (userEntity != null && StringUtils.isNotEmpty(userEntity.getClientid())) {
                    userService.pushToSingle("评论回复", user.getUserName() + ":" + comment.getContent(), userEntity.getClientid());
                }
                messageInfo.setContent(user.getUserName() + ":" + comment.getContent());
                messageInfo.setTitle("评论回复");
                messageInfo.setUserName(userEntity.getUserName());
                messageInfo.setUserId(String.valueOf(userEntity.getUserId()));
            } else {
                UserEntity userEntity = userService.selectUserById(comment.getByUserId());
                UserEntity user = userService.selectUserById(comment.getUserId());
                if (userEntity != null && StringUtils.isNotEmpty(userEntity.getClientid())) {
                    userService.pushToSingle("评论回复", user.getUserName() + ":" + comment.getContent(), userEntity.getClientid());
                }
                messageInfo.setContent(user.getUserName() + ":" + comment.getContent());
                messageInfo.setTitle("评论回复");
                messageInfo.setUserName(userEntity.getUserName());
                messageInfo.setUserId(String.valueOf(userEntity.getUserId()));
            }

        }
        messageInfo.setType("1");
        messageInfo.setIsSee("0");
        messageInfo.setPlatformId(comment.getTalkId());
        messageService.saveBody(messageInfo);

        //判断是否有@好友
        /*String content = comment.getContent();
        if(content.contains("[userId:")){
            //包含关键词 进行匹配 寻找用户
            UserEntity userEntity1 = userService.selectUserById(comment.getUserId());
            try {
                Matcher matcher = pattern.matcher(content);
                while (matcher.find()) {
//                System.out.println("userId: " + matcher.group(1));
                    String userIdStr = matcher.group(1);
                    if(StringUtils.isNotEmpty(userIdStr)){
                        UserEntity userEntity = userService.selectUserById(Long.parseLong(userIdStr));
                        messageInfo = new MessageInfo();
                        messageInfo.setState(String.valueOf(5));
                        messageInfo.setContent(content);
                        messageInfo.setTitle(userEntity1.getUserName()+" 在评论中提到了你");
                        messageInfo.setUserName(userEntity.getUserName());
                        messageInfo.setUserId(String.valueOf(userEntity.getUserId()));
                        messageInfo.setType("1");
                        messageInfo.setPlatformId(comment.getTalkId());
                        messageService.saveBody(messageInfo);
                    }
                }
            }catch (Exception e){
                e.getMessage();
                log.error("解析好友出错："+content,e);
            }
        }*/
        String userIdStr = comment.getUserIdStr();
        if (StringUtils.isNotEmpty(userIdStr)) {
            UserEntity userEntity1 = userService.selectUserById(comment.getUserId());
            for (String userId : userIdStr.split(",")) {
                if (StringUtils.isNotEmpty(userIdStr)) {

                    UserEntity userEntity = userService.selectUserById(Long.parseLong(userId));
                    messageInfo = new MessageInfo();
                    messageInfo.setState(String.valueOf(5));
                    messageInfo.setContent(comment.getContent());
                    messageInfo.setTitle(userEntity1.getUserName() + " 在评论中提到了你");
                    messageInfo.setUserName(userEntity.getUserName());
                    messageInfo.setUserId(String.valueOf(userEntity.getUserId()));
                    messageInfo.setType("1");
                    messageInfo.setPlatformId(comment.getTalkId());
                    messageService.saveBody(messageInfo);
                }
            }
        }
        if (StringUtils.isEmpty(comment.getCreateTime())) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            comment.setCreateTime(sdf.format(new Date()));
        }
        if (content) {
            comment.setContent(null);
        }
        return commentRepository.save(comment);
    }

    @Override
    public void deleteComment(Long id) {
        Comment comment = commentRepository.findById(id).orElse(null);
        commentRepository.deleteById(id);
        if (comment.getParentId() != null && comment.getParentId() == 0) {
            //如果有二级评论 删除二级评论
            commentRepository.deleteCommentByParentId(comment.getCommentId());
        }
    }

    @Override
    public void updateCommentIsRecommend(Long id) {
        Comment comment = commentRepository.findById(id).orElse(null);
        if (comment.getIsRecommend() == null || comment.getIsRecommend() == 2) {
            comment.setIsRecommend(1);
        } else {
            comment.setIsRecommend(2);
        }
        commentRepository.save(comment);
    }

    @Transactional
    @Override
    public void autoTaskSaveComment(Integer talkId, String content, int randomInterval, LocalDateTime now, int isAutoCommont) {
        Comment comment = new Comment();
        comment.setContent(content);
        comment.setTalkId(Long.valueOf(talkId));
        MessageInfo messageInfo = new MessageInfo();
        messageInfo.setState(String.valueOf(5));
        comment.setParentId(0);
        //查询动态信息
        Talk talk = talkRepository.findById(comment.getTalkId()).orElse(null);
        isAutoCommont++;
        talk.setIsAutoComment(isAutoCommont);
        talk.setNextCommentInterval(randomInterval);
        talk.setAutoCommentTime(now);
        talkRepository.save(talk);
        //动态发布人信息
        UserEntity userEntity = userService.selectUserById(talk.getUserId());
        //随机查询一个系统用户
        UserDTO userDTO = userService.querySysUserForRand();
        if (userEntity != null && StringUtils.isNotEmpty(userEntity.getClientid())) {
            userService.pushToSingle("新的评论", userDTO.getUserName() + ":" + comment.getContent(), userEntity.getClientid());
        }
        comment.setUserId(userDTO.getUserId());
        comment.setCreateTime(DateUtils.format(new Date()));
        messageInfo.setContent(userDTO.getUserName() + ":" + comment.getContent());
        messageInfo.setTitle("新的评论");
        messageInfo.setUserName(userEntity.getUserName());
        messageInfo.setUserId(String.valueOf(userEntity.getUserId()));
        messageInfo.setType("1");
        messageInfo.setPlatformId(comment.getTalkId());
        messageService.saveBody(messageInfo);
        commentRepository.save(comment);
    }
}
