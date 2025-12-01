package com.logisim;

import com.logisim.model.Project;
import com.logisim.persistence.ProjectDao;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

public class ProjectDaoTest {
    @Test
    public void createAndFindProject() throws SQLException {
        String dbTest = System.getenv("DB_TEST");
        if (dbTest == null || !dbTest.equalsIgnoreCase("true")) {
            System.out.println("DB_TEST not set, skipping integration test.");
            return;
        }
        com.logisim.TestSupport.runMigrationsIfNeeded();

        ProjectDao dao = new ProjectDao();
        Project p = new Project();
        p.setName("TestProject");
        Project created = dao.create(p);
        assertNotNull(created.getId());
        Project found = dao.findById(created.getId());
        assertNotNull(found);
        assertEquals("TestProject", found.getName());

        // cleanup
        dao.delete(created.getId());
    }
}
