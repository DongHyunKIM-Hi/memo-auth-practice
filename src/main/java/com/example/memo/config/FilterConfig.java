package com.example.memo.config;

import com.example.memo.filter.IdentityHeaderFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// 필터는 @Component 없이 FilterRegistrationBean으로만 등록합니다.
// 두 방법을 같이 쓰면 같은 필터가 두 번 돕니다.
@Configuration
public class FilterConfig {

    @Bean
    public FilterRegistrationBean<IdentityHeaderFilter> identityHeaderFilter() {
        FilterRegistrationBean<IdentityHeaderFilter> registration =
                new FilterRegistrationBean<>(new IdentityHeaderFilter());
        registration.setOrder(1);
        registration.addUrlPatterns("/api/*");
        return registration;
    }
}
