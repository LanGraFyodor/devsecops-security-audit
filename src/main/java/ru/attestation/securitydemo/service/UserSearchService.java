package ru.attestation.securitydemo.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.stereotype.Service;

@Service
public class UserSearchService {

    private final DataSource dataSource;

    public UserSearchService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<Map<String, Object>> findByName(String name) throws SQLException {
        String sql = "SELECT id, name, email FROM users WHERE name = ?";
        List<Map<String, Object>> users = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            try (ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Map<String, Object> user = new LinkedHashMap<>();
                user.put("id", resultSet.getLong("id"));
                user.put("name", resultSet.getString("name"));
                user.put("email", resultSet.getString("email"));
                users.add(user);
            }
            }
        }

        return users;
    }
}
