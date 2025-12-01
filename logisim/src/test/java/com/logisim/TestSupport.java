package com.logisim;

import com.logisim.persistence.DBMigration;

public class TestSupport {
    public static void runMigrationsIfNeeded() {
        String dbTest = System.getenv("DB_TEST");
        if (dbTest == null || !dbTest.equalsIgnoreCase("true")) return;
        try {
            DBMigration.migrate();
        } catch (Exception e) {
            System.out.println("Unable to run migrations for tests: " + e.getMessage());
        }
    }
}
