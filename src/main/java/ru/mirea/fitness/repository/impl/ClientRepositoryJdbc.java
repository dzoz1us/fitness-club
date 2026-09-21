package ru.mirea.fitness.repository.impl;

import ru.mirea.fitness.exception.DataAccessException;
import ru.mirea.fitness.model.Client;
import ru.mirea.fitness.repository.ClientRepository;
import ru.mirea.fitness.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClientRepositoryJdbc implements ClientRepository {

    private static final String SELECT_BASE =
            "SELECT id, full_name, email, phone, birth_date, created_at FROM clients ";

    @Override
    public Client save(Client c) {
        String sql = "INSERT INTO clients (full_name, email, phone, birth_date) " +
                     "VALUES (?, ?, ?, ?) RETURNING id, created_at";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getFullName());
            ps.setString(2, c.getEmail());
            ps.setString(3, c.getPhone());
            ps.setDate(4, Date.valueOf(c.getBirthDate()));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    c.setId(rs.getLong("id"));
                    c.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                }
            }
            return c;
        } catch (SQLException e) {
            throw new DataAccessException("Ошибка сохранения клиента: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Client> findById(Long id) {
        String sql = SELECT_BASE + "WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Ошибка поиска клиента по id: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Client> findAll() {
        String sql = SELECT_BASE + "ORDER BY id";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return mapAll(rs);
        } catch (SQLException e) {
            throw new DataAccessException("Ошибка выборки клиентов: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Client> searchByName(String query) {
        String sql = SELECT_BASE + "WHERE LOWER(full_name) LIKE LOWER(?) ORDER BY id";
        return searchByLike(sql, "%" + query + "%");
    }

    @Override
    public List<Client> searchByEmail(String query) {
        String sql = SELECT_BASE + "WHERE LOWER(email) LIKE LOWER(?) ORDER BY id";
        return searchByLike(sql, "%" + query + "%");
    }

    private List<Client> searchByLike(String sql, String pattern) {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                return mapAll(rs);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Ошибка поиска клиентов: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean update(Client c) {
        String sql = "UPDATE clients SET full_name=?, email=?, phone=?, birth_date=? WHERE id=?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getFullName());
            ps.setString(2, c.getEmail());
            ps.setString(3, c.getPhone());
            ps.setDate(4, Date.valueOf(c.getBirthDate()));
            ps.setLong(5, c.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Ошибка обновления клиента: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        String sql = "DELETE FROM clients WHERE id=?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Ошибка удаления клиента: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existsByEmail(String email) {
        String sql = "SELECT 1 FROM clients WHERE LOWER(email)=LOWER(?) LIMIT 1";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Ошибка проверки email: " + e.getMessage(), e);
        }
    }

    @Override
    public long count() {
        String sql = "SELECT COUNT(*) FROM clients";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getLong(1);
        } catch (SQLException e) {
            throw new DataAccessException("Ошибка подсчёта клиентов: " + e.getMessage(), e);
        }
    }

    private Client map(ResultSet rs) throws SQLException {
        Client c = new Client();
        c.setId(rs.getLong("id"));
        c.setFullName(rs.getString("full_name"));
        c.setEmail(rs.getString("email"));
        c.setPhone(rs.getString("phone"));
        c.setBirthDate(rs.getDate("birth_date").toLocalDate());
        c.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return c;
    }

    private List<Client> mapAll(ResultSet rs) throws SQLException {
        List<Client> list = new ArrayList<>();
        while (rs.next()) list.add(map(rs));
        return list;
    }
}