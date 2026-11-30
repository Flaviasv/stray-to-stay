package com.group7.straytostay.dao;

import com.group7.straytostay.model.Inquiry;
import com.group7.straytostay.model.InquiryStatus;
import com.group7.straytostay.model.InquiryType;
import com.group7.straytostay.util.DataSourceProvider;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * PostgreSQL implementation of InquiryDao using parameterized PreparedStatements only.
 */
public class InquiryDaoImpl implements InquiryDao {

    @Override
    public Inquiry insert(Inquiry inquiry) {
        String sql = """
                INSERT INTO inquiries (pet_id, user_id, message, inquiry_type)
                VALUES (?, ?, ?, ?)
                RETURNING id, status, created_at
                """;

        try (Connection conn = DataSourceProvider.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, inquiry.getPetId());
            ps.setLong(2, inquiry.getUserId());
            ps.setString(3, inquiry.getMessage());
            ps.setString(4, inquiry.getInquiryType().name());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Inquiry(
                            rs.getLong("id"),
                            inquiry.getPetId(),
                            inquiry.getUserId(),
                            inquiry.getMessage(),
                            inquiry.getInquiryType(),
                            InquiryStatus.valueOf(rs.getString("status")),
                            rs.getObject("created_at", OffsetDateTime.class)
                    );
                }
                throw new DaoException("Insert into inquiries returned no generated key", null);
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to insert inquiry for petId=" + inquiry.getPetId(), e.getSQLState(), e);
        }
    }

    @Override
    public Optional<Inquiry> findById(long id) {
        String sql = "SELECT id, pet_id, user_id, message, inquiry_type, status, created_at FROM inquiries WHERE id = ?";

        try (Connection conn = DataSourceProvider.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find inquiry id=" + id, e.getSQLState(), e);
        }
    }

    @Override
    public List<Inquiry> findByPetId(long petId) {
        String sql = """
                SELECT id, pet_id, user_id, message, inquiry_type, status, created_at
                FROM inquiries
                WHERE pet_id = ?
                ORDER BY created_at DESC
                """;
        List<Inquiry> inquiries = new ArrayList<>();

        try (Connection conn = DataSourceProvider.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, petId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    inquiries.add(mapRow(rs));
                }
            }
            return inquiries;
        } catch (SQLException e) {
            throw new DaoException("Failed to list inquiries for petId=" + petId, e.getSQLState(), e);
        }
    }

    @Override
    public List<Inquiry> findByShelterId(long shelterId) {
        // Join pets table to retrieve all applications directed to a specific shelter
        String sql = """
                SELECT i.id, i.pet_id, i.user_id, i.message, i.inquiry_type, i.status, i.created_at
                FROM inquiries i
                JOIN pets p ON i.pet_id = p.id
                WHERE p.shelter_id = ?
                ORDER BY i.created_at DESC
                """;
        List<Inquiry> inquiries = new ArrayList<>();

        try (Connection conn = DataSourceProvider.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, shelterId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    inquiries.add(mapRow(rs));
                }
            }
            return inquiries;
        } catch (SQLException e) {
            throw new DaoException("Failed to list inquiries for shelterId=" + shelterId, e.getSQLState(), e);
        }
    }

    @Override
    public List<Inquiry> findByUserId(long userId) {
        String sql = """
                SELECT id, pet_id, user_id, message, inquiry_type, status, created_at
                FROM inquiries
                WHERE user_id = ?
                ORDER BY created_at DESC
                """;
        List<Inquiry> inquiries = new ArrayList<>();

        try (Connection conn = DataSourceProvider.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    inquiries.add(mapRow(rs));
                }
            }
            return inquiries;
        } catch (SQLException e) {
            throw new DaoException("Failed to list inquiries for userId=" + userId, e.getSQLState(), e);
        }
    }

    @Override
    public boolean updateStatus(long inquiryId, InquiryStatus status) {
        String sql = "UPDATE inquiries SET status = ? WHERE id = ?";

        try (Connection conn = DataSourceProvider.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status.name());
            ps.setLong(2, inquiryId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Failed to update status for inquiryId=" + inquiryId, e.getSQLState(), e);
        }
    }

    /**
     * Maps a ResultSet row to an immutable Inquiry object.
     */
    private Inquiry mapRow(ResultSet rs) throws SQLException {
        return new Inquiry(
                rs.getLong("id"),
                rs.getLong("pet_id"),
                rs.getLong("user_id"),
                rs.getString("message"),
                InquiryType.valueOf(rs.getString("inquiry_type")),
                InquiryStatus.valueOf(rs.getString("status")),
                rs.getObject("created_at", OffsetDateTime.class)
        );
    }
}
