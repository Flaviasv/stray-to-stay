package com.group7.straytostay.dao;

import com.group7.straytostay.model.Review;
import com.group7.straytostay.util.DataSourceProvider;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;

public class ReviewDaoImpl implements ReviewDao {

    @Override
    public Review insert(Review r) {
        String sql = "INSERT INTO reviews (shelter_id, user_id, rating, comment) "
                + "VALUES (?, ?, ?, ?) RETURNING id, created_at";
        try (Connection c = DataSourceProvider.getInstance().getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, r.getShelterId());
            ps.setLong(2, r.getUserId());
            ps.setInt(3, r.getRating());
            if (r.getComment() == null) {
                ps.setNull(4, Types.VARCHAR);
            } else {
                ps.setString(4, r.getComment());
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                Timestamp ts = rs.getTimestamp("created_at");
                Instant createdAt = ts == null ? null : ts.toInstant();
                return new Review(rs.getLong("id"), r.getShelterId(), r.getUserId(),
                        r.getRating(), r.getComment(), createdAt);
            }
        } catch (SQLException e) {
            throw new DaoException("insert failed for review on shelter " + r.getShelterId(), e);
        }
    }

    @Override
    public List<Review> findByShelterId(long shelterId) {
        String sql = "SELECT id, shelter_id, user_id, rating, comment, created_at "
                + "FROM reviews WHERE shelter_id = ? ORDER BY created_at DESC, id DESC";
        List<Review> out = new ArrayList<>();
        try (Connection c = DataSourceProvider.getInstance().getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, shelterId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("created_at");
                    out.add(new Review(
                            rs.getLong("id"),
                            rs.getLong("shelter_id"),
                            rs.getLong("user_id"),
                            rs.getInt("rating"),
                            rs.getString("comment"),
                            ts == null ? null : ts.toInstant()));
                }
            }
            return out;
        } catch (SQLException e) {
            throw new DaoException("review lookup failed for shelter " + shelterId, e);
        }
    }

    @Override
    public OptionalDouble averageRatingByShelterId(long shelterId) {
        String sql = "SELECT AVG(rating) AS avg_rating FROM reviews WHERE shelter_id = ?";
        try (Connection c = DataSourceProvider.getInstance().getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, shelterId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return OptionalDouble.empty();
                }
                double avg = rs.getDouble("avg_rating");
                return rs.wasNull() ? OptionalDouble.empty() : OptionalDouble.of(avg);
            }
        } catch (SQLException e) {
            throw new DaoException("average rating lookup failed for shelter " + shelterId, e);
        }
    }
}
