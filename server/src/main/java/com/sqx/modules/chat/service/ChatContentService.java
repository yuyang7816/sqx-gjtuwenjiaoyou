package com.sqx.modules.chat.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.common.utils.PageUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.chat.entity.ChatContent;
import org.apache.ibatis.annotations.Param;

public interface ChatContentService  extends IService<ChatContent> {

    PageUtils selectChatContentPage(Integer page, Integer limit, Long chatConversationId,String content,String userName,String phone,
                                    Integer isDelete,String startTime,String endTime);

    int updateChatContentStatusByUserIdAndChatId(Long userId,Long chatConversationId);

    int updateChatContentStatusByUserIdAndChatIds(Long chatConversationId);

    int selectChatCount(Long userId);

    ChatContent selectUserChatVideo(Long userId);

    Result updateChatContent(Long chatContentId, Integer videoStatus, String voiceLength, Integer minute);

    Result deductionCharges(Long chatContentId,Integer voiceLength);

}