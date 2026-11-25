package com.group7.straytostay.dao;

import com.group7.straytostay.model.Role;
import com.group7.straytostay.model.User;
import com.group7.straytostay.util.DataSourceProvider;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

public class UserDaoImpl implements UserDao {

    private static final String UNIQUE_VIOLATION = "23505";
    private static final String COLUMNS =
            "id, email, password_hash, full_name, role, city, province, active";

    @Override
    public Optional<User> findById(long id) {
        String sql = "SELECT " + COLUMNS + " FROM users WHERE id = ?";
        try (Connection c = DataSourceProvider.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            return readOne(ps);
        } catch (SQLException e) {
            throw new DaoException("findById failed for user " + id, e);
        }
    }

    @Override
    public Optional<User> findByEmail(String email) {
        String sql = "SELECT " + COLUMNS + " FROM users WHERE email = ?";
        try (Connection c = DataSourceProvider.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            return readOne(ps);
        } catch (SQLException e) {
            throw new DaoException("findByEmail failed", e);
        }
    }

    @Override
    public User insert(User user) {
        try (Connection c = DataSourceProvider.getInstance().getConnection()) {
            return insertUser(c, user);
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    @Override
    public User insertWithShelter(User user, String shelterName, String shelterCity) {
        try (Connection c = DataSourceProvider.getInstance().getConnection()) {
            c.setAutoCommit(false);
            try {
                User saved = insertUser(c, user);
                insertShelter(c, saved, shelterName, shelterCity);
                c.commit();
                return saved;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    private static User insertUser(Connection c, User u) throws SQLException {
        String sql = "INSERT INTO users (email, password_hash, full_name, role, city, province, active) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getEmail());
            ps.setString(2, u.getPasswordHash());
            ps.setString(3, u.getFullName());
            ps.setString(4, u.getRole().name());
            ps.setString(5, u.getCity());
            ps.setString(6, u.getProvince());
            ps.setBoolean(7, u.isActive());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return new User(keys.getLong("id"), u.getEmail(), u.getPasswordHash(), u.getFullName(),
                        u.getRole(), u.getCity(), u.getProvince(), u.isActive());
            }
        }
    }

    private static void insertShelter(Connection c, User owner, String name, String city) throws SQLException {
        String sql = "INSERT INTO shelters (owner_user_id, name, email, city) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, owner.getId());
            ps.setString(2, name);
            ps.setString(3, owner.getEmail());
            ps.setString(4, city);
            ps.executeUpdate();
        }
    }

    /** Only the users insert can break a unique rule here: a new user cannot own a shelter yet. */
    private static DaoException translate(SQLException e) {
        if (UNIQUE_VIOLATION.equals(e.getSQLState())) {
            return new DuplicateEmailException(e);
        }
        return new DaoException("insert failed for user", e);
    }

    private static Optional<User> readOne(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
        }
    }

    private static User mapRow(ResultSet rs) throws SQLException {
        return new User(rs.getLong("id"), rs.getString("email"), rs.getString("password_hash"),
                rs.getString("full_name"), Role.valueOf(rs.getString("role")), rs.getString("city"),
                rs.getString("province"), rs.getBoolean("active"));
    }
}
