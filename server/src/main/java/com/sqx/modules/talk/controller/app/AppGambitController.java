package com.sqx.modules.talk.controller.app;


import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.sqx.common.annotation.SysLog;
import com.sqx.common.eum.BusinessEnum;
import com.sqx.common.utils.DateUtils;
import com.sqx.modules.app.entity.Risk;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.service.RiskService;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.common.service.CommonInfoService;
import com.sqx.modules.message.entity.MessageInfo;
import com.sqx.modules.message.service.MessageService;
import com.sqx.modules.talk.entity.*;
import com.sqx.modules.talk.service.*;
import com.sqx.modules.talk.utils.Result;
import com.sqx.modules.talk.utils.ResultUtil;
import com.sqx.modules.utils.BaiDuUtils;
import com.sqx.modules.utils.SenInfoCheckUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Random;

@Slf4j
@RestController
@Api(value = "论坛", tags = {"论坛"})
@RequestMapping(value = "/app/gambit")
public class AppGambitController {

    @Autowired
    private TalkService talkService;
    @Autowired
    private CommentService commentService;
    @Autowired
    private GoodTalkService goodTalkService;
    @Autowired
    private TalkRewardService talkRewardService;
    @Autowired
    private RiskService riskService;
    @Autowired
    private CommonInfoService commonInfoService;
    @Autowired
    private UserService userService;
    @Autowired
    private MessageService messageService;
    @Autowired
    private GoodCommentService goodCommentService;

    @PostMapping("/saveTalk")
    @ApiOperation("发布动态")
    @SysLog(value = "发布动态",type = "2")
    public Result saveTalk(@RequestBody Talk talk){
        String value1 = commonInfoService.findOne(850).getValue();
        if ("是".equals(value1)) {
            JSONObject jsonObject = BaiDuUtils.auditBaiDuText(talk.getContent());
            if (jsonObject == null) {
                return ResultUtil.error(500,"文本审核失败！");
            }
            log.error("百度云审核动态内容返回值：" + jsonObject.toJSONString());
            String conclusionType = jsonObject.getString("conclusionType");
            if (!"1".equals(conclusionType)) {
                JSONArray data = jsonObject.getJSONArray("data");
                JSONArray hits = data.getJSONObject(0).getJSONArray("hits");
                JSONArray words = hits.getJSONObject(0).getJSONArray("words");
                if (words.size() > 0) {
                    String string = words.getString(0);
                    return ResultUtil.error(500,"内容不合规关键词：" + string);
                } else {
                    return ResultUtil.error(500,"内容不合规：");
                }
            }
            talk.setStatus(2);
        }else{
            talk.setStatus(1);
        }
        if(StringUtils.isNotEmpty(talk.getVideoUrl())){
            talk.setStatus(1);
        }
        talkService.saveTalk(talk);
        MessageInfo messageInfo=new MessageInfo();
        Random rand = new Random();
        Integer content=rand.nextInt((50 - 30) + 1) + 30;
        messageInfo.setContent(String.valueOf(content));
        messageInfo.setPlatformId(talk.getTalkId());
        messageInfo.setUserId(String.valueOf(talk.getUserId()));
        messageInfo.setState("120");
        messageInfo.setCreateAt(DateUtils.format(new Date()));
        messageService.save(messageInfo);
        return ResultUtil.success();
    }

    @PostMapping("/updateTalk")
    @ApiOperation("修改动态")
    public Result updateTalk(@RequestBody Talk talk){
        String value1 = commonInfoService.findOne(850).getValue();
        if ("是".equals(value1)) {
            JSONObject jsonObject = BaiDuUtils.auditBaiDuText(talk.getContent());
            if (jsonObject == null) {
                return ResultUtil.error(500,"文本审核失败！");
            }
            log.error("百度云审核动态内容返回值：" + jsonObject.toJSONString());
            String conclusionType = jsonObject.getString("conclusionType");
            if (!"1".equals(conclusionType)) {
                JSONArray data = jsonObject.getJSONArray("data");
                JSONArray hits = data.getJSONObject(0).getJSONArray("hits");
                JSONArray words = hits.getJSONObject(0).getJSONArray("words");
                if (words.size() > 0) {
                    String string = words.getString(0);
                    return ResultUtil.error(500,"内容不合规关键词：" + string);
                } else {
                    return ResultUtil.error(500,"内容不合规：");
                }
            }
            talk.setStatus(2);
        }else{
            talk.setStatus(1);
        }
        talkService.updateTalk(talk);
        return ResultUtil.success();
    }


    @PostMapping("/updateTalkStatus")
    @ApiOperation("修改动态状态")
    public Result updateTalkStatus(Long talkId){
        talkService.updateTalkStatus(talkId);
        return ResultUtil.success();
    }

    @PostMapping("/updateTalkBrowseCount")
    @ApiOperation("修改动态浏览数量")
    public Result updateTalkBrowseCount(Long talkId,Integer adminBrowseCount){
        talkService.updateTalkBrowseCount(talkId, adminBrowseCount);
        return ResultUtil.success();
    }

    @PostMapping("/deleteTalk")
    @ApiOperation("用户端假删除状态")
    public Result deleteTalk(Long talkId){
        talkService.deleteTalk(talkId);
        return ResultUtil.success();
    }

    @PostMapping("/deleteTalkById")
    @ApiOperation("删除动态")
    public Result deleteTalkById(Long talkId){
        talkService.deleteTalkById(talkId);
        return ResultUtil.success();
    }

