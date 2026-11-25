package com.group7.straytostay.dao;

import com.group7.straytostay.model.ListingType;
import com.group7.straytostay.model.Pet;
import com.group7.straytostay.model.PetStatus;
import com.group7.straytostay.model.Sex;
import com.group7.straytostay.model.Size;
import com.group7.straytostay.model.Species;
import com.group7.straytostay.util.DataSourceProvider;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * PostgreSQL implementation of PetDao using parameterized PreparedStatements only.
 */
public class PetDaoImpl implements PetDao {

    // Base SELECT column list shared across read queries
    private static final String SELECT_COLUMNS =
            "id, shelter_id, name, species, breed, sex, age_months, size, " +
            "description, medical_notes, vaccinated, neutered, " +
            "good_with_kids, good_with_pets, status, listing_type, created_at, updated_at";

    @Override
    public Optional<Pet> findById(long id) {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM pets WHERE id = ?";

        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find pet by id=" + id, e.getSQLState(), e);
        }
    }

    @Override
    public List<Pet> findByShelterId(long shelterId) {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM pets WHERE shelter_id = ? ORDER BY created_at DESC";
        List<Pet> pets = new ArrayList<>();

        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, shelterId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    pets.add(mapRow(rs));
                }
            }
            return pets;
        } catch (SQLException e) {
            throw new DaoException("Failed to list pets for shelterId=" + shelterId, e.getSQLState(), e);
        }
    }

    @Override
    public Optional<Long> findShelterIdByOwnerUserId(long ownerUserId) {
        String sql = "SELECT id FROM shelters WHERE owner_user_id = ?";

        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, ownerUserId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(rs.getLong("id"));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to resolve shelter for ownerUserId=" + ownerUserId, e.getSQLState(), e);
        }
    }

    @Override
    public Pet insert(Pet pet) {
        // Use PostgreSQL RETURNING clause to retrieve generated primary key and audit timestamps
        String sql = """
                INSERT INTO pets (
                    shelter_id, name, species, breed, sex, age_months, size,
                    description, medical_notes, vaccinated, neutered,
                    good_with_kids, good_with_pets, status, listing_type
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id, created_at, updated_at
                """;

        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, pet.getShelterId());
            ps.setString(2, pet.getName());
            ps.setString(3, pet.getSpecies().name());
            ps.setString(4, pet.getBreed());
            ps.setString(5, pet.getSex().name());

            // Nullable integer and enum fields must use setObject to preserve SQL NULL
            ps.setObject(6, pet.getAgeMonths(), Types.INTEGER);
            ps.setString(7, pet.getSize() != null ? pet.getSize().name() : null);

            ps.setString(8, pet.getDescription());
            ps.setString(9, pet.getMedicalNotes());
            ps.setBoolean(10, pet.isVaccinated());
            ps.setBoolean(11, pet.isNeutered());

            // Nullable booleans in PostgreSQL
            ps.setObject(12, pet.getGoodWithKids(), Types.BOOLEAN);
            ps.setObject(13, pet.getGoodWithPets(), Types.BOOLEAN);

            ps.setString(14, pet.getStatus().name());
            ps.setString(15, pet.getListingType().name());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return pet.toBuilder()
                            .id(rs.getLong("id"))
                            .createdAt(rs.getObject("created_at", OffsetDateTime.class))
                            .updatedAt(rs.getObject("updated_at", OffsetDateTime.class))
                            .build();
                }
                throw new DaoException("Insert into pets returned no generated key", null);
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to insert pet: " + pet.getName(), e.getSQLState(), e);
        }
    }

    @Override
    public boolean update(Pet pet) {
        String sql = """
                UPDATE pets
                SET name = ?, species = ?, breed = ?, sex = ?, age_months = ?, size = ?,
                    description = ?, medical_notes = ?, vaccinated = ?, neutered = ?,
                    good_with_kids = ?, good_with_pets = ?, listing_type = ?,
                    updated_at = NOW()
                WHERE id = ? AND shelter_id = ?
                """;

        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pet.getName());
            ps.setString(2, pet.getSpecies().name());
            ps.setString(3, pet.getBreed());
            ps.setString(4, pet.getSex().name());
            ps.setObject(5, pet.getAgeMonths(), Types.INTEGER);
            ps.setString(6, pet.getSize() != null ? pet.getSize().name() : null);
            ps.setString(7, pet.getDescription());
            ps.setString(8, pet.getMedicalNotes());
            ps.setBoolean(9, pet.isVaccinated());
            ps.setBoolean(10, pet.isNeutered());
            ps.setObject(11, pet.getGoodWithKids(), Types.BOOLEAN);
            ps.setObject(12, pet.getGoodWithPets(), Types.BOOLEAN);
            ps.setString(13, pet.getListingType().name());
            ps.setLong(14, pet.getId());
            ps.setLong(15, pet.getShelterId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Failed to update pet id=" + pet.getId(), e.getSQLState(), e);
        }
    }

    @Override
    public boolean updateStatus(long petId, PetStatus status) {
        String sql = "UPDATE pets SET status = ?, updated_at = NOW() WHERE id = ?";

        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status.name());
            ps.setLong(2, petId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Failed to update status for pet id=" + petId, e.getSQLState(), e);
        }
    }

    @Override
    public boolean delete(long id) {
        String sql = "DELETE FROM pets WHERE id = ?";

        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("Failed to delete pet id=" + id, e.getSQLState(), e);
        }
    }

    /**
     * Maps the current ResultSet row into an immutable Pet instance using Pet.Builder.
     */
    private Pet mapRow(ResultSet rs) throws SQLException {
        String sizeStr = rs.getString("size");

        return Pet.builder()
                .id(rs.getLong("id"))
                .shelterId(rs.getLong("shelter_id"))
                .name(rs.getString("name"))
                .species(Species.valueOf(rs.getString("species")))
                .breed(rs.getString("breed"))
                .sex(Sex.valueOf(rs.getString("sex")))
                .ageMonths(rs.getObject("age_months", Integer.class))
                .size(sizeStr != null ? Size.valueOf(sizeStr) : null)
                .description(rs.getString("description"))
                .medicalNotes(rs.getString("medical_notes"))
                .vaccinated(rs.getBoolean("vaccinated"))
                .neutered(rs.getBoolean("neutered"))
                .goodWithKids(rs.getObject("good_with_kids", Boolean.class))
                .goodWithPets(rs.getObject("good_with_pets", Boolean.class))
                .status(PetStatus.valueOf(rs.getString("status")))
                .listingType(ListingType.valueOf(rs.getString("listing_type")))
                .createdAt(rs.getObject("created_at", OffsetDateTime.class))
                .updatedAt(rs.getObject("updated_at", OffsetDateTime.class))
                .build();
    }
}
