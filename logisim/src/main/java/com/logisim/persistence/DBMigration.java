package com.logisim.persistence;

import org.flywaydb.core.Flyway;

public class DBMigration {

    public static void migrate() {
        String url = System.getenv().getOrDefault("DB_URL", "jdbc:postgresql://localhost:5432/logisimdb");
        String user = System.getenv().getOrDefault("DB_USER", "abdullah");
        String pass = System.getenv().getOrDefault("DB_PASSWORD", "12345");

        Flyway flyway = Flyway.configure()
                .dataSource(url, user, pass)
                .locations("filesystem:sql")
                .load();

        flyway.migrate();
    }
}
