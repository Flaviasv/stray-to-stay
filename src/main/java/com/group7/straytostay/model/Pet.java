package com.group7.straytostay.model;

import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * Immutable domain model representing a row in the 'pets' table.
 * Constructed via Pet.builder() to cleanly handle optional and nullable fields.
 */
public final class Pet {

    // Primary and foreign keys
    private final Long id;
    private final long shelterId;

    // Core required attributes
    private final String name;
    private final Species species;
    private final Sex sex;
    private final boolean vaccinated;
    private final boolean neutered;
    private final PetStatus status;
    private final ListingType listingType;

    // Optional / nullable attributes in PostgreSQL
    private final String breed;
    private final Integer ageMonths;
    private final Size size;
    private final String description;
    private final String medicalNotes;
    private final Boolean goodWithKids;
    private final Boolean goodWithPets;

    // Database-managed audit timestamps
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    /**
     * Private constructor enforcing construction through Pet.Builder.
     */
    private Pet(Builder builder) {
        this.id = builder.id;
        this.shelterId = builder.shelterId;
        this.name = Objects.requireNonNull(builder.name, "Pet name is required");
        this.species = Objects.requireNonNull(builder.species, "Pet species is required");
        this.sex = builder.sex != null ? builder.sex : Sex.UNKNOWN;
        this.breed = builder.breed;
        this.ageMonths = builder.ageMonths;
        this.size = builder.size;
        this.description = builder.description;
        this.medicalNotes = builder.medicalNotes;
        this.vaccinated = builder.vaccinated;
        this.neutered = builder.neutered;
        this.goodWithKids = builder.goodWithKids;
        this.goodWithPets = builder.goodWithPets;
        this.status = builder.status != null ? builder.status : PetStatus.AVAILABLE;
        this.listingType = builder.listingType != null ? builder.listingType : ListingType.ADOPTION;
        this.createdAt = builder.createdAt;
        this.updatedAt = builder.updatedAt;
    }

    /**
     * Entry point for creating a new Pet instance.
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Creates a Builder pre-populated with this Pet's values for easy immutable updates.
     */
    public Builder toBuilder() {
        return new Builder()
                .id(this.id)
                .shelterId(this.shelterId)
                .name(this.name)
                .species(this.species)
                .breed(this.breed)
                .sex(this.sex)
                .ageMonths(this.ageMonths)
                .size(this.size)
                .description(this.description)
                .medicalNotes(this.medicalNotes)
                .vaccinated(this.vaccinated)
                .neutered(this.neutered)
                .goodWithKids(this.goodWithKids)
                .goodWithPets(this.goodWithPets)
                .status(this.status)
                .listingType(this.listingType)
                .createdAt(this.createdAt)
                .updatedAt(this.updatedAt);
    }

    // --- Getters ---

    public Long getId() {
        return id;
    }

    public long getShelterId() {
        return shelterId;
    }

    public String getName() {
        return name;
    }

    public Species getSpecies() {
        return species;
    }

    public String getBreed() {
        return breed;
    }

    public Sex getSex() {
        return sex;
    }

    public Integer getAgeMonths() {
        return ageMonths;
    }

    public Size getSize() {
        return size;
    }

    public String getDescription() {
        return description;
    }

    public String getMedicalNotes() {
        return medicalNotes;
    }

    public boolean isVaccinated() {
        return vaccinated;
    }

    public boolean isNeutered() {
        return neutered;
    }

    public Boolean getGoodWithKids() {
        return goodWithKids;
    }

    public Boolean getGoodWithPets() {
        return goodWithPets;
    }

    public PetStatus getStatus() {
        return status;
    }

    public ListingType getListingType() {
        return listingType;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    /**
     * Helper method matching UML diagram to check if the pet can still receive applications.
     */
    public boolean isAvailable() {
        return this.status == PetStatus.AVAILABLE;
    }

    /**
     * Fluent Builder for constructing immutable Pet instances.
     */
    public static final class Builder {
        private Long id;
        private long shelterId;
        private String name;
        private Species species;
        private String breed;
        private Sex sex = Sex.UNKNOWN;
        private Integer ageMonths;
        private Size size;
        private String description;
        private String medicalNotes;
        private boolean vaccinated;
        private boolean neutered;
        private Boolean goodWithKids;
        private Boolean goodWithPets;
        private PetStatus status = PetStatus.AVAILABLE;
        private ListingType listingType = ListingType.ADOPTION;
        private OffsetDateTime createdAt;
        private OffsetDateTime updatedAt;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder shelterId(long shelterId) {
            this.shelterId = shelterId;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder species(Species species) {
            this.species = species;
            return this;
        }

        public Builder breed(String breed) {
            this.breed = breed;
            return this;
        }

        public Builder sex(Sex sex) {
            this.sex = sex;
            return this;
        }

        public Builder ageMonths(Integer ageMonths) {
            this.ageMonths = ageMonths;
            return this;
        }

        public Builder size(Size size) {
            this.size = size;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder medicalNotes(String medicalNotes) {
            this.medicalNotes = medicalNotes;
            return this;
        }

        public Builder vaccinated(boolean vaccinated) {
            this.vaccinated = vaccinated;
            return this;
        }

        public Builder neutered(boolean neutered) {
            this.neutered = neutered;
            return this;
        }

        public Builder goodWithKids(Boolean goodWithKids) {
            this.goodWithKids = goodWithKids;
            return this;
        }

        public Builder goodWithPets(Boolean goodWithPets) {
            this.goodWithPets = goodWithPets;
            return this;
        }

        public Builder status(PetStatus status) {
            this.status = status;
            return this;
        }

        public Builder listingType(ListingType listingType) {
            this.listingType = listingType;
            return this;
        }

        public Builder createdAt(OffsetDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder updatedAt(OffsetDateTime updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public Pet build() {
            return new Pet(this);
        }
    }
}