    @GetMapping("/selectTalkPage")
    @ApiOperation("查询动态")
    public Result selectTalkPage(Integer page, Integer size, Integer status, Long userId, Long byUserId, Long followUserId,
                                 Integer isDelete,String city,Integer sex,Integer sort,String longitude,String latitude,String address,
                                 Long goodUserId,String circleId,String circleName,Integer isRecommend){
        return ResultUtil.success(talkService.selectTalkPage(page, size,status,userId ,byUserId,followUserId,isDelete,city,sex,sort,
                longitude,latitude,address,goodUserId,null,null,isRecommend,circleId,circleName));
    }

    @GetMapping("/selectById")
    @ApiOperation("查询动态详情")
    public Result selectById(Long talkId){
        return ResultUtil.success(talkService.selectById(talkId));
    }

    @GetMapping("/selectTalkByTalkId")
    @ApiOperation("查询动态详情")
    public Result selectTalkPage(Long talkId, Integer status, Long userId, Long byUserId,String longitude,String latitude){
        return ResultUtil.success(talkService.selectTalkByTalkId(talkId,status,userId ,byUserId,longitude,latitude));
    }

    @GetMapping("/selectCommentPageAdmin")
    @ApiOperation("查询评论")
    public Result selectCommentPageAdmin(Integer page, Integer limit, Long userId, Long talkId,String userName,String phone,String content,Long parentId){
        return ResultUtil.success(commentService.selectCommentPage(page,limit,userId,talkId,userName,phone,content,parentId));
    }


    @PostMapping("/saveComment")
    @ApiOperation("发布评论")
    @SysLog(value = "发布评论",type = "2")
    public Result saveComment(@RequestBody Comment comment){
        String value1 = commonInfoService.findOne(850).getValue();
        if ("是".equals(value1) && StringUtils.isNotEmpty(comment.getContent())) {
            JSONObject jsonObject = BaiDuUtils.auditBaiDuText(comment.getContent());
            if (jsonObject == null) {
                return ResultUtil.error(500,"文本审核失败！");
            }
            log.error("百度云审核动态评论返回值：" + jsonObject.toJSONString());
            String conclusionType = jsonObject.getString("conclusionType");
            if (!"1".equals(conclusionType)) {
                JSONArray data = jsonObject.getJSONArray("data");
                JSONArray hits = data.getJSONObject(0).getJSONArray("hits");
                JSONArray words = hits.getJSONObject(0).getJSONArray("words");
                if (words.size() > 0) {
                    String string = words.getString(0);
                    return ResultUtil.error(500,"内容不合规关键词：" + string);
                } else {
                    return ResultUtil.error(500,"内容不合规：");
                }
            }
        }
        return ResultUtil.success(commentService.saveComment(comment));
    }


    @PostMapping("/deleteCommentById")
    @ApiOperation("删除评论")
    public Result deleteCommentById(Long commentId){
        commentService.deleteComment(commentId);
        return ResultUtil.success();
    }

    @PostMapping("/removeCommentById")
    @ApiOperation("删除评论")
    public Result removeCommentById(Long commentId){
        commentService.removeCommentById(commentId);
        return ResultUtil.success();
    }

    @GetMapping("/selectGoodTalkCountByTalkIdList")
    @ApiOperation("点赞列表")
    public com.sqx.common.utils.Result selectGoodTalkCountByTalkIdList(Integer page,Integer size,Long talkId){
        return goodTalkService.selectGoodTalkCountByTalkIdList(page, size, talkId);
    }

    @PostMapping("/saveGoodTalk")
    @ApiOperation("点赞动态")
    public Result saveGoodTalk(@RequestBody GoodTalk goodTalk){
        goodTalkService.saveGoodTalk(goodTalk);
        return ResultUtil.success();
    }

    @PostMapping("/saveGoodComment")
    @ApiOperation("点赞评论")
    public Result saveGoodComment(@RequestBody GoodComment goodComment){
        goodCommentService.saveGoodComment(goodComment);
        return ResultUtil.success();
    }


    @GetMapping("/selectCommentPage")
    @ApiOperation("查询评论")
    public Result selectCommentPage(Integer page, Integer size, Long userId, Long talkId,Long byUserId){
        return ResultUtil.success(commentService.selectCommentPage(page,size,userId,talkId,byUserId));
    }

    @GetMapping("/selectCommentPageV1")
    @ApiOperation("查询评论")
    public Result selectCommentPageV1(Integer page, Integer size, Long userId, Long talkId,Long byUserId){
        page--;
        return commentService.selectCommentPageV1(page,size,userId,talkId,byUserId);
    }

    @GetMapping("/selectCommentParentIdPage")
    @ApiOperation("查询评论详情")
    public Result selectCommentParentIdPage(Integer page, Integer size, Long userId, Long talkId, Long parentId,Long byUserId){
        return ResultUtil.success(commentService.selectCommentParentIdPage(page,size,userId,talkId,parentId,byUserId));
    }

    @GetMapping("/addShare")
    @ApiOperation("分享")
    public Result addShare(Long talkId){
        talkService.addShare(talkId);
        return ResultUtil.success();
    }

    @PostMapping("/insertTalkReward")
    @ApiOperation("打赏动态")
    public Result insertTalkReward(@RequestBody TalkReward talkReward){
        return talkRewardService.insertTalkReward(talkReward);
    }

    @PostMapping("/deleteTalkRewardById")
    @ApiOperation("删除打赏记录")
    public Result deleteTalkRewardById(Long rewardId){
        talkRewardService.deleteTalkReward(rewardId);
        return ResultUtil.success();
    }

    @GetMapping("/selectTalkRewardPage")
    @ApiOperation("查看打赏记录")
    public Result selectTalkRewardPage(Integer page, Integer size, Long talkId){
        return ResultUtil.success(talkRewardService.selectTalkRewardPage(page, size, talkId));
    }


}
