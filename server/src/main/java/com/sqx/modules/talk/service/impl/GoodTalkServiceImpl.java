package com.sqx.modules.talk.service.impl;

import com.sqx.common.utils.Result;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.message.entity.MessageInfo;
import com.sqx.modules.message.service.MessageService;
import com.sqx.modules.talk.dao.GoodTalkRepository;
import com.sqx.modules.talk.dao.TalkRepository;
import com.sqx.modules.talk.entity.GoodTalk;
import com.sqx.modules.talk.entity.Talk;
import com.sqx.modules.talk.service.GoodTalkService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * 点赞
 */
@Service
@Slf4j
public class GoodTalkServiceImpl implements GoodTalkService {

    @Autowired
    private GoodTalkRepository goodTalkRepository;
    @Autowired
    private UserService userService;
    @Autowired
    private MessageService messageService;
    @Autowired
    private TalkRepository talkRepository;
    private ReentrantReadWriteLock reentrantReadWriteLock=new ReentrantReadWriteLock(true);

    @Override
    public GoodTalk saveGoodTalk(GoodTalk goodTalk){
        reentrantReadWriteLock.writeLock().lock();
        try {
            //根据动态id以及用户id查询点赞信息
            GoodTalk goodTalk1 = goodTalkRepository.selectGoodTalkCountByTalkIdAndUserId(goodTalk.getTalkId(), goodTalk.getUserId());
            if(goodTalk1!=null){
                //点赞信息存在 说明是取消点赞 删除数据
                goodTalkRepository.deleteById(goodTalk1.getGoodTalkId());
                return null;
            }else{
                if(StringUtils.isEmpty(goodTalk.getCreateTime())){
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    goodTalk.setCreateTime(sdf.format(new Date()));
                }
                Talk talk = talkRepository.findById(goodTalk.getTalkId()).orElse(null);
                UserEntity userEntity = userService.selectUserById(talk.getUserId());
                UserEntity user = userService.selectUserById(goodTalk.getUserId());
                if(userEntity!=null && StringUtils.isNotEmpty(userEntity.getClientid())){
                    //进行消息推送
                    userService.pushToSingle("动态点赞",user.getUserName()+"点赞了您的动态",userEntity.getClientid());
                }
                if(userEntity!=null){
                    MessageInfo messageInfo = new MessageInfo();
                    messageInfo.setState(String.valueOf(4));
                    messageInfo.setContent(user.getUserName()+"点赞了您的动态");
                    messageInfo.setTitle("动态点赞");
                    messageInfo.setUserName(userEntity.getUserName());
                    messageInfo.setUserId(String.valueOf(userEntity.getUserId()));
                    messageInfo.setIsSee("0");
                    messageInfo.setType("1");
                    messageInfo.setPlatformId(goodTalk.getTalkId());
                    messageService.saveBody(messageInfo);
                }
                //保存点赞数据
                return goodTalkRepository.save(goodTalk);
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
    public void deleteGoodTalkById(Long id){
        goodTalkRepository.deleteById(id);
    }


    @Override
    public int queryMyGoodCount(Long userId) {
        Integer i = goodTalkRepository.selectGoodTalkCountByTalkUserId(userId);
        return i;
    }

    @Override
    public Result selectGoodTalkCountByTalkIdList(Integer page,Integer size,Long talkId){
        page--;
        Pageable pageable = PageRequest.of(page, size);
        return Result.success().put("data",goodTalkRepository.selectGoodTalkCountByTalkIdList(pageable,talkId));
    }


}
