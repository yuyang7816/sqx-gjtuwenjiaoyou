package com.sqx.modules.app.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sqx.common.utils.DateUtils;
import com.sqx.common.utils.PageUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.dao.UserMoneyDetailsDao;
import com.sqx.modules.app.entity.UserMoneyDetails;
import com.sqx.modules.app.form.RechargeFromVO;
import com.sqx.modules.app.service.UserMoneyDetailsService;
import com.sqx.modules.configI18n.service.impl.ConfigI18nCacheService;
import com.sqx.modules.languageType.entity.LanguageType;
import com.sqx.modules.languageType.service.LanguageTypeService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class UserMoneyDetailsServiceImpl extends ServiceImpl<UserMoneyDetailsDao, UserMoneyDetails> implements UserMoneyDetailsService {

    @Autowired
    private LanguageTypeService languageTypeService;
    @Autowired
    private ConfigI18nCacheService configI18nCacheService;
    @Autowired
    private UserMoneyDetailsDao userMoneyDetailsDao;

    @Override
    public Result queryUserMoneyDetails(Integer page, Integer limit, Long userId, Integer classify, Integer type) {
        IPage<UserMoneyDetails> page1 = new Page(page, limit);
        QueryWrapper<UserMoneyDetails> queryWrapper = new QueryWrapper();
        queryWrapper.eq("user_id", userId);
        if (classify != null) {
            queryWrapper.eq("classify", classify);
        }else {
            queryWrapper.ne("classify",5);
            queryWrapper.ne("classify",6);
            queryWrapper.ne("classify",9);
            queryWrapper.ne("classify",10);
        }
//        if (type != null) {
//            queryWrapper.eq("type", type);
//        }
        queryWrapper.orderByDesc("create_time");
        return Result.success().put("data", baseMapper.selectPage(page1, queryWrapper));
    }

    @Override
    public Double monthIncome(String date, Long userId) {
        return baseMapper.monthIncome(date, userId);
    }


    @Override
    public Double selectSumMoneyByClassifyAndUserId(Long userId, Integer classify, String time, String flag) {
        return baseMapper.selectSumMoneyByClassifyAndUserId(userId, classify, time, flag);
    }

    @Override
    public Result selectConsortiaPersonMoney(Integer page, Integer limit, Long consortiaId, Long userId) {
        return Result.success().put("data", baseMapper.selectConsortiaPersonMoney(new Page<>(page, limit), consortiaId, userId));
    }

    @Override
    public Result selectUserMoneyDetailsUserIdAndByUserId(Integer page, Integer limit, Long userId, Long byUserId, Integer classify) {
        return Result.success().put("data", baseMapper.selectUserMoneyDetailsUserIdAndByUserId(new Page<>(page, limit), userId, byUserId, classify));
    }

    @Override
    public BigDecimal selectRefundMoney(Integer flag, String time) {
        return baseMapper.selectRefundMoney(flag, time);
    }

    /**
     * @param userId    用户id
     * @param parentId  上级用户id
     * @param money     分成金额
     * @param userLevel 用户等级 1一级用户 2二级用户 3代理用户
     * @param type      1用户购买会员 2用户发布次数 3缴纳店铺入驻费
     */
    @Override
    public void setParentMoneyDetails(Long userId, Long parentId, BigDecimal money, Integer userLevel, Integer type) {
        //添加用户邀请人钱包详情
        UserMoneyDetails userMoneyDetails = new UserMoneyDetails();
        userMoneyDetails.setUserId(parentId);
        userMoneyDetails.setType(1);
        userMoneyDetails.setCreateTime(DateUtils.format(new Date()));
        userMoneyDetails.setMoney(money);
        userMoneyDetails.setClassify(3);
        //String typeTitle = "未知";
        String typeTitle = configI18nCacheService.getConfigI18nValueFromCache("10015");
        if (type == 6) {
            //typeTitle = "礼物";
            typeTitle = configI18nCacheService.getConfigI18nValueFromCache("10016");
        }else if (type == 7) {
            //typeTitle = "通话";
            typeTitle = configI18nCacheService.getConfigI18nValueFromCache("10017");
        }
        if (userLevel == 1) {
            //userMoneyDetails.setTitle("一级用户" + typeTitle + "分成");
            //userMoneyDetails.setContent("一级用户" + typeTitle + "分成金额:" + money);
            userMoneyDetails.setUserLevel(1);
            userMoneyDetails.setRelationId(userId);
            userMoneyDetails.setFlag(1);
            this.saveTranslation(userMoneyDetails, "10018", new String[]{typeTitle}, "10019", new String[]{typeTitle, String.valueOf(money)});
        } else if (userLevel == 2) {
            //userMoneyDetails.setTitle("二级用户" + typeTitle + "分成");
            userMoneyDetails.setMoney(money);
            //userMoneyDetails.setContent("二级用户用户" + typeTitle + "分成金额:" + money);
            userMoneyDetails.setRelationId(userId);
            userMoneyDetails.setUserLevel(2);
            userMoneyDetails.setFlag(1);
            this.saveTranslation(userMoneyDetails, "10020", new String[]{typeTitle}, "10021", new String[]{typeTitle, String.valueOf(money)});
        } else if (userLevel == 3) {
            //userMoneyDetails.setTitle("城市代理下级用户" + typeTitle + "分成");
            userMoneyDetails.setMoney(money);
            //userMoneyDetails.setContent("城市代理下级用户" + typeTitle + "分成金额:" + money);
            userMoneyDetails.setRelationId(userId);
            userMoneyDetails.setUserLevel(3);
            userMoneyDetails.setFlag(1);
            this.saveTranslation(userMoneyDetails, "10022", new String[]{typeTitle}, "10023", new String[]{typeTitle, String.valueOf(money)});
        }

    }

    @Override
    public BigDecimal sumUserCityMoney(Long userId, int flag, LocalDate now) {

        return baseMapper.sumUserCityMoney(userId, flag, now);


    }


    @Override
    public IPage<UserMoneyDetails> balanceDetailed(Integer page, Integer limit, UserMoneyDetails userMoneyDetails, String time) {
        IPage<UserMoneyDetails> pages;
        if (page != null && limit != null) {
            pages = new Page<>(page, limit);
        } else {
            pages = new Page<>();
            pages.setSize(-1);
        }
        return baseMapper.balanceDetailed(pages,userMoneyDetails,time);
    }

    @Override
    public Result queryUserMoneyDetails(JSONObject params, Long userId) {
        Integer pageNum = params.getInteger("pageNum");
        Integer pageSize = params.getInteger("pageSize");
        if (ObjectUtil.isNull(pageNum)){
            //return Result.error("pageNum不可以为空！");
            return Result.error("10024");
        }
        if (ObjectUtil.isNull(pageSize)){
            //return Result.error("pageSize不可以为空！");
            return Result.error("10025");
        }
        PageHelper.startPage(pageNum,pageSize);
        List<UserMoneyDetails> detailsList = baseMapper.userMoneyDetailes(userId, params.getString("languageType"));
        PageInfo<UserMoneyDetails> userMoneyDetailsPageInfo = new PageInfo<>(detailsList);
        return Result.success().put("data",userMoneyDetailsPageInfo);
    }

    @Override
    public List<Map<String, Object>> queryUserRechargeRecode(Long userId,Integer type,Integer state,Integer classify, String languageType) {
        List<Map<String, Object>> maps = baseMapper.queryUserRechargeRecode(userId, type, state,classify, languageType);
        return maps;
    }

    /**
     * 后台查询金币充值记录
     * @param rechargeFromVO
     * @return
     */
    @Override
    public Result rechargeCoinInfo(RechargeFromVO rechargeFromVO) {
        Integer pageNum = rechargeFromVO.getPageNum();
        Integer pageSize = rechargeFromVO.getPageSize();
        if (pageNum == null){
            return Result.error("10024");
        }
        if (pageSize == null){
            return Result.error("10025");
        }
        PageHelper.startPage(pageNum,pageSize);
        List<Map<String, Object>> maps = baseMapper.queryAllUserRecjatgeRecode(rechargeFromVO.getUserName(), rechargeFromVO.getPhone(), rechargeFromVO.getType(),
                rechargeFromVO.getStartTime(),rechargeFromVO.getEndTime());
        PageInfo<Map<String, Object>> mapPageInfo = new PageInfo<>(maps);
        return Result.success().put("data",mapPageInfo);
    }

    @Override
    public Result queryGiftRecor(RechargeFromVO rechargeFromVO) {
        Integer pageNum = rechargeFromVO.getPageNum();
        Integer pageSize = rechargeFromVO.getPageSize();
        if (pageNum == null){
            return Result.error("10024");
        }
        if (pageSize == null){
            return Result.error("10025");
        }
        PageHelper.startPage(pageNum,pageSize);
        List<Map<String, Object>> maps = baseMapper.queryGiftRecor(rechargeFromVO.getUserName(), rechargeFromVO.getPhone(), rechargeFromVO.getType(),
                rechargeFromVO.getStartTime(),rechargeFromVO.getEndTime());
        PageInfo<Map<String, Object>> mapPageInfo = new PageInfo<>(maps);
        return Result.success().put("data",mapPageInfo);
    }


    @Override
    public int saveUserMoneyDetails(Long userId, String title, String[] titleParam, String content, String[] contentParam, BigDecimal money,Long relationId,Integer type,Integer classfiy,Integer flag) {
        //新建赠送拥有金额动账记录
        UserMoneyDetails userMoneyDetails=new UserMoneyDetails();
        userMoneyDetails.setUserId(userId);
        //userMoneyDetails.setTitle(title);
        //userMoneyDetails.setContent(content);
        userMoneyDetails.setType(type);
        userMoneyDetails.setClassify(classfiy);
        userMoneyDetails.setMoney(money);
        userMoneyDetails.setCoinNum(money.intValue());
        userMoneyDetails.setCreateTime(DateUtils.format(new Date()));
        userMoneyDetails.setRelationId(relationId);
        userMoneyDetails.setFlag(flag);
        userMoneyDetails.setState(2);
        this.saveTranslation(userMoneyDetails, title, titleParam, content, contentParam);
        return 1;
    }

    @Override
    public int saveUserMoneyDetailsCoin(Long userId, String title, String[] titleParam, String content, String[] contentParam, BigDecimal money, Long relationId, Integer type, Integer classfiy, Integer flag, Integer coin) {
        //新建赠送拥有金额动账记录
        UserMoneyDetails userMoneyDetails=new UserMoneyDetails();
        userMoneyDetails.setUserId(userId);
        //userMoneyDetails.setTitle(title);
        //userMoneyDetails.setContent(content);
        userMoneyDetails.setType(type);
        userMoneyDetails.setClassify(classfiy);
        userMoneyDetails.setMoney(money);
        userMoneyDetails.setCreateTime(DateUtils.format(new Date()));
        userMoneyDetails.setRelationId(relationId);
        userMoneyDetails.setFlag(flag);
        userMoneyDetails.setState(2);
        userMoneyDetails.setCoinNum(coin);
        this.saveTranslation(userMoneyDetails, title, titleParam, content, contentParam);
        return 1;
    }

    /**
     * 查询金币明细
     * @param userId
     * @param userName
     * @param phone
     * @param type
     * @param startTime
     * @param endTime
     * @return
     */
    @Override
    public List<Map<String, Object>> queryCoinRecord(Long userId, String userName, String phone, Integer type, String startTime, String endTime, String languageType) {
        List<Map<String, Object>> maps = baseMapper.queryCoinRecord(userId, userName, phone, type, startTime, endTime, languageType);
        return maps;
    }

    @Override
    public Result giftRankingList(JSONObject params) {
        Integer pageNum = params.getInteger("pageNum");
        Integer pageSize = params.getInteger("pageSize");
        if (ObjectUtil.isNull(pageNum)){
            return Result.error("10024");
        }
        if (ObjectUtil.isNull(pageSize)){
            return Result.error("10025");
        }
        Integer type = params.getInteger("type");
        Long userId = params.getLong("userId");
        String userName = params.getString("userName");
        String phone = params.getString("phone");
        PageHelper.startPage(pageNum,pageSize);
        List<Map<String, Object>> maps = baseMapper.giftRankingList(type,userId,userName,phone);
        PageInfo<Map<String, Object>> mapPageInfo = new PageInfo<>(maps);
        return Result.success().put("data",mapPageInfo);
    }

    @Override
    public Result selectTeamList(Integer page,Integer limit,Long userId, String languageType){
        return Result.success().put("data",new PageUtils(baseMapper.selectTeamList(new Page<>(page,limit), userId, languageType)));
    }

    @Override
    public void saveTranslation(UserMoneyDetails userMoneyDetails, String titleCode, String[] titleParams, String contentCode, String[] contentParams) {
        List<LanguageType> languageTypeList = languageTypeService.getEnableLanguageTypeList();

        for (LanguageType languageType : languageTypeList) {
            String language = languageType.getLanguage();

            String title = configI18nCacheService.getConfigI18nValueFromCache(titleCode, titleParams, language);
            userMoneyDetails.setTitle(title);
            if (StringUtils.isNotBlank(contentCode)){
                String content = configI18nCacheService.getConfigI18nValueFromCache(contentCode, contentParams, language);
                userMoneyDetails.setContent(content);
            } else {
                userMoneyDetails.setContent(contentParams[0]);
            }

            userMoneyDetails.setLanguageType(language);
            userMoneyDetails.setLanguageName(languageType.getRemark());

            userMoneyDetailsDao.insert(userMoneyDetails);
        }
    }

}
