package com.sqx.modules.talk.service.impl;


import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sqx.common.eum.BusinessEnum;
import com.sqx.common.utils.DateUtils;
import com.sqx.modules.app.service.UserFollowService;
import com.sqx.modules.common.dao.CommonInfoDao;
import com.sqx.modules.message.entity.MessageInfo;
import com.sqx.modules.message.service.MessageService;
import com.sqx.modules.talk.dao.TalkRepository;
import com.sqx.modules.talk.entity.Talk;
import com.sqx.modules.talk.entity.dto.TalkDTO;
import com.sqx.modules.talk.service.CommentService;
import com.sqx.modules.talk.service.GoodTalkService;
import com.sqx.modules.talk.service.TalkService;
import com.sqx.modules.talk.utils.Result;
import com.sqx.modules.talk.utils.ResultUtil;
import com.sqx.modules.utils.LocalDateTimeUtils;
import me.chanjar.weixin.common.util.DataUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * 动态
 */
@Service
public class TalkServiceImpl implements TalkService {

    @Autowired
    private TalkRepository talkRepository;
    @Autowired
    private CommentService commentService;
    @Autowired
    private CommonInfoDao commonInfoDao;
    @Autowired
    private MessageService messageService;
    @Autowired
    private UserFollowService userFollowService;
    @Autowired
    private GoodTalkService goodTalkService;

