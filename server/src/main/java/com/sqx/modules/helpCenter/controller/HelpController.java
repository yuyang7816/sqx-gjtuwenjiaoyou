package com.sqx.modules.helpCenter.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.common.utils.DateUtils;
import com.sqx.common.utils.PageUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.helpCenter.dao.HelpClassifyDao;
import com.sqx.modules.helpCenter.dao.HelpWordDao;
import com.sqx.modules.helpCenter.entity.HelpClassify;
import com.sqx.modules.helpCenter.entity.HelpWord;
import com.sqx.modules.helpCenter.service.HelpClassifyService;
import com.sqx.modules.helpCenter.service.HelpWordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@Api(value = "帮助中心", tags = {"帮助中心"})
@RequestMapping(value = "/help")
public class HelpController {

    @Autowired
    private HelpClassifyService helpClassifyService;
    @Autowired
    private HelpWordService helpWordService;
    @Autowired
    private HelpClassifyDao helpClassifyDao;
    @Autowired
    private HelpWordDao helpWordDao;


    @PostMapping("/insertHelpClassify")
    @ApiOperation("添加帮助分类")
    public Result insertHelpClassify(@RequestBody HelpClassify helpClassify){
        helpClassify.setCreateTime(DateUtils.format(new Date()));
        helpClassifyService.saveBody(helpClassify);
        return Result.success();
    }

    @PostMapping("/updateHelpClassify")
    @ApiOperation("修改帮助分类")
    public Result updateHelpClassify(@RequestBody HelpClassify helpClassify){
        helpClassifyService.updateBody(helpClassify);
        return Result.success();
    }

    @PostMapping("/deleteHelpClassify")
    @ApiOperation("删除帮助分类")
    public Result deleteHelpClassify(Long helpClassifyId){
        helpClassifyService.deleteById(helpClassifyId);
        return Result.success();
    }


    @GetMapping("/selectHelpClassifyList")
    @ApiOperation("查询帮助分类")
    public Result selectHelpClassifyList(Integer page,Integer limit,Long parentId,String helpClassifyName, String languageType){
        if(page==null || limit==null){
            List<HelpClassify>  list = helpClassifyDao.selectList(parentId, helpClassifyName, languageType);
            return Result.success().put("data", list);
        }

        Page<HelpClassify> initPage = new Page<>(page, limit);
        IPage<HelpClassify> helpClassifyIPage = helpClassifyDao.pageInfo(initPage, parentId, helpClassifyName, languageType);
        return Result.success().put("data",new PageUtils(helpClassifyIPage));
    }


    @PostMapping("/insertHelpWord")
    @ApiOperation("添加帮助文档")
    public Result insertHelpWord(@RequestBody HelpWord helpWord){
        helpWord.setCreateTime(DateUtils.format(new Date()));
        helpWordService.saveBody(helpWord);
        return Result.success();
    }

    @PostMapping("/updateHelpWord")
    @ApiOperation("修改帮助文档")
    public Result updateHelpWord(@RequestBody HelpWord helpWord){
        helpWordService.updateBody(helpWord);
        return Result.success();
    }

    @PostMapping("/deleteHelpWord")
    @ApiOperation("删除帮助文档")
    public Result deleteHelpWord(Long helpWordId){
        helpWordService.deleteById(helpWordId);
        return Result.success();
    }


    @GetMapping("/selectHelpWordList")
    @ApiOperation("查询帮助文档")
    public Result selectHelpWordList(Integer page,Integer limit,Long helpClassifyId,String helpWordTitle, String languageType){
        Page<HelpWord> initPage = new Page<>(page, limit);
        IPage<HelpWord> helpWordIPage = helpWordDao.pageInfo(initPage, helpClassifyId, helpWordTitle, languageType);
        return Result.success().put("data",new PageUtils(helpWordIPage));
    }





}
