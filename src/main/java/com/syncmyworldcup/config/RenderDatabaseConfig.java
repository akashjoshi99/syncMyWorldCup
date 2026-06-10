package com.syncmyworldcup.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("prod")
public class RenderDatabaseConfig {

    @Bean
    DataSource dataSource(@Value("${DATABASE_URL}") String databaseUrl) {
        if (databaseUrl == null || databaseUrl.isBlank()) {
            throw new IllegalStateException("DATABASE_URL must be set in production");
        }

        HikariConfig config = new HikariConfig();
        if (databaseUrl.startsWith("jdbc:")) {
            config.setJdbcUrl(databaseUrl);
        } else {
            ParsedPostgresUrl parsed = ParsedPostgresUrl.from(databaseUrl);
            config.setJdbcUrl(parsed.jdbcUrl());
            config.setUsername(parsed.username());
            config.setPassword(parsed.password());
        }
        config.setDriverClassName("org.postgresql.Driver");
        return new HikariDataSource(config);
    }

    private record ParsedPostgresUrl(String jdbcUrl, String username, String password) {

        static ParsedPostgresUrl from(String databaseUrl) {
            String normalized = databaseUrl.replaceFirst("^postgres://", "postgresql://");
            if (!normalized.startsWith("postgresql://")) {
                throw new IllegalArgumentException("Unsupported DATABASE_URL format");
            }

            String withoutScheme = normalized.substring("postgresql://".length());
            int atIndex = withoutScheme.lastIndexOf('@');
            if (atIndex < 0) {
                throw new IllegalArgumentException("DATABASE_URL is missing credentials");
            }

            String userInfo = withoutScheme.substring(0, atIndex);
            String hostAndPath = withoutScheme.substring(atIndex + 1);
            int colonIndex = userInfo.indexOf(':');
            if (colonIndex < 0) {
                throw new IllegalArgumentException("DATABASE_URL is missing password");
            }

            String username = userInfo.substring(0, colonIndex);
            String password = userInfo.substring(colonIndex + 1);
            String jdbcUrl = "jdbc:postgresql://" + hostAndPath;
            return new ParsedPostgresUrl(jdbcUrl, username, password);
        }
    }
}
