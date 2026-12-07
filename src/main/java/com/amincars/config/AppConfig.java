package com.amincars.config;

import com.amincars.infrastructure.audit.AuditListener;
import com.amincars.infrastructure.audit.AuditService;
import com.amincars.infrastructure.config.AminCarsProperties;
import com.amincars.infrastructure.rate.RateLimitFilter;
import com.amincars.infrastructure.security.SecurityHeadersFilter;
import com.amincars.infrastructure.storage.S3ObjectStorage;
import com.amincars.notifications.EmailNotificationSender;
import com.amincars.notifications.SmsNotificationSender;
import com.amincars.notifications.TwilioSmsSender;
import com.amincars.storage.ObjectStorage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;
import java.util.Properties;

@Configuration
public class AppConfig {

    @Bean
    public FilterRegistrationBean<RateLimitFilter> rateLimitFilter(AminCarsProperties properties) {
        FilterRegistrationBean<RateLimitFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new RateLimitFilter(properties.getRateLimit()));
        registration.addUrlPatterns("/*");
        registration.setOrder(1);
        return registration;
    }

    @Bean
    public FilterRegistrationBean<SecurityHeadersFilter> securityHeadersFilter(AminCarsProperties properties) {
        FilterRegistrationBean<SecurityHeadersFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new SecurityHeadersFilter(properties));
        registration.addUrlPatterns("/*");
        registration.setOrder(2);
        return registration;
    }

    @Bean
    public CorsFilter corsFilter(@Value("${amincars.security.cors.allowed-origins}") String allowedOrigins,
                                  @Value("${amincars.security.cors.allowed-methods}") String allowedMethods,
                                  @Value("${amincars.security.cors.allowed-headers}") String allowedHeaders,
                                  @Value("${amincars.security.cors.allow-credentials}") boolean allowCredentials,
                                  @Value("${amincars.security.cors.max-age}") long maxAge) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(allowedOrigins.split(",")));
        config.setAllowedMethods(List.of(allowedMethods.split(",")));
        config.setAllowedHeaders(List.of(allowedHeaders.split(",")));
        config.setAllowCredentials(allowCredentials);
        config.setMaxAge(maxAge);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }

    @Bean
    public AuditListener auditListener(AuditService auditService) {
        return new AuditListener(auditService);
    }

    @Bean
    @ConditionalOnProperty(name = "amincars.storage.provider", havingValue = "s3")
    public ObjectStorage s3ObjectStorage(
            @Value("${amincars.storage.s3.bucket}") String bucket,
            @Value("${amincars.storage.s3.region}") String region,
            @Value("${amincars.storage.s3.access-key}") String accessKey,
            @Value("${amincars.storage.s3.secret-key}") String secretKey,
            @Value("${amincars.storage.s3.endpoint:}") String endpoint,
            @Value("${amincars.storage.s3.path-style-access:false}") boolean pathStyleAccess) {
        return new S3ObjectStorage(bucket, region, accessKey, secretKey, endpoint, pathStyleAccess);
    }

    @Bean
    @ConditionalOnProperty(name = "amincars.storage.provider", havingValue = "local", matchIfMissing = true)
    public ObjectStorage localObjectStorage(
            @Value("${amincars.storage.local-directory}") String localDir) {
        return new com.amincars.storage.LocalObjectStorage(localDir);
    }

    @Bean
    @ConditionalOnProperty(name = "amincars.twilio.account-sid")
    public TwilioSmsSender twilioSmsSender(
            @Value("${amincars.twilio.account-sid}") String accountSid,
            @Value("${amincars.twilio.auth-token}") String authToken,
            @Value("${amincars.twilio.from-number}") String fromNumber) {
        return new TwilioSmsSender(accountSid, authToken, fromNumber);
    }

    @Bean
    @ConditionalOnMissingBean(com.amincars.notifications.SmsNotificationSender.class)
    public SmsNotificationSender defaultSmsSender() {
        return new SmsNotificationSender();
    }

    @Bean
    @ConditionalOnProperty(name = "spring.mail.host")
    public JavaMailSender javaMailSender(
            @Value("${spring.mail.host}") String host,
            @Value("${spring.mail.port}") int port,
            @Value("${spring.mail.username}") String username,
            @Value("${spring.mail.password}") String password) {
        JavaMailSenderImpl sender = new JavaMailSenderImpl();
        sender.setHost(host);
        sender.setPort(port);
        sender.setUsername(username);
        sender.setPassword(password);
        Properties props = sender.getJavaMailProperties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.connectiontimeout", "5000");
        props.put("mail.smtp.timeout", "5000");
        props.put("mail.smtp.writetimeout", "5000");
        return sender;
    }

    @Bean
    @ConditionalOnMissingBean(EmailNotificationSender.class)
    public EmailNotificationSender emailNotificationSender(JavaMailSender mailSender) {
        return new EmailNotificationSender(mailSender);
    }
}