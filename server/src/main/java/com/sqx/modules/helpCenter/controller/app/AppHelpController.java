package com.sqx.modules.helpCenter.controller.app;

import com.sqx.common.utils.Result;
import com.sqx.modules.helpCenter.dao.HelpClassifyDao;
import com.sqx.modules.helpCenter.entity.HelpClassify;
import com.sqx.modules.helpCenter.entity.HelpWord;
import com.sqx.modules.helpCenter.mapper.HelpWordI18nMapper;
import com.sqx.modules.helpCenter.service.HelpClassifyService;
import com.sqx.modules.helpCenter.service.HelpWordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@Api(value = "帮助中心", tags = {"帮助中心"})
@RequestMapping(value = "/app/help")
public class AppHelpController {


    @Autowired
    private HelpClassifyService helpClassifyService;
    @Autowired
    private HelpWordService helpWordService;
    @Autowired
    private HelpClassifyDao helpClassifyDao;
    @Autowired
    private HelpWordI18nMapper helpWordI18nMapper;

    @GetMapping("/selectHelpList")
    @ApiOperation("查询帮助列表")
    public Result selectHelpList(HttpServletRequest request){
        String languageType = request.getHeader(HttpHeaders.ACCEPT_LANGUAGE);
        List<HelpClassify> helpClassifyList = helpClassifyDao.selectList(null, null, languageType);
        //List<HelpClassify> helpClassifyList = helpClassifyService.list(new QueryWrapper<HelpClassify>().orderByAsc("sort"));
        for(HelpClassify helpClassify:helpClassifyList){
            List<HelpWord> helpWordList = helpWordI18nMapper.getList(helpClassify.getHelpClassifyId(), languageType);
            helpClassify.setHelpWordList(helpWordList);
        }
        return Result.success().put("data",helpClassifyList);
    }

    @GetMapping("/selectHelpWordDetails")
    @ApiOperation("查询文档详情")
    public Result selectHelpWordDetails(HttpServletRequest request, Long helpWordId){
        String languageType = request.getHeader(HttpHeaders.ACCEPT_LANGUAGE);
        return Result.success().put("data",helpWordI18nMapper.getById(helpWordId, languageType));
    }



}
