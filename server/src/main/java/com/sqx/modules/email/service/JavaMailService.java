package com.sqx.modules.email.service;

/**
 * @author chengming
 * @since 2024/9/23
 */
public interface JavaMailService {
    /**
     * 发送验证码邮件
     *
     * @param email 收件人邮箱
     * @return 执行结果 0：失败1：成功
     */
    Integer sendSimpleEmail(String email, String subject, String context);

    Integer sendCode(String target);

    Integer sendCodeI18n(String target);
}
