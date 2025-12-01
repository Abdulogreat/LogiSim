package com.logisim.persistence;

import com.logisim.model.Project;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProjectDao {

    public Project create(Project project) throws SQLException {
        try (Connection conn = ConnectionManager.getConnection()) {
            String sql = "INSERT INTO projects (name) VALUES (?) RETURNING id, name, created_at";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, project.getName());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        project.setId(rs.getLong("id"));
                        project.setName(rs.getString("name"));
                        // ignore createdAt for now
                    }
                }
            }
        }
        return project;
    }

    public List<Project> findAll() throws SQLException {
        List<Project> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection()) {
            String sql = "SELECT id, name, created_at FROM projects ORDER BY id";
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Project p = new Project();
                    p.setId(rs.getLong("id"));
                    p.setName(rs.getString("name"));
                    // ignore createdAt
                    result.add(p);
                }
            }
        }
        return result;
    }

    public Project findById(long id) throws SQLException {
        try (Connection conn = ConnectionManager.getConnection()) {
            String sql = "SELECT id, name, created_at FROM projects WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Project p = new Project();
                        p.setId(rs.getLong("id"));
                        p.setName(rs.getString("name"));
                        return p;
                    }
                }
            }
        }
        return null;
    }

    public void delete(long id) throws SQLException {
        try (Connection conn = ConnectionManager.getConnection()) {
            String sql = "DELETE FROM projects WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, id);
                ps.executeUpdate();
            }
        }
    }
}
