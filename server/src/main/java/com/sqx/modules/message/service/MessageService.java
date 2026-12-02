package com.sqx.modules.message.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.common.utils.PageUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.message.entity.MessageInfo;

import java.util.Map;

public interface MessageService extends IService<MessageInfo> {

    PageUtils selectMessageList(Map<String,Object> params);

    int saveBody(MessageInfo messageInfo);

    int update(MessageInfo messageInfo);

    int delete(Long id);

    MessageInfo selectMessageById(Long id);

    int updateSendState(Long userId,Integer state);

    Result auditMessage(Long messageId,Integer status,String auditContent);

    Result selectActivityMessageList(Integer page,Integer limit,Long userId,Long byUserId);

    Result selectActivitySignList(Integer page,Integer limit,Long activityId,String activityName,String userName,String phone);

    void updateMessageStatus(Long userId);

    void saveTranslation(MessageInfo messageInfo, String titleCode, String[] titleParams, String contentCode, String[] contentParams);

}
