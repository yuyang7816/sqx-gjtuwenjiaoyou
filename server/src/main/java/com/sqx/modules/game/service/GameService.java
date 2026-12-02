package com.sqx.modules.game.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.common.utils.Result;
import com.sqx.modules.game.entity.Game;

public interface GameService extends IService<Game> {

    /**
     * 查询首页组局分类
     *
     * @return
     */
    Result queryGameName(Integer activityType);

    Result selectGameList();


    /**
     * 添加组局分类
     *
     * @param
     * @return
     */
    Result addGameName(Game game);

    /**
     * 修改组局分类
     *
     * @param
     * @return
     */
    Result updateGameName(Game game);

    /**
     * 删除组局分类
     *
     * @param id
     * @return
     */
    Result deleteGameName(Long id);

    /**
     * 查看所有组局分类信息
     *
     * @param page
     * @param limit
     * @return
     */
    Result queryAllGameName(Long page, Long limit,Integer gameType,Integer status,Integer activityType);

    /**
     * 是否启用组局分类
     */
    Result enableGameName(Long status, Long id);
}
