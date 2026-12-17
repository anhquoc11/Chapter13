package com.example.studentapp.DAO;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

public class DBUtil {

    private static volatile EntityManagerFactory emf;

    public static EntityManagerFactory getEmFactory() {
        if (emf == null) {
            synchronized (DBUtil.class) {
                if (emf == null) {
                    Map<String, Object> overrides = buildEnvOverrides();
                    emf = overrides.isEmpty()
                            ? Persistence.createEntityManagerFactory("emailListPU")
                            : Persistence.createEntityManagerFactory("emailListPU", overrides);
                }
            }
        }
        return emf;
    }

    public static void closeEmFactory() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }

    private static Map<String, Object> buildEnvOverrides() {
        Map<String, Object> props = new HashMap<>();
        String databaseUrl = System.getenv("DATABASE_URL");
        String envDbUrl = System.getenv("DB_URL");

        if (databaseUrl != null && !databaseUrl.isBlank()) {
            URI uri = URI.create(databaseUrl.trim());
            String userInfo = uri.getUserInfo();
            if (userInfo != null && userInfo.contains(":")) {
                String[] parts = userInfo.split(":", 2);
                props.put("jakarta.persistence.jdbc.user", parts[0]);
                props.put("jakarta.persistence.jdbc.password", parts[1]);
            }
            int port = uri.getPort() > 0 ? uri.getPort() : 5432;
            String query = uri.getQuery();
            String base = "jdbc:postgresql://" + uri.getHost() + ":" + port + uri.getPath();
            String jdbcUrl = (query != null && !query.isBlank())
                    ? (query.contains("sslmode=") ? base + "?" + query : base + "?" + query + "&sslmode=prefer")
                    : base + "?sslmode=prefer";
            props.put("jakarta.persistence.jdbc.url", jdbcUrl);
        } else if (envDbUrl != null && !envDbUrl.isBlank()) {
            props.put("jakarta.persistence.jdbc.url", envDbUrl.trim());
            String dbUser = System.getenv("DB_USER");
            String dbPassword = System.getenv("DB_PASSWORD");
            if (dbUser != null) {
                props.put("jakarta.persistence.jdbc.user", dbUser);
            }
            if (dbPassword != null) {
                props.put("jakarta.persistence.jdbc.password", dbPassword);
            }
        }
        return props;
    }
}
