package com.sqx.common.exception;

import com.sqx.common.utils.SpringContextUtils;
import com.sqx.modules.configI18n.service.impl.ConfigI18nCacheService;

/**
 * 自定义异常
 *
 */
public class SqxException extends RuntimeException {
	private static final long serialVersionUID = 1L;
	
    private String msg;
    private int code = 500;
    
    public SqxException(String msg) {
		super(msg);
		ConfigI18nCacheService configI18nCacheService = SpringContextUtils.getBean(ConfigI18nCacheService.class);
		String value = configI18nCacheService.getConfigI18nValueFromCache(msg);
		this.msg = value;
	}
	
	public SqxException(String msg, Throwable e) {
		super(msg, e);
		ConfigI18nCacheService configI18nCacheService = SpringContextUtils.getBean(ConfigI18nCacheService.class);
		String value = configI18nCacheService.getConfigI18nValueFromCache(msg);
		this.msg = value;
	}
	
	public SqxException(String msg, int code) {
		super(msg);
		ConfigI18nCacheService configI18nCacheService = SpringContextUtils.getBean(ConfigI18nCacheService.class);
		String value = configI18nCacheService.getConfigI18nValueFromCache(msg);
		this.msg = value;
		this.code = code;
	}
	
	public SqxException(String msg, int code, Throwable e) {
		super(msg, e);
		ConfigI18nCacheService configI18nCacheService = SpringContextUtils.getBean(ConfigI18nCacheService.class);
		String value = configI18nCacheService.getConfigI18nValueFromCache(msg);
		this.msg = value;
		this.code = code;
	}

	public String getMsg() {
		return msg;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}

	public int getCode() {
		return code;
	}

	public void setCode(int code) {
		this.code = code;
	}
	
	
}
