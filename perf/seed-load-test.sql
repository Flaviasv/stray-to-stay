-- Extra data for the search load test: 20 shelters and 5,000 available pets.
-- Only for a local test database, never for a real one:
--   docker exec -i straytostay-db psql -U straytostay < perf/seed-load-test.sql
-- The shelter accounts cannot log in (their password hash is not a real hash).

SELECT setseed(0.42);

INSERT INTO users (email, password_hash, full_name, role, city, province)
SELECT 'loadtest' || g || '@example.com', 'not-a-hash', 'Load Test Staff ' || g, 'SHELTER_STAFF',
       (ARRAY['Ottawa', 'Toronto', 'Kingston', 'Gatineau', 'Hamilton'])[1 + g % 5], 'ON'
FROM generate_series(1, 20) g;

INSERT INTO shelters (owner_user_id, name, city, province)
SELECT u.id, 'Load Test Shelter ' || u.id, u.city, u.province
FROM users u
WHERE u.email LIKE 'loadtest%@example.com';

WITH words AS (
    SELECT ARRAY['Bella', 'Charlie', 'Milo', 'Daisy', 'Rocky', 'Coco', 'Teddy', 'Ruby', 'Oscar', 'Rosie',
                 'Leo', 'Maple', 'Pepper', 'Ziggy', 'Hazel', 'Duke', 'Willow', 'Toby', 'Nala', 'Bruno'] AS names,
           ARRAY['Labrador Retriever', 'German Shepherd', 'Beagle', 'Husky', 'Poodle Mix', 'Boxer',
                 'Domestic Shorthair', 'Maine Coon', 'Siamese', 'Tabby', 'Holland Lop', 'Budgie'] AS breeds,
           ARRAY['Friendly and calm, loves long walks and quiet evenings at home.',
                 'Playful and full of energy, needs a yard and an active family.',
                 'Shy at first but very sweet once settled, does well with older kids.',
                 'Gets along with other pets and enjoys car rides and treats.',
                 'Senior pet looking for a calm home, house trained and gentle.',
                 'Curious and smart, already knows sit, stay and come.'] AS texts
)
INSERT INTO pets (shelter_id, name, species, breed, sex, age_months, size, description,
                  vaccinated, neutered, status, listing_type, created_at)
SELECT s.id,
       w.names[1 + floor(random() * 20)::int],
       CASE WHEN b <= 6 THEN 'DOG' WHEN b <= 10 THEN 'CAT' WHEN b = 11 THEN 'RABBIT' ELSE 'BIRD' END,
       w.breeds[b],
       (ARRAY['MALE', 'FEMALE'])[1 + floor(random() * 2)::int],
       1 + floor(random() * 150)::int,
       (ARRAY['SMALL', 'MEDIUM', 'LARGE'])[1 + floor(random() * 3)::int],
       w.texts[1 + floor(random() * 6)::int] || ' ' || w.texts[1 + floor(random() * 6)::int],
       random() < 0.7, random() < 0.6, 'AVAILABLE',
       (ARRAY['ADOPTION', 'FOSTER', 'BOTH'])[1 + floor(random() * 3)::int],
       NOW() - (g || ' minutes')::interval
FROM (SELECT g, 1 + floor(random() * 12)::int AS b FROM generate_series(1, 5000) g) pick
CROSS JOIN words w
JOIN LATERAL (SELECT id FROM shelters WHERE name LIKE 'Load Test Shelter %'
              ORDER BY id OFFSET (g % 20) LIMIT 1) s ON TRUE;

ANALYZE;
