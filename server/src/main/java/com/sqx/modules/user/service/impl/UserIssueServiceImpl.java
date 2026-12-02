package com.sqx.modules.user.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.common.utils.DateUtils;
import com.sqx.common.utils.PageUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.service.UserBrowseService;
import com.sqx.modules.app.service.UserMoneyDetailsService;
import com.sqx.modules.app.service.UserMoneyService;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.coin.service.UserCoinBalanceService;
import com.sqx.modules.common.service.CommonInfoService;
import com.sqx.modules.user.dao.UserIssueDao;
import com.sqx.modules.user.entity.UserIssue;
import com.sqx.modules.user.service.UserIssueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;


@Service
public class UserIssueServiceImpl extends ServiceImpl<UserIssueDao, UserIssue> implements UserIssueService {

    @Autowired
    private CommonInfoService commonInfoService;
    @Autowired
    private UserService userService;
    @Autowired
    private UserCoinBalanceService userCoinBalanceService;
    @Autowired
    private UserMoneyDetailsService userMoneyDetailsService;
    @Autowired
    private UserMoneyService userMoneyService;
    @Autowired
    private UserBrowseService userBrowseService;

    @Override
    public Result insertUserIssue(UserEntity user,UserIssue userIssue){
        UserIssue userIssue1 = selectUserIssueDetailsByUserId(user.getUserId());
        userIssue.setCreateTime(DateUtils.format(new Date()));
        userIssue.setStatus(1);
        userIssue.setUserId(user.getUserId());
        if(userIssue1!=null){
            userIssue.setUserIssueId(userIssue1.getUserIssueId());
            baseMapper.updateById(userIssue);
        }else{
            baseMapper.insert(userIssue);
        }

        return Result.success();
    }

    @Override
    public Result adminInsertUserIssue(UserIssue userIssue){
        UserEntity user = userService.selectUserById(userIssue.getUserId());
        UserIssue userIssue1 = selectUserIssueDetailsByUserId(user.getUserId());
        userIssue.setCreateTime(DateUtils.format(new Date()));
        userIssue.setStatus(2);
        userIssue.setUserId(user.getUserId());
        if(userIssue1!=null){
            userIssue.setUserIssueId(userIssue1.getUserIssueId());
            baseMapper.updateById(userIssue);
        }else{
            baseMapper.insert(userIssue);
        }

        return Result.success();
    }


    @Override
    public Result updateInsertUserIssue(UserEntity user,UserIssue userIssue){
        baseMapper.updateById(userIssue);
        return Result.success();
    }


    @Override
    public Result selectUserIssueList(Integer page,Integer limit, Long userId, String nickName, String phone, String userName,
                                      Integer sex, String address, Integer status,String city,String label,Integer isAuthentication,
                                      String longitude,String latitude,Integer isRecommend,Integer sort,Integer isVoiceChat,
                                      Integer isVideoChat,Integer isPreference,Integer maxAge,Integer minAge,Integer isBeautiful){
       return Result.success().put("data",new PageUtils(baseMapper.selectUserIssueList(new Page<>(page,limit), userId, nickName,phone,
               userName, sex, address, status,city,label,isAuthentication,longitude,latitude,isRecommend,sort,isVoiceChat,isVideoChat,
               isPreference,maxAge,minAge,isBeautiful)));
    }

    @Override
    public UserIssue selectUserIssueById(Long userIssueId,Long userId){
        UserIssue userIssue = baseMapper.selectUserIssueById(userIssueId,userId);
        if(userId!=null && !userId.equals(userIssue.getUserId())){
            userBrowseService.addVisitor(userId,userIssue.getUserId());
        }
        userIssue.setUser(userService.selectUserById(userIssue.getUserId()));
        return userIssue;
    }

    @Override
    public UserIssue selectUserIssueDetailsByUserId(Long userId){
        return baseMapper.selectUserIssueDetailsByUserId(userId);
    }


}
