package com.sqx.common.exception;

import cn.hutool.core.map.MapUtil;
import com.sqx.common.utils.DateUtils;
import com.sqx.common.utils.HttpContextUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.log.entity.SysLogErrorEntity;
import com.sqx.modules.log.service.SysLogErrorService;
import com.sqx.modules.utils.IpUtils;
import com.sqx.modules.utils.JsonUtils;
import org.apache.shiro.authz.AuthorizationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Date;
import java.util.Map;

/**
 * 异常处理器
 *
 */
@RestControllerAdvice
public class SqxExceptionHandler {

	@Autowired
	private SysLogErrorService sysLogErrorService;

	private Logger logger = LoggerFactory.getLogger(getClass());


	/**
	 * 处理自定义异常
	 */
	@ExceptionHandler(SqxException.class)
	public Result handleException(SqxException e){
		Result r = new Result();
		r.put("code", e.getCode());
		r.put("msg", e.getMsg());
		saveLog(e);
		return r;
	}

	@ExceptionHandler(NoHandlerFoundException.class)
	public Result handlerNoFoundException(Exception e) {
		logger.error(e.getMessage(), e);
		saveLog(e);
		return Result.error(404, "10069");
	}

	@ExceptionHandler(DuplicateKeyException.class)
	public Result handleDuplicateKeyException(DuplicateKeyException e){
		logger.error(e.getMessage(), e);
		saveLog(e);
		return Result.error("10070");
	}

	@ExceptionHandler(AuthorizationException.class)
	public Result handleAuthorizationException(AuthorizationException e){
		logger.error(e.getMessage(), e);
		saveLog(e);
		return Result.error("10071");
	}

	@ExceptionHandler(Exception.class)
	public Result handleException(Exception e){
		logger.error(e.getMessage(), e);
		saveLog(e);
		return Result.error();
	}

	/**
	 * 保存异常日志
	 */
	private void saveLog(Exception ex) {
		SysLogErrorEntity log = new SysLogErrorEntity();

		//请求相关信息
		HttpServletRequest request = HttpContextUtils.getHttpServletRequest();
		log.setIp(IpUtils.getIpAddr(request));
		log.setUserAgent(request.getHeader(HttpHeaders.USER_AGENT));
		log.setRequestUri(request.getRequestURI());
		log.setRequestMethod(request.getMethod());
		Map<String, String> params = HttpContextUtils.getParameterMap(request);
		if (MapUtil.isNotEmpty(params)) {
			log.setRequestParams(JsonUtils.toJsonString(params));
		}

		//异常信息
		log.setErrorInfo(getErrorStackTrace(ex));
		log.setCreateTime(DateUtils.format(new Date()));
		//保存
		sysLogErrorService.save(log);
	}


	/**
	 * 获取异常信息
	 * @param ex  异常
	 * @return    返回异常信息
	 */
	public static String getErrorStackTrace(Exception ex){
		StringWriter sw = null;
		PrintWriter pw = null;
		try {
			sw = new StringWriter();
			pw = new PrintWriter(sw, true);
			ex.printStackTrace(pw);
		}finally {
			try {
				if(pw != null) {
					pw.close();
				}
			} catch (Exception e) {

			}
			try {
				if(sw != null) {
					sw.close();
				}
			} catch (IOException e) {

			}
		}

		return sw.toString();
	}


}
