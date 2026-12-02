package com.sqx.modules.message.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.common.utils.DateUtils;
import com.sqx.common.utils.PageUtils;
import com.sqx.common.utils.Query;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.entity.UserFollow;
import com.sqx.modules.app.service.UserFollowService;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.configI18n.service.impl.ConfigI18nCacheService;
import com.sqx.modules.game.dao.GameDao;
import com.sqx.modules.languageType.entity.LanguageType;
import com.sqx.modules.languageType.service.LanguageTypeService;
import com.sqx.modules.message.dao.MessageInfoDao;
import com.sqx.modules.message.entity.MessageInfo;
import com.sqx.modules.message.service.MessageService;
import com.sqx.modules.talk.dao.CommentRepository;
import com.sqx.modules.talk.dao.TalkRepository;
import com.sqx.modules.talk.entity.Comment;
import com.sqx.modules.talk.entity.Talk;
import com.sqx.modules.talk.service.TalkService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * 消息
 */
@Service
public class MessageServiceImpl extends
        ServiceImpl<MessageInfoDao, MessageInfo> implements MessageService {

    @Autowired
    private MessageInfoDao messageInfoDao;
    @Autowired
    private UserService userService;
    @Autowired
    private TalkService talkService;
    @Autowired
    private TalkRepository talkRepository;
    @Autowired
    private GameDao gameDao;
    @Autowired
    private CommentRepository commentRepository;
    @Autowired
    private UserFollowService userFollowService;
    @Autowired
    private LanguageTypeService languageTypeService;
    @Autowired
    private ConfigI18nCacheService configI18nCacheService;
    private ReentrantReadWriteLock reentrantReadWriteLock=new ReentrantReadWriteLock(true);

    @Override
    public Result auditMessage(Long messageId,Integer status,String auditContent){
        MessageInfo messageInfo = baseMapper.selectById(messageId);
        messageInfo.setStatus(status);
        UserEntity byId = userService.getById(messageInfo.getByUserId());
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        if(status==2){
            if(byId.getStatus().equals(1)){
                //2封号
                byId.setStatus(2);
                userService.updateById(byId);
                //动态下架
                talkRepository.updateTalkStatusByUserId(byId.getUserId());
                MessageInfo messageInfos = new MessageInfo();
                messageInfos.setContent("当前账号存在违规行为，已被系统封禁，如有疑问，请联系客服！");
                messageInfos.setTitle("账号封禁通知");
                messageInfos.setState(String.valueOf(5));
                messageInfos.setUserName(byId.getUserName());
                messageInfos.setUserId(String.valueOf(byId.getUserId()));
                messageInfos.setCreateAt(sdf.format(new Date()));
                messageInfos.setIsSee("0");
                baseMapper.insert(messageInfos);
            }

        }else if(status==3){
            //3下架
            if(messageInfo.getPlatform()==3){
                Talk talk = talkRepository.findById(messageInfo.getPlatformId()).orElse(null);
                if(talk!=null && (talk.getIsDelete()==null || talk.getIsDelete()!=1)){
                    byId = userService.getById(talk.getUserId());
                    talkService.deleteTalk(messageInfo.getPlatformId());
                    MessageInfo messageInfos = new MessageInfo();
                    String content=talk.getContent();
                    if(content.length()>5){
                        content=content.substring(0,5)+"...";
                    }
                    messageInfos.setContent("您发布的动态："+content+"，涉及违规，已做删除处理,如有疑问请联系客服！");
                    messageInfos.setTitle("动态封禁通知");
                    messageInfos.setState(String.valueOf(5));
                    messageInfos.setUserName(byId.getUserName());
                    messageInfos.setUserId(String.valueOf(byId.getUserId()));
                    messageInfos.setCreateAt(sdf.format(new Date()));
                    messageInfos.setIsSee("0");
                    messageInfo.setType("1");
                    messageInfo.setPlatformId(talk.getTalkId());
                    baseMapper.insert(messageInfos);
                }
            }else if(messageInfo.getPlatform()==5){
                Comment comment = commentRepository.findById(messageInfo.getPlatformId()).orElse(null);
                if(comment!=null){
                    byId = userService.getById(comment.getUserId());
                    talkService.deleteTalk(messageInfo.getPlatformId());
                    MessageInfo messageInfos = new MessageInfo();
                    String content=comment.getContent();
                    if(content.length()>5){
                        content=content.substring(0,5)+"...";
                    }
                    messageInfos.setContent("您发布的评论："+content+"，涉及违规，已做删除处理,如有疑问请联系客服！");
                    messageInfos.setTitle("评论删除通知");
                    messageInfos.setState(String.valueOf(5));
                    messageInfos.setUserName(byId.getUserName());
                    messageInfos.setUserId(String.valueOf(byId.getUserId()));
                    messageInfos.setCreateAt(sdf.format(new Date()));
                    messageInfos.setIsSee("0");
                    messageInfo.setType("1");
                    messageInfo.setPlatformId(comment.getTalkId());
                    baseMapper.insert(messageInfos);
                }
            }
        }
        messageInfo.setAuditContent(auditContent);
        baseMapper.updateById(messageInfo);
        return Result.success();
    }


    @Override
    public PageUtils selectMessageList(Map<String,Object> params){
        Long userId = (Long)params.get("userId");
        Integer state = (Integer)params.get("state");
        Integer type = (Integer)params.get("type");
        Integer platform = (Integer)params.get("platform");
        Integer status = (Integer)params.get("status");
        Object platformId = params.get("platformId");
        Object phone = params.get("phone");

        IPage<MessageInfo> page = this.page(
                new Query<MessageInfo>().getPage(params),
                new QueryWrapper<MessageInfo>()
                        .eq(userId!=null,"user_id", userId)
                        .eq(state!=null,"state", state)
                        .and(state==null,Wrapper -> Wrapper.eq("state", "4").or().eq("state ","5"))
                        .eq(type!=null,"type", type)
                        .eq(status!=null,"status", status)
                        .eq(platform!=null,"platform", platform)
                        .eq(phone!=null && StringUtils.isNotEmpty(String.valueOf(phone)),"phone", phone)
                        .eq(platformId!=null,"platform_id", platformId)
                        .orderByDesc("create_at")
        );
        List<MessageInfo> records = page.getRecords();
        if(records.size()>0){
            for(MessageInfo messageInfo:records){
                if(messageInfo.getUserId()!=null){
                    UserEntity user = userService.getById(messageInfo.getUserId());
                    if(user!=null){
                        messageInfo.setUserName(user.getUserName());
                        messageInfo.setUserEntity(user);
                    }
                }
                if(messageInfo.getByUserId()!=null){
                    UserEntity user = userService.getById(messageInfo.getByUserId());
                    if(user!=null){
                        messageInfo.setByUserName(user.getUserName());
                        messageInfo.setByUserEntity(user);
                    }
                    if(userId != null && !"3".equals(String.valueOf(state))){
                        QueryWrapper<UserFollow> queryWrapper = new QueryWrapper<>();
                        queryWrapper.eq("user_id", userId);
                        queryWrapper.eq("follow_user_id", messageInfo.getByUserId());
                        int count = userFollowService.count(queryWrapper);
                        count=count+1;
                        messageInfo.setStatus(count);
                    }
                }
            }
        }
        return new PageUtils(page);
    }

    @Override
    public int saveBody(MessageInfo messageInfo){
        int result=0;
        reentrantReadWriteLock.writeLock().lock();
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date now = new Date();
            messageInfo.setStatus(0);
            messageInfo.setCreateAt(sdf.format(now));
            if(StringUtils.isNotEmpty(messageInfo.getState()) && "300".equals(messageInfo.getState())){
                MessageInfo messageInfo1 = baseMapper.selectOne(new QueryWrapper<MessageInfo>().eq("state", 300).eq("user_id", messageInfo.getUserId()).eq("by_user_id", messageInfo.getByUserId()));
                if(messageInfo1!=null){
                    messageInfo1.setCreateAt(DateUtils.format(new Date()));
                    result=baseMapper.updateById(messageInfo1);
                }else{
                    messageInfo.setCreateAt(DateUtils.format(new Date()));
                    result=messageInfoDao.insert(messageInfo);
                }
            }else{
                result=messageInfoDao.insert(messageInfo);
            }
        }catch (Exception e){
            e.printStackTrace();
            log.error("添加消息出错："+e.getMessage(),e);
        }finally {
            reentrantReadWriteLock.writeLock().unlock();
        }
        return result;
    }

    @Override
    public int update(MessageInfo messageInfo){
        return messageInfoDao.updateById(messageInfo);
    }

    @Override
    public int delete(Long id){
        return messageInfoDao.deleteById(id);
    }

    @Override
    public MessageInfo selectMessageById(Long id){
        return messageInfoDao.selectById(id);
    }

    @Override
    public int updateSendState(Long userId, Integer state) {
        return messageInfoDao.updateSendState(userId, state);
    }

    @Override
    public Result selectActivityMessageList(Integer page,Integer limit,Long userId,Long byUserId){
        IPage<MessageInfo> messageInfoIPage = messageInfoDao.selectActivityMessageList(new Page<>(page,limit),userId,byUserId);
        List<MessageInfo> records = messageInfoIPage.getRecords();
        for (MessageInfo messageInfo:records){
            messageInfo.setUserEntity(userService.getById(Long.parseLong(messageInfo.getUserId())));
            messageInfo.setByUserEntity(userService.getById(Long.parseLong(messageInfo.getByUserId())));
        }
        return Result.success().put("data",messageInfoIPage);
    }

    @Override
    public Result selectActivitySignList(Integer page,Integer limit,Long activityId,String activityName,String userName,String phone){
        IPage<MessageInfo> messageInfoIPage = messageInfoDao.selectPage(new Page<>(page, limit),
                new QueryWrapper<MessageInfo>()
                        .eq("state",110)
                        .eq(activityId!=null,"platform_id",activityId)
                        .like(userName!=null,"user_name",userName)
                        .like(phone!=null,"phone",phone)
                        .like(StringUtils.isNotEmpty(activityName),"content",activityName)
                        .orderByDesc("create_at"));
        return Result.success().put("data",messageInfoIPage);
    }

    @Override
    public void updateMessageStatus(Long userId) {
        MessageInfo messageInfo = messageInfoDao.selectOne(new QueryWrapper<MessageInfo>().eq("user_id", userId).eq("state", 50));
        if (ObjectUtil.isNotEmpty(messageInfo)){
            messageInfo.setStatus(1);
            messageInfoDao.updateById(messageInfo);
        }
    }

    @Override
    public void saveTranslation(MessageInfo messageInfo, String titleCode, String[] titleParams, String contentCode, String[] contentParams) {
        List<LanguageType> languageTypeList = languageTypeService.getEnableLanguageTypeList();

        for (LanguageType languageType : languageTypeList) {
            String language = languageType.getLanguage();

            String title = configI18nCacheService.getConfigI18nValueFromCache(titleCode, titleParams, language);
            messageInfo.setTitle(title);
            if (StringUtils.isNotBlank(contentCode)){
                String content = configI18nCacheService.getConfigI18nValueFromCache(contentCode, contentParams, language);
                messageInfo.setContent(content);
            } else {
                messageInfo.setContent(contentParams[0]);
            }

            messageInfo.setLanguageType(language);
            messageInfo.setLanguageName(languageType.getRemark());

            messageInfoDao.insert(messageInfo);
        }
    }
}
