package com.sqx.modules.talk.controller;


import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.sqx.common.eum.BusinessEnum;
import com.sqx.modules.talk.entity.*;
import com.sqx.modules.talk.service.*;
import com.sqx.modules.talk.utils.Result;
import com.sqx.modules.talk.utils.ResultUtil;
import com.sqx.modules.utils.BaiDuUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Random;

@RestController
@Api(value = "论坛", tags = {"论坛"})
@RequestMapping(value = "/gambit")
public class GambitController {

    @Autowired
    private TalkService talkService;
    @Autowired
    private CommentService commentService;
    @Autowired
    private GoodTalkService goodTalkService;
    @Autowired
    private TalkRewardService talkRewardService;



    @PostMapping("/saveTalk")
    @ApiOperation("发布动态")
    public Result saveTalk(@RequestBody Talk talk){
        talkService.saveTalk(talk);
        return ResultUtil.success();
    }

    @PostMapping("/updateTalk")
    @ApiOperation("修改动态")
    public Result updateTalk(@RequestBody Talk talk){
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

    @PostMapping("/updateTalkIsRecommend")
    @ApiOperation("修改动态推荐")
    public Result updateTalkIsRecommend(Long talkId,Integer isRecommend){
        talkService.updateTalkIsRecommend(talkId, isRecommend);
        return ResultUtil.success();
    }

    @PostMapping("/updateTalkGoodNum")
    @ApiOperation("修改动态点赞数量")
    public Result updateTalkGoodNum(Long talkId,Integer goodNum){
        talkService.updateTalkGoodNum(talkId, goodNum);
        return ResultUtil.success();
    }

    @PostMapping("/updateCommentGoodNum")
    @ApiOperation("修改动态点赞数量")
    public Result updateCommentGoodNum(Long commentId,Integer goodNum){
        commentService.updateCommentGoodNum(commentId, goodNum);
        return ResultUtil.success();
    }


    @PostMapping("/auditTalkStatus")
    @ApiOperation("修改动态状态")
    public Result updateTalkStatus(Long talkId,Integer status,String auditContent){
        talkService.updateTalkStatus(talkId,status,auditContent);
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
                                 Integer isDelete,String city,Integer sex,Integer sort,String longitude,String latitude,
                                 String address,Long goodUserId,String userName,String content,Integer isRecommend,
                                 String circleId,String circleName){
        return ResultUtil.success(talkService.selectTalkPage(page, size,status,userId ,byUserId,followUserId,isDelete,city,sex,sort,
                longitude,latitude,address,goodUserId,userName,content,isRecommend,circleId,circleName));
    }

    @PostMapping("/deleteTalk")
    @ApiOperation("用户端假删除状态")
    public Result deleteTalk(Long talkId){
        talkService.deleteTalk(talkId);
        return ResultUtil.success();
    }

    @GetMapping("/selectTalkByTalkId")
    @ApiOperation("查询动态详情")
    public Result selectTalkPage(Long talkId, Integer status, Long userId, Long byUserId,String longitude,String latitude){
        return ResultUtil.success(talkService.selectTalkByTalkId(talkId,status,userId ,byUserId,longitude,latitude));
    }


    @PostMapping("/saveComment")
    @ApiOperation("发布评论")
    public Result saveComment(@RequestBody Comment comment){
        commentService.saveComment(comment);
        return ResultUtil.success();
    }

    @PostMapping("/updateCommentIsRecommend")
    @ApiOperation("修改评论置顶")
    public Result updateCommentIsRecommend(Long commentId){
        commentService.updateCommentIsRecommend(commentId);
        return ResultUtil.success();
    }

    @PostMapping("/deleteCommentById")
    @ApiOperation("删除评论")
    public Result deleteCommentById(Long commentId){
        commentService.deleteComment(commentId);
        return ResultUtil.success();
    }

    @PostMapping("/saveGoodTalk")
    @ApiOperation("点赞动态")
    public Result saveGoodTalk(@RequestBody GoodTalk goodTalk){
        goodTalkService.saveGoodTalk(goodTalk);
        return ResultUtil.success();
    }


    @GetMapping("/selectCommentPage")
    @ApiOperation("查询评论")
    public Result selectCommentPage(Integer page, Integer size, Long userId, Long talkId,Long byUserId){
        return ResultUtil.success(commentService.selectCommentPage(page,size,userId,talkId,byUserId));
    }

    @GetMapping("/selectCommentParentIdPage")
    @ApiOperation("查询评论详情")
    public Result selectCommentParentIdPage(Integer page, Integer size, Long userId, Long talkId, Long parentId,Long byUserId){
        return ResultUtil.success(commentService.selectCommentParentIdPage(page,size,userId,talkId,parentId,byUserId));
    }

    @GetMapping("/selectCommentPageAdmin")
    @ApiOperation("查询评论")
    public Result selectCommentPageAdmin(Integer page, Integer limit, Long userId, Long talkId,String userName,String phone,String content,Long parentId){
        return ResultUtil.success(commentService.selectCommentPage(page,limit,userId,talkId,userName,phone,content,parentId));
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

    /*
    * 查询用户点赞 粉丝 关注的数量
    * */
    @ApiOperation("查询用户的点赞、粉丝、关注数量")
    @GetMapping("/queryUserCount/{userId}")
    public Result queryUserFllow(@PathVariable Long userId){
        Result result = talkService.queryUserFollow(userId);
        return result;
    }



    @ApiOperation("修改人气值")
    @PostMapping("/editPopular")
    public Result editPopularValue(@RequestBody JSONObject params){
        Result result = talkService.editPopularValue(params);
        return result;
    }


    @ApiOperation("统计动态状态数量")
    @PostMapping("/talkMap")
    public Result queryTalkMap(@RequestBody JSONObject params){
        Result result = talkService.queryTalkMap(params);
        return result;
    }


}
