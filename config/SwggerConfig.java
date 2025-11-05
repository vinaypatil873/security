package com.sidbi.onlinepan.security.config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;

import java.util.List;

@Configuration
public class SwggerConfig {

    @Value("${dev-url}")
    private String devUrl;

    @Value("${prod-url}")
    private String prodUrl;
    @Value("${uat-url}")
    private String uatUrl;

    @Bean
    OpenAPI myOpenAPI() {
        Server devServer = new Server();
        devServer.setUrl(devUrl);
        devServer.setDescription("Server URL in Development environment");

        Server prodServer = new Server();
        prodServer.setUrl(prodUrl);
        prodServer.setDescription("Server URL in Production environment");
        Server uatServer = new Server();
        uatServer.setUrl(uatUrl);
        uatServer.setDescription("Server URL in UAT environment");

        Info info = new Info().title("SIDBI PARTNER APIs").version("1.0")
                .description("This API exposes endpoints to manage SIDBI PARTNER");

        return new OpenAPI().info(info).servers(List.of(devServer, prodServer,uatServer));
    }
}
