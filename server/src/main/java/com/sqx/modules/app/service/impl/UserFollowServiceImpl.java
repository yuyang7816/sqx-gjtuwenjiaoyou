package com.sqx.modules.app.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.common.utils.DateUtils;
import com.sqx.common.utils.PageUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.dao.UserDao;
import com.sqx.modules.app.dao.UserFollowDao;
import com.sqx.modules.app.entity.Blacklist;
import com.sqx.modules.app.entity.UserFollow;
import com.sqx.modules.app.entity.dto.UserDTO;
import com.sqx.modules.app.response.UserFollowResponse;
import com.sqx.modules.app.service.BlacklistService;
import com.sqx.modules.app.service.UserFollowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.concurrent.locks.ReentrantReadWriteLock;

@Service
public class UserFollowServiceImpl extends ServiceImpl<UserFollowDao, UserFollow> implements UserFollowService {

    @Autowired
    private UserDao userDao;
    @Autowired
    private BlacklistService blacklistService;
    private ReentrantReadWriteLock reentrantReadWriteLock=new ReentrantReadWriteLock(true);

    @Override
    public Result insert(Long userId, Long followUserId) {
        reentrantReadWriteLock.writeLock().lock();
        try{
            Blacklist blacklist = blacklistService.selectBlacklistByUserId(userId, followUserId);
            if(blacklist!=null){
                //return Result.error("对方被您拉黑，请解除后进行关注！");
                return Result.error("10097");
            }
            blacklist = blacklistService.selectBlacklistByUserId(followUserId, userId);
            if(blacklist!=null){
                //return Result.error("对方将您拉黑，无法进行关注！");
                return Result.error("10098");
            }
            //查询是否关注过此接单
            QueryWrapper<UserFollow> queryWrapper = new QueryWrapper();
            queryWrapper.eq("user_id", userId);
            queryWrapper.eq("follow_user_id", followUserId);
            UserFollow user = baseMapper.selectOne(queryWrapper);
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            //如果没关注 关注
            if (user == null) {
                String data = simpleDateFormat.format(new Date());
                UserFollow userFollow = new UserFollow();
                userFollow.setUserId(userId);
                userFollow.setFollowUserId(followUserId);
                userFollow.setCreateTime(data);
                baseMapper.insert(userFollow);
                return Result.success("10099");
            } else {
                //关注了 取消关注
                baseMapper.deleteById(user.getFollowId());
                return Result.success("10100");
            }
        }catch (Exception e){
            e.printStackTrace();
            log.error("关注出错了！"+e.getMessage(),e);
        }finally {
            reentrantReadWriteLock.writeLock().unlock();
        }
        return Result.error("10057");
    }

    @Override
    public Result selectMyFollow(Long userId, Long page, Long limit) {
        IPage<UserFollowResponse> iPage = new Page<>(page, limit);
        //查看我的关注
        IPage iPage1 = baseMapper.selectMyFollow(iPage, userId);
        List<UserFollowResponse> lists = iPage1.getRecords();
        for (UserFollowResponse userFollowResponse : lists) {
            if (userFollowResponse != null) {
                //用我关注的用户id 去查询是否关注过我
                List<UserFollowResponse> list = baseMapper.selectMyFollow1(userFollowResponse.getUserId());
                if (list.size() > 0) {
                    for (UserFollowResponse userFollow : list) {
                        if (userFollow.getUserId().equals(userId)) {
                            //他也关注我   state 1
                            userFollowResponse.setStatus(1);
                            break;
                        } else {
                            //他没关注我   state 2
                            userFollowResponse.setStatus(2);
                        }
                    }
                } else {
                    //他没关注我   state 2
                    userFollowResponse.setStatus(2);
                }
            }
        }

        return Result.success().put("data", new PageUtils(iPage1));
    }

    @Override
    public Result selectFans(Long userId, Long page, Long limit) {
        IPage<UserFollowResponse> iPage = new Page<>(page, limit);
        //查看我的粉丝
        IPage page1 = baseMapper.selectFans(iPage, userId);
        List<UserFollowResponse> lists = page1.getRecords();
        for (UserFollowResponse userFollowResponse : lists) {
            if (userFollowResponse != null) {
                //查询我是否关注我的粉丝
                List<UserFollowResponse> list = baseMapper.selectFans1(userFollowResponse.getUserId());
                if (list.size() > 0) {
                    for (UserFollowResponse userFollow : list) {
                        if (userFollow.getUserId().equals(userId)) {
                            //我关注了   state 1
                            userFollowResponse.setStatus(1);
                            break;
                        } else {
                            //我没关注   state 2
                            userFollowResponse.setStatus(2);
                        }
                    }
                } else {
                    //他没关注我   state 2
                    userFollowResponse.setStatus(2);
                }
            }

        }
        return Result.success().put("data", new PageUtils(page1));
    }

    @Override
    public Result selectFollowUser(Long userId, Long followUserId) {
        QueryWrapper<UserFollow> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("follow_user_id", followUserId);
        UserFollow userFollow = baseMapper.selectOne(queryWrapper);
        if (userFollow != null) {
            return Result.success().put("data", true);
        } else {
            return Result.success().put("data", false);
        }
    }

    @Override
    public Result insertUserAllFollow(String userIds,Long followUserId){
        String createTime = DateUtils.format(new Date());
        for (String userIdStr:userIds.split(",")){
            long userId = Long.parseLong(userIdStr);
            QueryWrapper<UserFollow> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("user_id", userId);
            queryWrapper.eq("follow_user_id", followUserId);
            UserFollow userFollow = baseMapper.selectOne(queryWrapper);
            if (userFollow == null) {
                userFollow=new UserFollow();
                userFollow.setUserId(userId);
                userFollow.setFollowUserId(followUserId);
                userFollow.setCreateTime(createTime);
                baseMapper.insert(userFollow);
            }
        }
        return Result.success();
    }


    @Override
    public int queryCount(Long userId, Long followUserId) {
        int i = baseMapper.queryCount(userId, followUserId);
        return i;
    }

    @Override
    public int selectFansCount(Long userId) {
        int i = baseMapper.selectFansCount(userId);
        return i;
    }

    @Override
    public int selectMyFollowCount(Long userId) {
        int i = baseMapper.selectMyFollowCount(userId);
        return i;
    }

    /**
     * 自动关注
     * @param followUserId
     * @return
     */
    @Override
    public void autoFollowUser(Long followUserId) {
        //随机获取系统用户
        UserDTO userDTO = userDao.querySysUserForRand();
        if (ObjectUtil.isNotEmpty(userDTO)){
            //系统用户id
            Long userId = userDTO.getUserId();
            //查询是否关注了该用户
            UserFollow userFollow = baseMapper.selectOne(new QueryWrapper<UserFollow>().eq("user_id", userId).eq("follow_user_id", followUserId));
            if (ObjectUtil.isEmpty(userFollow)){
                //为空则说明没有关注
                UserFollow userFollow1 = new UserFollow();
                userFollow1.setUserId(userId);
                userFollow1.setFollowUserId(followUserId);
                userFollow1.setCreateTime(DateUtils.format(new Date()));
                baseMapper.insert(userFollow1);
            }
        }
    }
}
