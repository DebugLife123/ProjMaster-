package com.spm.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Knife4jConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("软件项目管理系统API")
                        .description("企业级软件项目管理系统API文档")
                        .version("1.0.0")
                        .contact(new Contact().name("SPM团队").email("support@spm.com"))
                        .license(new License().name("商业许可")));
    }
}
