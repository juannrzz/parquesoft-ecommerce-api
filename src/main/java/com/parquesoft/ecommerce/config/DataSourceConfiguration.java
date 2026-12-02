package com.parquesoft.ecommerce.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import javax.sql.DataSource;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

@Configuration
public class DataSourceConfiguration {

    @Bean
    public DataSource dataSource(Environment environment) {
        HikariConfig config = new HikariConfig();
        String renderDatabaseUrl = environment.getProperty("DATABASE_URL");

        if (renderDatabaseUrl != null && !renderDatabaseUrl.isBlank()) {
            configureRenderDatabase(config, renderDatabaseUrl);
        } else {
            config.setJdbcUrl(environment.getProperty(
                    "spring.datasource.url", "jdbc:postgresql://localhost:5432/ecommerce"));
            config.setUsername(environment.getProperty("spring.datasource.username", "postgres"));
            config.setPassword(environment.getProperty("spring.datasource.password", "root"));
        }

        config.setMaximumPoolSize(5);
        return new HikariDataSource(config);
    }

    private void configureRenderDatabase(HikariConfig config, String databaseUrl) {
        URI uri = URI.create(databaseUrl);
        String jdbcUrl = "jdbc:postgresql://" + uri.getHost() + ":" + uri.getPort() + uri.getRawPath();
        if (uri.getRawQuery() != null) jdbcUrl += "?" + uri.getRawQuery();

        String[] credentials = URLDecoder.decode(uri.getRawUserInfo(), StandardCharsets.UTF_8).split(":", 2);
        if (credentials.length != 2) throw new IllegalArgumentException("DATABASE_URL no contiene usuario y contraseña");

        config.setJdbcUrl(jdbcUrl);
        config.setUsername(credentials[0]);
        config.setPassword(credentials[1]);
    }
}
