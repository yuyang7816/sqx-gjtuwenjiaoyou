package com.sqx.modules.city.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.common.utils.DateUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.city.dao.CityDao;
import com.sqx.modules.city.entity.City;
import com.sqx.modules.city.service.CityService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * 城市
 */
@Slf4j
@Service
public class CityServiceImpl extends ServiceImpl<CityDao, City> implements CityService {




}
