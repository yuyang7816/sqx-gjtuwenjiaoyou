package com.sqx.modules.talk.service.impl;

import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.message.entity.MessageInfo;
import com.sqx.modules.message.service.MessageService;
import com.sqx.modules.talk.dao.CommentRepository;
import com.sqx.modules.talk.dao.GoodCommentRepository;
import com.sqx.modules.talk.dao.GoodTalkRepository;
import com.sqx.modules.talk.dao.TalkRepository;
import com.sqx.modules.talk.entity.Comment;
import com.sqx.modules.talk.entity.GoodComment;
import com.sqx.modules.talk.entity.GoodTalk;
import com.sqx.modules.talk.entity.Talk;
import com.sqx.modules.talk.service.CommentService;
import com.sqx.modules.talk.service.GoodCommentService;
import com.sqx.modules.talk.service.GoodTalkService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * 点赞
 */
@Service
@Slf4j
public class GoodCommentServiceImpl implements GoodCommentService {

    @Autowired
    private GoodCommentRepository goodCommentRepository;
    @Autowired
    private UserService userService;
    @Autowired
    private MessageService messageService;
    @Autowired
    private CommentRepository commentRepository;
    private ReentrantReadWriteLock reentrantReadWriteLock=new ReentrantReadWriteLock(true);

    @Override
    public GoodComment saveGoodComment(GoodComment goodComment){
        reentrantReadWriteLock.writeLock().lock();
        try {
            GoodComment goodComment1 = goodCommentRepository.selectGoodCommentCountByCommentIdAndUserId(goodComment.getCommentId(), goodComment.getUserId());
            if(goodComment1!=null){
                goodCommentRepository.deleteById(goodComment1.getGoodCommentId());
                return null;
            }else{
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                goodComment.setCreateTime(sdf.format(new Date()));

                Comment comment = commentRepository.findById(goodComment.getCommentId()).orElse(null);
                UserEntity userEntity = userService.selectUserById(comment.getUserId());
                UserEntity user = userService.selectUserById(goodComment.getUserId());
                if(userEntity!=null && StringUtils.isNotEmpty(userEntity.getClientid())){
                    userService.pushToSingle("评论点赞",user.getUserName()+"点赞了您的评论",userEntity.getClientid());
                }
                if(userEntity!=null) {
                    MessageInfo messageInfo = new MessageInfo();
                    messageInfo.setState(String.valueOf(4));
                    messageInfo.setContent(user.getUserName() + "点赞了您的评论");
                    messageInfo.setTitle("评论点赞");
                    messageInfo.setUserName(userEntity.getUserName());
                    messageInfo.setUserId(String.valueOf(userEntity.getUserId()));
                    messageInfo.setIsSee("0");
                    messageInfo.setType("1");
                    messageInfo.setPlatformId(comment.getTalkId());
                    messageService.saveBody(messageInfo);
                }

                return goodCommentRepository.save(goodComment);
            }
        }catch (Exception e){
            e.printStackTrace();
            log.error("点赞异常："+e.getMessage(),e);
        }finally {
            reentrantReadWriteLock.writeLock().unlock();
        }
        return null;
    }

    @Override
    public void deleteGoodCommentById(Long id){
        goodCommentRepository.deleteById(id);
    }







}
