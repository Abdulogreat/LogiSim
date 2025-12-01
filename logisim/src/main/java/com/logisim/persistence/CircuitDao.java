package com.logisim.persistence;

import com.logisim.model.Circuit;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CircuitDao {

    public Circuit create(Circuit c) throws SQLException {
        try (Connection conn = ConnectionManager.getConnection()) {
            String sql = "INSERT INTO circuits (project_id, name, data) VALUES (?, ?, ?) RETURNING id";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, c.getProjectId());
                ps.setString(2, c.getName());
                ps.setString(3, c.getData());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        c.setId(rs.getLong("id"));
                    }
                }
            }
        }
        return c;
    }

    public List<Circuit> findByProjectId(long projectId) throws SQLException {
        List<Circuit> list = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection()) {
            String sql = "SELECT id, project_id, name, data FROM circuits WHERE project_id = ? ORDER BY id";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, projectId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Circuit c = new Circuit();
                        c.setId(rs.getLong("id"));
                        c.setProjectId(rs.getLong("project_id"));
                        c.setName(rs.getString("name"));
                        c.setData(rs.getString("data"));
                        list.add(c);
                    }
                }
            }
        }
        return list;
    }

    public List<Circuit> findAll() throws SQLException {
        List<Circuit> list = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection()) {
            String sql = "SELECT id, project_id, name, data FROM circuits ORDER BY id";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Circuit c = new Circuit();
                        c.setId(rs.getLong("id"));
                        c.setProjectId(rs.getLong("project_id"));
                        c.setName(rs.getString("name"));
                        c.setData(rs.getString("data"));
                        list.add(c);
                    }
                }
            }
        }
        return list;
    }

    public Circuit findById(long id) throws SQLException {
        try (Connection conn = ConnectionManager.getConnection()) {
            String sql = "SELECT id, project_id,name,data FROM circuits WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Circuit c = new Circuit();
                        c.setId(rs.getLong("id"));
                        c.setProjectId(rs.getLong("project_id"));
                        c.setName(rs.getString("name"));
                        c.setData(rs.getString("data"));
                        return c;
                    }
                }
            }
        }
        return null;
    }

    public void update(Circuit c) throws SQLException {
        try (Connection conn = ConnectionManager.getConnection()) {
            String sql = "UPDATE circuits SET name = ?, data = ? WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, c.getName());
                ps.setString(2, c.getData());
                ps.setLong(3, c.getId());
                ps.executeUpdate();
            }
        }
    }

    public void delete(long id) throws SQLException {
        try (Connection conn = ConnectionManager.getConnection()) {
            String sql = "DELETE FROM circuits WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setLong(1, id);
                ps.executeUpdate();
            }
        }
    }
}
