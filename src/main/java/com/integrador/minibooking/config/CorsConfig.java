package com.integrador.minibooking.config;

import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.HeaderParameter;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.EnumSet;

@Configuration
public class CorsConfig {

    @Bean
    public WebMvcConfigurer corsConfigurer(SeguridadApiInterceptor seguridadApi) {

        return new WebMvcConfigurer() {

            @Override
            public void addInterceptors(InterceptorRegistry registry) {
                registry.addInterceptor(seguridadApi).addPathPatterns("/api/**");
            }

            @Override
            public void addCorsMappings(CorsRegistry registry) {

                registry.addMapping("/api/**")
                        .allowedOrigins(
                                "http://localhost:5173",
                                "http://localhost:3000"
                        )
                        .allowedMethods(
                                "GET",
                                "POST",
                                "PUT",
                                "DELETE",
                                "OPTIONS"
                        )
                        .allowedHeaders("Content-Type", "Accept", SeguridadApiInterceptor.HEADER_CSRF)
                        .allowCredentials(true);
            }
        };
    }

    @Bean
    OpenApiCustomizer documentarProteccionDeEscritura() {
        var escrituras = EnumSet.of(PathItem.HttpMethod.POST, PathItem.HttpMethod.PUT, PathItem.HttpMethod.DELETE);
        return openApi -> openApi.getPaths().forEach((ruta, item) -> {
            if (ruta.startsWith("/api/")) {
                item.readOperationsMap().forEach((metodo, operacion) -> {
                    if (escrituras.contains(metodo)) {
                        operacion.addParametersItem(new HeaderParameter()
                                .name(SeguridadApiInterceptor.HEADER_CSRF)
                                .description("Protección CSRF. Usá el valor 1.")
                                .required(true)
                                .schema(new StringSchema()._default(SeguridadApiInterceptor.VALOR_CSRF)));
                    }
                });
            }
        });
    }
}
