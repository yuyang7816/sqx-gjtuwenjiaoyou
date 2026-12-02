package com.sqx.modules.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.common.utils.DateUtils;
import com.sqx.common.utils.PageUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.dao.UserCertificationDao;
import com.sqx.modules.app.dao.UserDao;
import com.sqx.modules.app.dao.UserDetailsDao;
import com.sqx.modules.app.entity.UserCertification;
import com.sqx.modules.app.entity.UserDetails;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.service.UserCertificationService;
import com.sqx.modules.app.service.UserDetailsService;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.app.utils.VerifyIdCardUtils;
import com.sqx.modules.common.service.CommonInfoService;
import com.sqx.modules.message.entity.MessageInfo;
import com.sqx.modules.message.service.MessageService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
public class UseDetailsImpl extends ServiceImpl<UserDetailsDao, UserDetails> implements UserDetailsService {

    @Autowired
    private UserService userService;
    @Autowired
    private MessageService messageService;

    @Override
    public Result insertUserDetails(UserDetails userDetails){
        UserDetails userDetails1 = baseMapper.selectOne(new QueryWrapper<UserDetails>().eq("user_id", userDetails.getUserDetailsId()));
        userDetails.setStatus(1);
        if(userDetails1!=null){
            userDetails.setUpdateTime(DateUtils.format(new Date()));
            userDetails.setUserDetailsId(userDetails1.getUserDetailsId());
            baseMapper.updateById(userDetails);
        }else{
            userDetails.setCreateTime(DateUtils.format(new Date()));
            userDetails.setUpdateTime(userDetails.getCreateTime());
            baseMapper.insert(userDetails);
        }
        return Result.success();
    }

    @Override
    public Result auditUserDetails(String ids,Integer status,String auditContent){
        for (String id:ids.split(",")){
            UserDetails userDetails = baseMapper.selectById(Long.parseLong(id));
            if(userDetails.getStatus()==1){
                userDetails.setStatus(status);
                userDetails.setAuditContent(auditContent);
                UserEntity userEntity = userService.selectUserById(userDetails.getUserId());
                if(status==2){
                    userEntity.setUserName(userDetails.getUserName());
                    userEntity.setAvatar(userDetails.getAvatar());
                    userEntity.setAge(userDetails.getAge());
                    userEntity.setPhone(userDetails.getPhone());
                    userEntity.setPhoto(userDetails.getPhoto());
                    userEntity.setContent(userDetails.getContent());
                    userEntity.setSex(userDetails.getSex());
                    userService.updateById(userEntity);
                    MessageInfo messageInfo = new MessageInfo();
                    messageInfo.setContent("您的个人资料审核成功，现已成功变更！");
                    messageInfo.setTitle("个人资料变更成功");
                    messageInfo.setState(String.valueOf(5));
                    messageInfo.setUserName(userEntity.getUserName());
                    messageInfo.setUserId(String.valueOf(userEntity.getUserId()));
                    messageInfo.setCreateAt(DateUtils.format(new Date()));
                    messageInfo.setIsSee("0");
                    messageService.saveBody(messageInfo);
                }else{
                    MessageInfo messageInfo = new MessageInfo();
                    messageInfo.setContent("您的个人资料审核失败，请前往详情查看原因并修改！");
                    messageInfo.setTitle("个人资料变更失败");
                    messageInfo.setState(String.valueOf(5));
                    messageInfo.setUserName(userEntity.getUserName());
                    messageInfo.setUserId(String.valueOf(userEntity.getUserId()));
                    messageInfo.setCreateAt(DateUtils.format(new Date()));
                    messageInfo.setIsSee("0");
                    messageService.saveBody(messageInfo);
                }
                baseMapper.updateById(userDetails);
            }
        }
        return Result.success();
    }

}
