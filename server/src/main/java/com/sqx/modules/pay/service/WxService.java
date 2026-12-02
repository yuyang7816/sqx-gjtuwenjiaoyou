package com.sqx.modules.pay.service;

import com.alibaba.fastjson.JSONObject;
import com.sqx.common.utils.Result;
import com.sqx.modules.pay.entity.PayDetails;
import com.sqx.modules.pay.entity.vo.AliPayFormVO;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;


/**
 * @author fang
 * @date 2020/2/26
 */
public interface WxService {

    String payBack(String resXml,Integer type);

    boolean refund(BigDecimal payMoney, String ordersNo,Integer payWay);

    Result payMoney(Long userId, Long payClassifyId, BigDecimal money,Integer classify,HttpServletRequest request)  throws Exception ;

    Result rechargeCoin(Long userId, JSONObject params,HttpServletRequest request) throws Exception;

    Result buyVip(Long userId, Long vipId, Integer classify, HttpServletRequest request) throws Exception;

}