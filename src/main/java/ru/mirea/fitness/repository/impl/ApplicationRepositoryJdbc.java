package ru.mirea.fitness.repository.impl;

import ru.mirea.fitness.exception.DataAccessException;
import ru.mirea.fitness.model.*;
import ru.mirea.fitness.repository.ApplicationRepository;
import ru.mirea.fitness.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ApplicationRepositoryJdbc implements ApplicationRepository {

    private static final String SELECT_BASE =
        "SELECT a.id, a.client_id, c.full_name AS client_name, " +
        "       a.membership_type, a.status, a.price, a.start_date, " +
        "       a.created_at, a.comment " +
        "FROM membership_applications a " +
        "JOIN clients c ON c.id = a.client_id ";

    @Override
    public MembershipApplication save(MembershipApplication a) {
        String sql = "INSERT INTO membership_applications " +
                "(client_id, membership_type, status, price, start_date, comment) " +
                "VALUES (?, ?, ?, ?, ?, ?) RETURNING id, created_at";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, a.getClientId());
            ps.setString(2, a.getType().name());
            ps.setString(3, a.getStatus().name());
            ps.setBigDecimal(4, a.getPrice());
            ps.setDate(5, Date.valueOf(a.getStartDate()));
            ps.setString(6, a.getComment());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    a.setId(rs.getLong("id"));
                    a.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                }
            }
            return a;
        } catch (SQLException e) {
            throw new DataAccessException("Ошибка сохранения заявки: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<MembershipApplication> findById(Long id) {
        String sql = SELECT_BASE + "WHERE a.id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Ошибка поиска заявки: " + e.getMessage(), e);
        }
    }

    @Override
    public List<MembershipApplication> findAll() {
        String sql = SELECT_BASE + "ORDER BY a.id";
        return runList(sql, null);
    }

    @Override
    public List<MembershipApplication> searchByClientName(String query) {
        String sql = SELECT_BASE +
                "WHERE LOWER(c.full_name) LIKE LOWER(?) ORDER BY a.id";
        return runList(sql, "%" + query + "%");
    }

    @Override
    public List<MembershipApplication> findByStatus(ApplicationStatus status) {
        String sql = SELECT_BASE + "WHERE a.status = ? ORDER BY a.id";
        return runList(sql, status.name());
    }

    @Override
    public List<MembershipApplication> findByType(MembershipType type) {
        String sql = SELECT_BASE + "WHERE a.membership_type = ? ORDER BY a.id";
        return runList(sql, type.name());
    }

    @Override
    public List<MembershipApplication> sortByCreatedAt(boolean asc) {
        String sql = SELECT_BASE + "ORDER BY a.created_at " + (asc ? "ASC" : "DESC");
        return runList(sql, null);
    }

    @Override
    public List<MembershipApplication> sortByPrice(boolean asc) {
        String sql = SELECT_BASE + "ORDER BY a.price " + (asc ? "ASC" : "DESC");
        return runList(sql, null);
    }

    @Override
    public boolean update(MembershipApplication a) {
        String sql = "UPDATE membership_applications SET " +
                "client_id=?, membership_type=?, status=?, price=?, start_date=?, comment=? " +
                "WHERE id=?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, a.getClientId());
            ps.setString(2, a.getType().name());
            ps.setString(3, a.getStatus().name());
            ps.setBigDecimal(4, a.getPrice());
            ps.setDate(5, Date.valueOf(a.getStartDate()));
            ps.setString(6, a.getComment());
            ps.setLong(7, a.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Ошибка обновления заявки: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean updateStatus(Long id, ApplicationStatus status) {
        String sql = "UPDATE membership_applications SET status=? WHERE id=?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setLong(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Ошибка смены статуса: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        String sql = "DELETE FROM membership_applications WHERE id=?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Ошибка удаления заявки: " + e.getMessage(), e);
        }
    }

    @Override
    public long count() {
        String sql = "SELECT COUNT(*) FROM membership_applications";
        return simpleCount(sql, null);
    }

    @Override
    public long countByStatus(ApplicationStatus status) {
        String sql = "SELECT COUNT(*) FROM membership_applications WHERE status = ?";
        return simpleCount(sql, status.name());
    }

    private long simpleCount(String sql, String param) {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Ошибка подсчёта: " + e.getMessage(), e);
        }
    }

    private List<MembershipApplication> runList(String sql, String param) {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                List<MembershipApplication> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Ошибка запроса заявок: " + e.getMessage(), e);
        }
    }

    private MembershipApplication map(ResultSet rs) throws SQLException {
        MembershipApplication a = new MembershipApplication();
        a.setId(rs.getLong("id"));
        a.setClientId(rs.getLong("client_id"));
        a.setClientName(rs.getString("client_name"));
        a.setType(MembershipType.valueOf(rs.getString("membership_type")));
        a.setStatus(ApplicationStatus.valueOf(rs.getString("status")));
        a.setPrice(rs.getBigDecimal("price"));
        a.setStartDate(rs.getDate("start_date").toLocalDate());
        a.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        a.setComment(rs.getString("comment"));
        return a;
    }
}