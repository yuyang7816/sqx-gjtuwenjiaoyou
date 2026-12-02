package com.sqx.modules.game.controller.app;

import com.sqx.common.utils.Result;
import com.sqx.modules.game.service.GameService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping("app/appGame")
@Api("app组局分类")
public class AppGameController {

    private GameService gameService;

    @GetMapping("/queryGameName")
    @ApiOperation("查询首页组局分类")
    public Result queryGameName(Integer activityType) {
        return gameService.queryGameName(activityType);
    }


    @GetMapping("/selectGameList")
    @ApiOperation("查询所有组局分类")
    public Result selectGameList(){
        return gameService.selectGameList();
    }





}
