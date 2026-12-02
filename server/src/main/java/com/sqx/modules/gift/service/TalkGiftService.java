package com.sqx.modules.gift.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.common.utils.Result;
import com.sqx.modules.gift.entity.TalkGift;

/**
 * (TalkGift)表服务接口
 *
 * @author makejava
 * @since 2024-04-10 15:18:59
 */
public interface TalkGiftService extends IService<TalkGift> {


    /**
     * 新增数据
     *
     * @param talkGift 实例对象
     * @return 实例对象
     */
    Result insert(TalkGift talkGift);



    /**
     * 通过主键删除数据
     *
     * @param id 主键
     * @return 是否成功
     */
    boolean deleteById(Integer id);

    Result queryTalkGiftById(JSONObject params);

    Result queryTalkGiftDetails(JSONObject params);

    Result queryTalkGiftList(JSONObject params);

}
