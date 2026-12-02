package com.sqx.modules.comment.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.common.utils.DateUtils;
import com.sqx.common.utils.PageUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.comment.entity.VirtualComment;
import com.sqx.modules.comment.entity.VirtualCommentClassify;
import com.sqx.modules.comment.service.VirtualCommentClassifyService;
import com.sqx.modules.comment.service.VirtualCommentService;
import com.sqx.modules.talk.entity.Comment;
import com.sqx.modules.talk.entity.GoodTalk;
import com.sqx.modules.talk.service.CommentService;
import com.sqx.modules.talk.service.GoodTalkService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Random;

@RestController
@Api(value = "虚拟评论", tags = {"虚拟评论"})
@RequestMapping(value = "/virtualComment")
public class VirtualCommentController {

    @Autowired
    private VirtualCommentClassifyService virtualCommentClassifyService;
    @Autowired
    private VirtualCommentService virtualCommentService;
    @Autowired
    private UserService userService;
    @Autowired
    private CommentService commentService;
    @Autowired
    private GoodTalkService goodTalkService;


    @PostMapping("/insertVirtualCommentClassify")
    @ApiOperation("添加虚拟评论分类")
    public Result insertVirtualCommentClassify(@RequestBody VirtualCommentClassify virtualCommentClassify){
        virtualCommentClassify.setCreateTime(DateUtils.format(new Date()));
        virtualCommentClassifyService.save(virtualCommentClassify);
        return Result.success();
    }

    @PostMapping("/updateVirtualCommentClassify")
    @ApiOperation("修改虚拟评论分类")
    public Result updateVirtualCommentClassify(@RequestBody VirtualCommentClassify virtualCommentClassify){
        virtualCommentClassifyService.updateById(virtualCommentClassify);
        return Result.success();
    }

    @PostMapping("/deleteVirtualCommentClassify")
    @ApiOperation("删除虚拟评论分类")
    public Result deleteVirtualCommentClassify(Long virtualCommentClassifyId){
        virtualCommentClassifyService.removeById(virtualCommentClassifyId);
        return Result.success();
    }


    @GetMapping("/selectVirtualCommentClassifyList")
    @ApiOperation("查询虚拟评论分类")
    public Result selectVirtualCommentClassifyList(Integer page,Integer limit,Long parentId,String virtualCommentClassifyName){
        if(page==null || limit==null){
            List<VirtualCommentClassify> page1 = virtualCommentClassifyService.list(
                    new QueryWrapper<VirtualCommentClassify>().
                            eq(StringUtils.isNotBlank(virtualCommentClassifyName), "virtual_comment_classify_name", virtualCommentClassifyName)
                            .eq("parent_id", 0).orderByAsc("sort"));
            return Result.success().put("data",page1);
        }
        IPage<VirtualCommentClassify> page1 = virtualCommentClassifyService.page(new Page<>(page, limit),
                new QueryWrapper<VirtualCommentClassify>().
                        eq(StringUtils.isNotBlank(virtualCommentClassifyName), "virtual_comment_classify_name", virtualCommentClassifyName)
                        .eq( "parent_id", 0).orderByAsc("sort"));
        return Result.success().put("data",new PageUtils(page1));
    }


    @PostMapping("/insertVirtualComment")
    @ApiOperation("添加虚拟评论")
    public Result insertVirtualComment(@RequestBody VirtualComment virtualComment){
        virtualComment.setCreateTime(DateUtils.format(new Date()));
        virtualCommentService.save(virtualComment);
        return Result.success();
    }

    @PostMapping("/updateVirtualComment")
    @ApiOperation("修改虚拟评论")
    public Result updateVirtualComment(@RequestBody VirtualComment virtualComment){
        virtualCommentService.updateById(virtualComment);
        return Result.success();
    }

    @PostMapping("/deleteVirtualComment")
    @ApiOperation("删除虚拟评论")
    public Result deleteVirtualComment(Long virtualCommentId){
        virtualCommentService.removeById(virtualCommentId);
        return Result.success();
    }


    @GetMapping("/selectVirtualCommentList")
    @ApiOperation("查询虚拟评论")
    public Result selectVirtualCommentList(Integer page,Integer limit,Long virtualCommentClassifyId,String virtualCommentTitle,Long parentId){
        IPage<VirtualComment> page1 = virtualCommentService.page(new Page<>(page, limit), new QueryWrapper<VirtualComment>()
                .eq(virtualCommentClassifyId != null, "virtual_comment_classify_id", virtualCommentClassifyId)
                .eq(parentId!=null,"parent_id",parentId)
                .eq(StringUtils.isNotBlank(virtualCommentTitle), "virtual_comment_title", virtualCommentTitle).orderByAsc("sort"));
        return Result.success().put("data",new PageUtils(page1));
    }

