package com.group7.straytostay.dao;

import com.group7.straytostay.model.PetPhoto;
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
 * PostgreSQL implementation of PetPhotoDao using parameterized PreparedStatements only.
 */
public class PetPhotoDaoImpl implements PetPhotoDao {

    @Override
    public PetPhoto insert(PetPhoto photo) {
        String sql = """
                INSERT INTO pet_photos (pet_id, stored_name, content_type, size_bytes, is_primary)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id, uploaded_at
                """;

        try (Connection conn = DataSourceProvider.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, photo.getPetId());
            ps.setString(2, photo.getStoredName());
            ps.setString(3, photo.getContentType());
            ps.setLong(4, photo.getSizeBytes());
            ps.setBoolean(5, photo.isPrimary());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new PetPhoto(
                            rs.getLong("id"),
                            photo.getPetId(),
                            photo.getStoredName(),
                            photo.getContentType(),
                            photo.getSizeBytes(),
                            photo.isPrimary(),
                            rs.getObject("uploaded_at", OffsetDateTime.class)
                    );
                }
                throw new DaoException("Insert into pet_photos returned no generated key", null);
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to insert photo metadata for petId=" + photo.getPetId(), e.getSQLState(), e);
        }
    }

    @Override
    public List<PetPhoto> findByPetId(long petId) {
        String sql = """
                SELECT id, pet_id, stored_name, content_type, size_bytes, is_primary, uploaded_at
                FROM pet_photos
                WHERE pet_id = ?
                ORDER BY is_primary DESC, uploaded_at ASC
                """;
        List<PetPhoto> photos = new ArrayList<>();

        try (Connection conn = DataSourceProvider.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, petId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    photos.add(mapRow(rs));
                }
            }
            return photos;
        } catch (SQLException e) {
            throw new DaoException("Failed to list photos for petId=" + petId, e.getSQLState(), e);
        }
    }

    @Override
    public Optional<PetPhoto> findByStoredName(String storedName) {
        String sql = """
                SELECT id, pet_id, stored_name, content_type, size_bytes, is_primary, uploaded_at
                FROM pet_photos
                WHERE stored_name = ?
                """;

        try (Connection conn = DataSourceProvider.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, storedName);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find photo " + storedName, e.getSQLState(), e);
        }
    }

    @Override
    public Optional<PetPhoto> findPrimaryByPetId(long petId) {
        String sql = """
                SELECT id, pet_id, stored_name, content_type, size_bytes, is_primary, uploaded_at
                FROM pet_photos
                WHERE pet_id = ? AND is_primary = TRUE
                LIMIT 1
                """;

        try (Connection conn = DataSourceProvider.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, petId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find primary photo for petId=" + petId, e.getSQLState(), e);
        }
    }

    @Override
    public void clearPrimaryForPet(long petId) {
        String sql = "UPDATE pet_photos SET is_primary = FALSE WHERE pet_id = ? AND is_primary = TRUE";

        try (Connection conn = DataSourceProvider.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, petId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Failed to clear primary photo for petId=" + petId, e.getSQLState(), e);
        }
    }

    @Override
    public boolean delete(long id) {
        String sql = "DELETE FROM pet_photos WHERE id = ?";

        try (Connection conn = DataSourceProvider.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Failed to delete pet photo id=" + id, e.getSQLState(), e);
        }
    }

    /**
     * Maps a ResultSet row to an immutable PetPhoto object.
     */
    private PetPhoto mapRow(ResultSet rs) throws SQLException {
        return new PetPhoto(
                rs.getLong("id"),
                rs.getLong("pet_id"),
                rs.getString("stored_name"),
                rs.getString("content_type"),
                rs.getLong("size_bytes"),
                rs.getBoolean("is_primary"),
                rs.getObject("uploaded_at", OffsetDateTime.class)
        );
    }
}
