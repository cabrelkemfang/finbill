package io.growtogether.com.user.application.configuration;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ApiVersionConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void configureApiVersioning(ApiVersionConfigurer configurer) {
        configurer
                .setDefaultVersion("1.0")
                .addSupportedVersions("1.0", "1.1","2.0")
                .useQueryParam("api-version");
//                .useRequestHeader("API-Version");
    }
}
