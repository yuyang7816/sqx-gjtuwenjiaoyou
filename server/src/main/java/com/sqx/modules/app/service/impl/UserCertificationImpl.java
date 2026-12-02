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
import com.sqx.modules.app.entity.UserCertification;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.service.UserCertificationService;
import com.sqx.modules.common.service.CommonInfoService;
import com.sqx.modules.message.entity.MessageInfo;
import com.sqx.modules.message.service.MessageService;
import lombok.AllArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

@Service
@AllArgsConstructor
public class UserCertificationImpl extends ServiceImpl<UserCertificationDao, UserCertification> implements UserCertificationService {

    private UserDao userDao;
    private CommonInfoService commonInfoService;
    private MessageService messageService;

    @Override
    public Result insert(UserCertification userCertifications) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        //查询身份证是否被绑定
        UserCertification userCertification = baseMapper.selectOne(new QueryWrapper<UserCertification>().eq("id_number", userCertifications.getIdNumber()).eq("status", 1));
        if (userCertification != null) {
            return Result.error("10091");
        } else {
            boolean flag = false;
            String value = commonInfoService.findOne(260).getValue();
            if ("是".equals(value)) {
                //判断身份证是否合法
                //String result = VerifyIdCardUtils.verifyIdCard(userCertifications.getIdNumber(), userCertifications.getName());
                //if ("ok".equals(result)) {
                flag = true;
                UserEntity user = new UserEntity();
                user.setUserId(userCertifications.getUserId());
                user.setIsAuthentication(1);
                user.setConsortiaId(1L);
                userDao.updateById(user);
                //} else {
                //    return Result.error("10092");
                //}
            }

            //查询是否实名过
            UserCertification userCertification1 = baseMapper.selectOne(new QueryWrapper<UserCertification>().eq("user_id", userCertifications.getUserId()));
            if (userCertification1 == null) {
                //没有实名过
                userCertifications.setCreateTime(simpleDateFormat.format(new Date()));
                if (flag) {
                    userCertifications.setStatus(1);
                } else {
                    userCertifications.setStatus(0);
                }
                userCertifications.setUpdateTime(simpleDateFormat.format(new Date()));
                baseMapper.insert(userCertifications);
                Integer age = getAgeByCertId(userCertifications.getIdNumber());
                UserEntity userEntity = userDao.selectById(userCertifications.getUserId());
                userEntity.setAge(age);
                userDao.updateById(userEntity);
            } else {
                //实名过
                userCertification1.setName(userCertifications.getName());
                userCertification1.setIdNumber(userCertifications.getIdNumber());
                userCertification1.setFront(userCertifications.getFront());
                userCertification1.setBack(userCertifications.getBack());
                if (flag) {
                    userCertification1.setStatus(1);
                } else {
                    userCertification1.setStatus(0);
                }
                userCertification1.setUpdateTime(simpleDateFormat.format(new Date()));
                userCertification1.setServiceType(userCertifications.getServiceType());
                userCertification1.setDetails(userCertifications.getDetails());
                userCertification1.setSkillImg(userCertifications.getSkillImg());
                userCertification1.setLifePhoto(userCertifications.getLifePhoto());
                baseMapper.update(userCertification1, new QueryWrapper<UserCertification>().eq("user_id", userCertifications.getUserId()));
                Integer age = getAgeByCertId(userCertifications.getIdNumber());
                UserEntity userEntity = userDao.selectById(userCertifications.getUserId());
                userEntity.setAge(age);
                userDao.updateById(userEntity);
            }
            return Result.success();
        }
    }

    @Override
    public Result isInsert(Long userId) {
        //UserCertification userCertification = baseMapper.selectOne(new QueryWrapper<UserCertification>().eq("user_id", userId).eq("status", 1));
        UserEntity userEntity = userDao.selectById(userId);
        if (userEntity.getIsAuthentication() != null && userEntity.getIsAuthentication() == 1) {
            return Result.success();
        } else {
            return Result.error();
        }
    }

    public static Integer getAgeByCertId(String certId) {
        String birthday = "";
        if (certId.length() == 18) {
            birthday = certId.substring(6, 10) + "/"
                    + certId.substring(10, 12) + "/"
                    + certId.substring(12, 14);
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");
        Date now = new Date();
        Date birth = new Date();
        try {
            birth = sdf.parse(birthday);
        } catch (ParseException e) {
        }
        long intervalMilli = now.getTime() - birth.getTime();
        int age = (int) (intervalMilli / (24 * 60 * 60 * 1000)) / 365;
        return age;
    }


    @Override
    public Result queryCertification(Long page, Long limit, String status, String name,String userName,
                                     String phone,String idNumber) {

        if (page == null || limit == null) {
            return Result.error("10072");
        } else {
            IPage<UserCertification> iPage = new Page(page, limit);
            String nname = null;
            if (name != null && !(name.equals(""))) {
                nname = "%" + name + "%";
            }
            IPage iPage1 = baseMapper.queryCertification(iPage, status, nname,userName,phone,idNumber);
            List<UserCertification> userCertifications = iPage1.getRecords();
            for (UserCertification userCertification : userCertifications) {
                if (userCertification != null) {
                    //关联用户
                    userCertification.setUserEntity(userDao.selectById(userCertification.getUserId()));
                }
            }
            return Result.success().put("data", new PageUtils(iPage1));
        }
    }

    @Override
    public Result queryUserCertification(IPage iPage, String name, String phone) {
        String nname = null;
        if (name != null && !(name.equals(""))) {
            nname = "%" + name + "%";
        }
        String nphone = null;
        if (phone != null && !(phone.equals(""))) {
            nphone = "%" + phone + "%";
        }

        return Result.success().put("data", baseMapper.queryUserCertification(iPage, nname, nphone));
    }

    @Override
    public Result auditorUserCertification(Integer status, Long id, String remek) {
        UserCertification userCertification = baseMapper.selectById(id);
        if (userCertification != null) {
            MessageInfo messageInfo = new MessageInfo();
            messageInfo.setTitle("实名审核通知");
            messageInfo.setState(String.valueOf(5));
            UserEntity userEntity = userDao.selectById(userCertification.getUserId());
            messageInfo.setUserName(userEntity.getUserName());
            messageInfo.setUserId(String.valueOf(userEntity.getUserId()));
            messageInfo.setCreateAt(DateUtils.format(new Date()));
            messageInfo.setIsSee("0");

            String contentCode = "";
            if (status == 1) {
                UserEntity user = new UserEntity();
                user.setUserId(userCertification.getUserId());
                user.setIsAuthentication(1);
                user.setConsortiaId(1L);
                userDao.updateById(user);
                //messageInfo.setContent("您提交的实名认证审核通过！");
                contentCode = "10095";
            } else {
                 contentCode = "10096";
                //messageInfo.setContent("您提交的实名认证审核失败，请前往详情中查看原因！");
            }
            messageService.saveTranslation(messageInfo, "10093", null, contentCode, null);
            userCertification.setStatus(status);
            userCertification.setRemek(remek);
            baseMapper.update(userCertification, new QueryWrapper<UserCertification>().eq("user_id", userCertification.getUserId()));
            return Result.success();
        } else {
            //return Result.error("要审核的信息不存在！");
            return Result.error("10094");
        }

    }

    @Override
    public Result queryInsert(Long userId) {
        return Result.success().put("data", baseMapper.selectOne(new QueryWrapper<UserCertification>().eq("user_id", userId)));
    }

    @Override
    public IPage<UserCertification> getAgentUserList(Integer page, Integer limit, Long agentUserId, UserCertification userCertification) {

        UserEntity userEntity = userDao.selectById(agentUserId);
        Page<UserCertification> pages;
        if (page != null && limit != null) {
            pages = new Page<>(page, limit);
        } else {
            pages = new Page<>();
            pages.setSize(-1);
        }
        QueryWrapper<UserCertification> wrapper = new QueryWrapper<>(userCertification);
        if (StringUtils.isNotBlank(userCertification.getName())) {
            wrapper.like("name", userCertification.getName());
        }
        if (StringUtils.isNotBlank(userCertification.getIdNumber())) {
            wrapper.like("id_number", userCertification.getIdNumber());
        }
        return baseMapper.selectPage(pages, wrapper.orderByDesc("create_time"));
    }

    @Override
    public HashMap<String, Object> getAgentAuthCount(Long userId) {
        UserEntity userEntity = userDao.selectById(userId);

        HashMap<String, Object> hashMap = new HashMap<>();

        //待审核
        int authWait = baseMapper.getAgentAuthCount(userEntity,0);
        //已成功
        int authSuccess = baseMapper.getAgentAuthCount(userEntity, 1);
        //已拒绝
        int authRefuse = baseMapper.getAgentAuthCount(userEntity, 2);

        hashMap.put("authWait", authWait);
        hashMap.put("authSuccess", authSuccess);
        hashMap.put("authRefuse", authRefuse);
        return hashMap;


    }
}


