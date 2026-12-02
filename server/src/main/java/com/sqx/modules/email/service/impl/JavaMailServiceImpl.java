package com.sqx.modules.email.service.impl;

import com.sqx.common.utils.SpringContextUtils;
import com.sqx.modules.common.service.CommonInfoService;
import com.sqx.modules.configI18n.service.impl.ConfigI18nCacheService;
import com.sqx.modules.email.service.JavaMailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.Properties;

/**
 * @author chengming
 * @since 2024/9/23
 */
@Slf4j
@Service
public class JavaMailServiceImpl implements JavaMailService {

    private JavaMailSender mailSender;

    @Resource
    private CommonInfoService commonInfoService;

    @PostConstruct
    private void init() {
        log.info("初始化邮件服务器");
        //获取邮箱发送服务器地址
        String host = commonInfoService.getValue(433);
        //获取发送邮箱的账号
        String username = commonInfoService.getValue(434);
        //邮箱端口号
        String port = commonInfoService.getValue(435);
        //邮箱授权码
        String password = commonInfoService.getValue(436);

        Properties properties = new Properties();
        properties.put("mail.smtp.host", host);
        properties.put("mail.smtp.port", port);
        // 发件人的账号，填写控制台配置的发信地址,比如xxx@xxx.com
        properties.put("mail.user", username);
        // 访问SMTP服务时需要提供的密码(在控制台选择发信地址进行设置)
        properties.put("mail.password", password);

        // 表示SMTP发送邮件，需要进行身份验证
        properties.put("mail.smtp.auth", true);
        properties.put("mail.smtp.ssl.enable", true);
        // 如果使用ssl，则去掉使用25端口的配置，进行如下配置
        properties.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
        properties.put("mail.smtp.socketFactory.port", port);

        JavaMailSenderImpl javaMailSender = new JavaMailSenderImpl();
        javaMailSender.setHost(host);
        javaMailSender.setPort(Integer.parseInt(port));
        javaMailSender.setUsername(username);
        javaMailSender.setPassword(password);
        javaMailSender.setJavaMailProperties(properties);

        this.mailSender = javaMailSender;
    }

    @Override
    public Integer sendSimpleEmail(String email, String subject, String content) {
        // 发送邮箱
        String from = commonInfoService.getValue(812);

        SimpleMailMessage simpleMailMessage = new SimpleMailMessage();
        simpleMailMessage.setFrom(from);
        simpleMailMessage.setTo(email);
        simpleMailMessage.setSubject(subject);
        simpleMailMessage.setText(content);

        mailSender.send(simpleMailMessage);
        return 0;
    }

    /**
     * 发送验证码
     * @param target 目标邮箱
     * @return
     */
    @Override
    public Integer sendCode(String target) {
        // 发送邮箱
        String from = commonInfoService.getValue(812);
        // 后台服务名称
        String baseName = commonInfoService.getValue(12);

        SimpleMailMessage simpleMailMessage = new SimpleMailMessage();
        simpleMailMessage.setFrom(from);
        simpleMailMessage.setTo(target);

        int code = (int) ((Math.random() * 9 + 1) * 100000);
        simpleMailMessage.setSubject("邮箱验证");
        String content = String.format("【%s】您的校验码是【%s】 有效时间 5 分钟，请不要泄露验证码给其他人。如非本人操作,请忽略!", baseName, code);
        simpleMailMessage.setText(content);
        mailSender.send(simpleMailMessage);
        return code;
    }

    /**
     * 发送验证码
     * 国际化
     * @param target 目标邮箱
     */
    @Override
    public Integer sendCodeI18n(String target) {
        ConfigI18nCacheService messageSource = SpringContextUtils.getBean(ConfigI18nCacheService.class);
        // 发送邮箱
        String from = commonInfoService.getValue(812);
        // 后台服务名称
        String baseName = commonInfoService.getValue(12);

        SimpleMailMessage simpleMailMessage = new SimpleMailMessage();
        simpleMailMessage.setFrom(from);
        simpleMailMessage.setTo(target);

        int code = (int) ((Math.random() * 9 + 1) * 100000);
        String subject = messageSource.getConfigI18nValueFromCache("50203", new String[]{baseName});
        simpleMailMessage.setSubject(subject);
        String content = messageSource.getConfigI18nValueFromCache("50204", new String[]{baseName, String.valueOf(code)});
        simpleMailMessage.setText(content);

        mailSender.send(simpleMailMessage);

        return code;
    }
}
