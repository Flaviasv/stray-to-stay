package com.group7.straytostay.dao;

import com.group7.straytostay.model.PetSearchCriteria;
import com.group7.straytostay.model.Species;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class PetDaoImplTest {

    @Test
    void noFiltersOnlyLimitsToAvailablePets() {
        PetDaoImpl.Filter f = PetDaoImpl.buildFilter(new PetSearchCriteria());
        assertEquals("WHERE p.status = ?", f.where);
        assertEquals(List.of("AVAILABLE"), f.values);
    }

    @Test
    void keywordIsGroupedSoItCombinesWithOtherFilters() {
        PetSearchCriteria c = new PetSearchCriteria();
        c.setKeyword("lab");
        c.setSpecies(Species.DOG);
        PetDaoImpl.Filter f = PetDaoImpl.buildFilter(c);
        assertEquals("WHERE p.status = ? AND (p.name ILIKE ? OR p.breed ILIKE ? OR p.description ILIKE ?)"
                + " AND p.species = ?", f.where);
        assertEquals(List.of("AVAILABLE", "%lab%", "%lab%", "%lab%", "DOG"), f.values);
    }

    @Test
    void keywordIsNeverPartOfTheSql() {
        PetSearchCriteria c = new PetSearchCriteria();
        c.setKeyword("'; DROP TABLE pets; --");
        assertFalse(PetDaoImpl.buildFilter(c).where.contains("DROP"));
    }

    @Test
    void likeWildcardsAreEscaped() {
        assertEquals("100\\%", PetDaoImpl.escapeLike("100%"));
        assertEquals("a\\_b", PetDaoImpl.escapeLike("a_b"));
        assertEquals("a\\\\b", PetDaoImpl.escapeLike("a\\b"));
    }

    @Test
    void breedWildcardsAreEscapedToo() {
        PetSearchCriteria c = new PetSearchCriteria();
        c.setBreed("lab_%");
        assertEquals(List.of("AVAILABLE", "%lab\\_\\%%"), PetDaoImpl.buildFilter(c).values);
    }
}
