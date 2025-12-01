package com.logisim;

import com.logisim.persistence.ConnectionManager;
import org.junit.jupiter.api.Test;

import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;

public class ConnectionManagerTest {
    @Test
    public void testConnection() throws Exception {
        // Only run when DB_TEST env var is set to true; otherwise skip
        String dbTest = System.getenv("DB_TEST");
        if (dbTest == null || !dbTest.equalsIgnoreCase("true")) {
            System.out.println("DB_TEST not set, skipping integration test.");
            return;
        }
        com.logisim.TestSupport.runMigrationsIfNeeded();
        Connection c = ConnectionManager.getConnection();
        assertNotNull(c);
        assertFalse(c.isClosed());
        c.close();
    }
}
