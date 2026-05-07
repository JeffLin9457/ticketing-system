package com.jeff.ticketing.common.config;

import com.jeff.ticketing.common.exception.GlobalExceptionHandler;
import com.jeff.ticketing.common.filter.TraceFilter;
import com.jeff.ticketing.common.filter.TraceMdcTaskDecorator;
import com.jeff.ticketing.common.filter.TraceRestTemplateInterceptor;
import com.jeff.ticketing.common.filter.UserContextFilter;
import com.jeff.ticketing.common.handler.AutoFillMetaObjectHandler;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.Ordered;

@Configuration
@Import({GlobalExceptionHandler.class, MybatisPlusConfig.class, RedisConfig.class, AutoFillMetaObjectHandler.class})
public class CommonAutoConfiguration {

    @Bean
    public FilterRegistrationBean<TraceFilter> traceFilter() {
        FilterRegistrationBean<TraceFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new TraceFilter());
        registration.addUrlPatterns("/*");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registration;
    }

    @Bean
    public FilterRegistrationBean<UserContextFilter> userContextFilter() {
        FilterRegistrationBean<UserContextFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new UserContextFilter());
        registration.addUrlPatterns("/web/*");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 1);
        return registration;
    }

    @Bean
    public TraceRestTemplateInterceptor traceRestTemplateInterceptor() {
        return new TraceRestTemplateInterceptor();
    }

    @Bean
    public TraceMdcTaskDecorator traceMdcTaskDecorator() {
        return new TraceMdcTaskDecorator();
    }

    @Configuration
    @ConditionalOnClass(name = "feign.RequestInterceptor")
    static class FeignTraceConfiguration {

        @Bean
        public com.jeff.ticketing.common.filter.TraceFeignInterceptor traceFeignInterceptor() {
            return new com.jeff.ticketing.common.filter.TraceFeignInterceptor();
        }
    }
}
