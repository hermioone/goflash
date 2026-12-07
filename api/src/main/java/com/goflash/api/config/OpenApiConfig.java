package com.goflash.api.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI goFlashOpenAPI() {
        final String schemeName = "bearerAuth";
        return new OpenAPI()
                .info(new Info()
                        .title("GoFlashDeals API")
                        .description("GoFlashDeals Spring Boot 3.4 + MyBatis-Plus + Sa-Token API")
                        .version("v1"))
                .addSecurityItem(new SecurityRequirement().addList(schemeName))
                .components(new Components().addSecuritySchemes(schemeName,
                        new SecurityScheme()
                                .name(schemeName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("Sa-Token")));
    }

    @Bean
    public GroupedOpenApi appApiGroup() {
        return GroupedOpenApi.builder()
                .group("app")
                .displayName("应用接口")
                .pathsToMatch("/api/shop/**", "/api/auth/**", "/api/account/**", "/api/medias/**")
                .build();
    }

    @Bean
    public GroupedOpenApi manageApiGroup() {
        return GroupedOpenApi.builder()
                .group("manage")
                .displayName("管理接口")
                .pathsToMatch("/api/manage/**")
                .build();
    }
}