    @Override
    public Talk saveTalk(Talk talk){
        if(talk.getStatus()!=null && talk.getStatus()==1){
            talk.setStatus(1);
        }else if (talk.getStatus().equals(4)){
            talk.setStatus(4);
        }else {
            talk.setStatus(2);
        }
        talk.setShareNum(0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        talk.setCreateTime(sdf.format(new Date()));
        return talkRepository.save(talk);
    }

    @Override
    public Talk updateTalk(Talk talk){
        if(talk.getStatus()!=null && talk.getStatus()==1){
            talk.setStatus(1);
        }else if (talk.getStatus().equals(4)){
            talk.setStatus(4);
        }else{
            talk.setStatus(2);
        }
        return talkRepository.save(talk);
    }

    @Override
    public Result updateTalkStatus(Long talkId){
        Talk talk = talkRepository.findById(talkId).orElse(null);
        if(talk.getStatus().equals(2)){
            talk.setStatus(3);
        }else{
            talk.setStatus(1);
        }
        talkRepository.save(talk);
        return ResultUtil.success();
    }

    @Override
    public Result updateTalkBrowseCount(Long talkId,Integer adminBrowseCount){
        Talk talk = talkRepository.findById(talkId).orElse(null);
        talk.setVirtualViewCount(adminBrowseCount);
        talkRepository.save(talk);
        return ResultUtil.success();
    }

    @Override
    public Result updateTalkIsRecommend(Long talkId,Integer isRecommend){
        Talk talk = talkRepository.findById(talkId).orElse(null);
        talk.setIsRecommend(isRecommend);
        talkRepository.save(talk);
        return ResultUtil.success();
    }



    @Override
    public Result updateTalkGoodNum(Long talkId,Integer goodNum){
        Talk talk = talkRepository.findById(talkId).orElse(null);
        talk.setGoodNum(goodNum);
        talkRepository.save(talk);
        return ResultUtil.success();
    }



    @Override
    public Result updateTalkStatus(Long talkId,Integer status,String auditContent){
        Talk talk = talkRepository.findById(talkId).orElse(null);
        talk.setStatus(status);
        talk.setAuditContent(auditContent);
        talkRepository.save(talk);
        return ResultUtil.success();
    }

    @Override
    public Result deleteTalk(Long talkId){
        Talk talk = talkRepository.findById(talkId).orElse(null);
        talk.setIsDelete(1);
        talkRepository.save(talk);
        return ResultUtil.success();
    }


    @Override
    public void deleteTalkById(Long id){
        talkRepository.deleteById(id);
    }

    @Override
    public Map<String,Object> selectTalkPage(Integer page,Integer size,Integer status,Long userId,Long byUserId,Long followUserId,
                                             Integer isDelete,String city,Integer sex,Integer sort,String longitude,String latitude,
                                             String address,Long goodUserId,String userName,String contents,Integer isRecommend,
                                             String circleId,String circleName){
        Map<String,Object> result=new HashMap<>();
        page=page+1;
        IPage<Map<String, Object>> mapIPage = commonInfoDao.selectTalkPage(new Page<>(page, size), status, userId, byUserId,
                followUserId,isDelete,city,sex,sort,longitude,latitude,address,goodUserId,userName,contents,isRecommend,circleId,circleName);
        List<Map<String, Object>> content = mapIPage.getRecords();
        List<Map<String, Object>> list=new ArrayList<>();
        for(int i =0;i<content.size();i++){
            Map<String,Object> newMap=new HashMap<>();
            Map<String, Object> map=content.get(i);
            newMap.putAll(map);
            list.add(newMap);
        }
        result.put("list",list);
        result.put("page",mapIPage);
        return result;

    }

    @Override
    public Map<String,Object> selectTalkByTalkId(Long talkId,Integer status,Long userId,Long byUserId,String longitude,String latitude){
        if(byUserId!=null){
            Random rand = new Random();
            Integer content=rand.nextInt((50 - 30) + 1) + 30;
            Talk talk = talkRepository.findById(talkId).orElse(null);
            if(talk.getVirtualViewCount()!=null){
                talk.setVirtualViewCount(talk.getVirtualViewCount()+content);
            }else{
                talk.setVirtualViewCount(content);
            }
            talkRepository.save(talk);
        }
        Map<String, Object> map = talkRepository.selectTalkByTalkId(talkId, status == null ? 0 : status, userId == null ? 0 : userId, byUserId,longitude,latitude);
        Map<String, Object> result = new HashMap<>(map);
        return result;
    }

    @Override
    public Talk selectById(Long talk){
        Talk talk1 = talkRepository.findById(talk).orElse(null);
        return talk1;
    }

    @Override
    public int addShare(Long talkId){
        return talkRepository.updateAddShareNum(talkId);
    }


    @Override
    public Result queryUserFollow(Long userId) {
        Map<String, Object> resultMap = new HashMap<>();
        //我关注的
        int myFocuesCount = userFollowService.queryCount(userId, null);
        //关注我的
        int myFansCount = userFollowService.queryCount(null, userId);
        //获赞数
        int myGoodCount = goodTalkService.queryMyGoodCount(userId);
        resultMap.put("focuesCount",myFocuesCount);
        resultMap.put("fansCount",myFansCount);
        resultMap.put("goodCount",myGoodCount);
        return ResultUtil.success(resultMap);
    }

    @Override
    public Result editPopularValue(JSONObject params) {
        Long talkId = params.getLong("talkId");
        Integer value = params.getInteger("value");
        if (ObjectUtil.isEmpty(talkId)){
            return ResultUtil.error(500,"动态id不可以为空！");
        }
        if (ObjectUtil.isEmpty(value)){
            return ResultUtil.error(500,"人气值不可以为空！");
        }
        int i = talkRepository.editTalkPopu(talkId, value);
        if (i>0){
            return ResultUtil.success();
        }else {
            return ResultUtil.error(500,"修改失败，请联系管理员");
        }
    }

    @Override
    public List<Map<String, Object>> queryByContent(String content,Long byUserId) {
        List<Map<String, Object>> maps = commonInfoDao.searchTalk(content,byUserId);
        return maps;
    }

    @Override
    public Result queryTalkMap(JSONObject params) {
        Integer way = params.getInteger("way");
        if (ObjectUtil.isEmpty(way)){
            return ResultUtil.error(500,"查询日期类型不可以为空");
        }
        String string = params.getString("date");
        if (StringUtils.isEmpty(string)){
            return ResultUtil.error(500,"日期不可以为空！");
        }
        LocalDate parse = LocalDate.parse(string);
        Map<String, Object> maps = null;
        if (way.equals(1)){
            //天
            String startTime = LocalDateTimeUtils.dateFormatter(LocalDateTimeUtils.todayStartTime(parse),LocalDateTimeUtils.YYYY_MM_DD_HH_MM_SS);
            String endTime = LocalDateTimeUtils.dateFormatter(LocalDateTimeUtils.todayEndTime(parse),LocalDateTimeUtils.YYYY_MM_DD_HH_MM_SS);
            maps = talkRepository.queryTalkMap(startTime.toString(),endTime.toString());
        }else if (way.equals(2)){
            //月
            String startTime = LocalDateTimeUtils.dateFormatter(LocalDateTimeUtils.monthStartTime(parse),LocalDateTimeUtils.YYYY_MM_DD_HH_MM_SS);
            String endTime = LocalDateTimeUtils.dateFormatter(LocalDateTimeUtils.monthEndTime(parse),LocalDateTimeUtils.YYYY_MM_DD_HH_MM_SS);
            maps = talkRepository.queryTalkMap(startTime.toString(),endTime.toString());;
        }else if (way.equals(3)){
            String startTime = LocalDateTimeUtils.dateFormatter(LocalDateTimeUtils.yearStartTime(parse),LocalDateTimeUtils.YYYY_MM_DD_HH_MM_SS);
            String endTime = LocalDateTimeUtils.dateFormatter(LocalDateTimeUtils.yearEndTime(parse),LocalDateTimeUtils.YYYY_MM_DD_HH_MM_SS);
            maps = talkRepository.queryTalkMap(startTime.toString(),endTime.toString());;
        }
        return ResultUtil.success(maps);
    }

    @Override
    public void sendTalkForTask(Long talkId) {
        //修改动态状态
        Talk talk = talkRepository.findById(talkId).orElse(null);
        if (ObjectUtil.isNotEmpty(talk)){
            Integer status = talk.getStatus();
            if (status.equals(4)){
                //如果状态是4 待发布 则修改为二
                talk.setStatus(2);
                talk.setCreateTime(DateUtils.format(new Date()));
                //重置评论时间---用于计算发布后多少分钟后进行评论
                talk.setAutoCommentTime(LocalDateTime.now());
                talkRepository.saveAndFlush(talk);
            }
        }
    }

    @Override
    public List<Map<String, Object>> queryList(String startTime,String endTime) {
        List<Map<String, Object>> talkDTOS = talkRepository.queryTalkForCommnet(startTime, endTime);
        return talkDTOS;
    }

    @Override
    public List<Map<String, Object>> randomCommnet() {
        List<Map<String, Object>> talkDTOS = talkRepository.randomCommnet();
        return talkDTOS;
    }

    @Override
    public void updateTalkNum(Integer talkId, Integer goodNum) {
        Talk talk = talkRepository.findById(Long.valueOf(talkId)).orElse(null);
        if (ObjectUtil.isNotEmpty(talk)){
            talkRepository.updateTalkGoodNum(talk.getTalkId(),BusinessEnum.TASK_STATUS_COMPLETE.getCode(),goodNum);
        }
    }

    @Override
    public void updateTalkViewNum(Integer talkId, Integer viewCount) {
        Talk talk = talkRepository.findById(Long.valueOf(talkId)).orElse(null);
        if (ObjectUtil.isNotEmpty(talk)){
            Integer virtualViewCount = talk.getVirtualViewCount();
            if (ObjectUtil.isNotEmpty(virtualViewCount)){
                int totalCount = viewCount + virtualViewCount;
                talkRepository.updateTalkViewCount(talk.getTalkId(),BusinessEnum.TASK_STATUS_COMPLETE.getCode(),totalCount);
            }else {
                talkRepository.updateTalkViewCount(talk.getTalkId(),BusinessEnum.TASK_STATUS_COMPLETE.getCode(),viewCount);
            }
        }
    }

    @Override
    public void setTaliCircleId(Integer talkId, Integer circleId) {
        talkRepository.setTaliCircleId(talkId,circleId);
    }



}