    @PostMapping("/insertTalkComment")
    @ApiOperation("动态添加评论")
    public Result insertTalkComment(Integer num,Integer sex,Long virtualCommentClassifyId,String startTime,String endTime,Long talkId){
        Random random = new Random();
        Date startTimes = DateUtils.stringToDate(startTime,DateUtils.DATE_TIME_PATTERN);
        Date endTimes = DateUtils.stringToDate(endTime,DateUtils.DATE_TIME_PATTERN);
        long startTimeMillis = startTimes.getTime();
        long endTimeMillis = endTimes.getTime();

        List<UserEntity> userEntityList = userService.list(new QueryWrapper<UserEntity>()
                .eq("sex", sex).isNotNull("sys_user_id").last(" order by rand() limit "+num));
        if(userEntityList.size()==0){
            //return Result.error("没有虚拟用户，请先去添加虚拟用户！");
            return Result.error("10159");
        }

        // 检查列表长度
        int currentLength = userEntityList.size();
        if (currentLength < num) {
            // 如果不够，补充列表
            int j=0;
            for (int i = currentLength; i < num; i++) {
                userEntityList.add(userEntityList.get(j));
                j++;
                if(j>=currentLength){
                    j=0;
                }
            }
        }

        List<VirtualComment> virtualCommentList = virtualCommentService.list(new QueryWrapper<VirtualComment>()
                .eq("virtual_comment_classify_id", virtualCommentClassifyId).eq("parent_id",0).last(" order by rand() limit "+num));
        if(virtualCommentList.size()==0){
            //return Result.error("评论分类下没有数据，请选择其他分类！");
            return Result.error("10160");
        }
        // 检查列表长度
        currentLength = virtualCommentList.size();
        if (currentLength < num) {
            // 如果不够，补充列表
            int j=0;
            for (int i = currentLength; i < num; i++) {
                virtualCommentList.add(virtualCommentList.get(j));
                j++;
                if(j>=currentLength){
                    j=0;
                }
            }
        }



        for (int i=0;i<num;i++){
            // 生成一个介于开始时间和结束时间之间的随机毫秒数
            long randomMillis = random.nextLong() % (endTimeMillis - startTimeMillis + 1) + startTimeMillis;
            Date date = new Date(randomMillis);
            UserEntity userEntity = userEntityList.get(i);
            VirtualComment virtualComment = virtualCommentList.get(i);
            Comment comment=new Comment();
            comment.setTalkId(talkId);
            comment.setUserId(userEntity.getUserId());
            comment.setContent(virtualComment.getVirtualCommentContent());
            comment.setContentImg(virtualComment.getVirtualCommentImg());
            comment.setCreateTime(DateUtils.format(date));
            comment.setUserIdStr(virtualComment.getUserIdStr());
            commentService.saveComment(comment);


            /*List<VirtualComment> virtualCommentList = virtualCommentService.list(new QueryWrapper<VirtualComment>()
                    .eq("parent_id", virtualComment.getParentId()).eq("parent_id",0));
            if(virtualCommentList.size()>0){
                for (VirtualComment virtualComment1:virtualCommentList){
                    randomMillis = random.nextLong() % (endTimeMillis - date.getTime() + 1) + date.getTime();
                    date = new Date(randomMillis);
                    userEntity = userService.getOne(new QueryWrapper<UserEntity>()
                            .eq("sex", sex).isNotNull("sys_user_id").last(" order by rand() limit 1"));
                    Comment comment1=new Comment();
                    comment1.setTalkId(talkId);
                    comment1.setParentId(comment.getCommentId().intValue());
                    comment1.setUserId(userEntity.getUserId());
                    comment1.setContent(virtualComment1.getVirtualCommentContent());
                    comment1.setContentImg(virtualComment1.getVirtualCommentImg());
                    comment1.setCreateTime(DateUtils.format(date));
                    comment1.setUserIdStr(virtualComment1.getUserIdStr());
                    commentService.saveComment(comment1);
                }
            }*/
        }
        return Result.success();
    }

    @PostMapping("/insertTalkGood")
    @ApiOperation("动态添加点赞")
    public Result insertTalkGood(Integer num,Integer sex,Long virtualCommentClassifyId,String startTime,String endTime,Long talkId){
        Random random = new Random();
        Date startTimes = DateUtils.stringToDate(startTime,DateUtils.DATE_TIME_PATTERN);
        Date endTimes = DateUtils.stringToDate(endTime,DateUtils.DATE_TIME_PATTERN);
        long startTimeMillis = startTimes.getTime();
        long endTimeMillis = endTimes.getTime();
        for (int i=0;i<num;i++){
            // 生成一个介于开始时间和结束时间之间的随机毫秒数
            long randomMillis = random.nextLong() % (endTimeMillis - startTimeMillis + 1) + startTimeMillis;
            Date date = new Date(randomMillis);

            UserEntity userEntity = userService.getOne(new QueryWrapper<UserEntity>().eq("sex", sex)
                    .isNotNull("sys_user_id").last(" order by rand() limit 1"));
            if(userEntity==null){
                //return Result.error("没有虚拟用户，请先去添加虚拟用户！");
                return Result.error("10159");
            }
            VirtualComment virtualComment = virtualCommentService.getOne(new QueryWrapper<VirtualComment>().eq("virtual_comment_classify_id", virtualCommentClassifyId).last(" order by rand() limit 1"));
            if(virtualComment==null){
                //return Result.error("评论分类下没有数据，请选择其他分类！");
                return Result.error("10160");
            }
            GoodTalk goodTalk=new GoodTalk();
            goodTalk.setTalkId(talkId);
            goodTalk.setUserId(userEntity.getUserId());
            goodTalk.setCreateTime(DateUtils.format(date));
            goodTalkService.saveGoodTalk(goodTalk);
        }
        return Result.success();
    }


}
