package com.example.userapi.config;

import java.util.Objects;
import org.h2.server.web.JakartaWebServlet;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.h2.H2ConsoleProperties;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnClass(JakartaWebServlet.class)
@ConditionalOnProperty(prefix = "spring.h2.console", name = "enabled", havingValue = "true")
@EnableConfigurationProperties({H2ConsoleProperties.class, DataSourceProperties.class})
public class H2ConsoleConfig {

    @Bean(name = "h2Console")
    public ServletRegistrationBean<JakartaWebServlet> h2Console(
            H2ConsoleProperties consoleProperties,
            DataSourceProperties dataSourceProperties,
            @Value("${spring.application.name:user-api}") String applicationName
    ) {
        String driver = Objects.requireNonNullElse(
                dataSourceProperties.getDriverClassName(),
                "org.h2.Driver"
        );
        String jdbcUrl = Objects.requireNonNull(
                dataSourceProperties.getUrl(),
                "spring.datasource.url is required"
        );
        String username = Objects.requireNonNullElse(dataSourceProperties.getUsername(), "sa");

        String path = consoleProperties.getPath();
        String urlMapping = path.endsWith("/") ? path + "*" : path + "/*";

        ServletRegistrationBean<JakartaWebServlet> registration = new ServletRegistrationBean<>(
                new UserApiH2WebServlet(applicationName, driver, jdbcUrl, username),
                urlMapping
        );

        H2ConsoleProperties.Settings settings = consoleProperties.getSettings();
        if (settings.isTrace()) {
            registration.addInitParameter("trace", "");
        }
        if (settings.isWebAllowOthers()) {
            registration.addInitParameter("webAllowOthers", "");
        }

        return registration;
    }
}
