package com.example.apiinventario.common.infrastructure;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class SchemaBootstrapRunner implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;

    public SchemaBootstrapRunner(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS horse_ownership (
                id BIGSERIAL PRIMARY KEY,
                horse_id BIGINT NOT NULL UNIQUE REFERENCES horse(id) ON DELETE CASCADE,
                owner_user_id BIGINT NOT NULL REFERENCES access_user(id),
                acquired_from_user_id BIGINT REFERENCES access_user(id),
                acquired_type VARCHAR(20) NOT NULL CHECK (acquired_type IN ('CREACION', 'COMPRA')),
                acquired_price NUMERIC(12,2),
                acquired_at TIMESTAMPTZ NOT NULL
            )
            """);

        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS race (
                id BIGSERIAL PRIMARY KEY,
                name VARCHAR(140) NOT NULL,
                description VARCHAR(500) NOT NULL,
                distance_type VARCHAR(20) NOT NULL CHECK (distance_type IN ('CORTAS', 'MILLAS', 'MEDIAS', 'LARGAS')),
                track_type VARCHAR(20) NOT NULL CHECK (track_type IN ('CESPED', 'TIERRA')),
                max_participants INTEGER NOT NULL CHECK (max_participants BETWEEN 2 AND 40),
                status VARCHAR(20) NOT NULL CHECK (status IN ('OPEN', 'CLOSED', 'FINISHED')),
                prize_first NUMERIC(12,2) NOT NULL CHECK (prize_first >= 0),
                prize_second NUMERIC(12,2) NOT NULL CHECK (prize_second >= 0),
                prize_third NUMERIC(12,2) NOT NULL CHECK (prize_third >= 0),
                visible_in_marketplace BOOLEAN NOT NULL DEFAULT TRUE,
                created_by_user_id BIGINT NOT NULL REFERENCES access_user(id),
                created_at TIMESTAMPTZ NOT NULL
            )
            """);
        jdbcTemplate.execute("ALTER TABLE race ADD COLUMN IF NOT EXISTS visible_in_marketplace BOOLEAN NOT NULL DEFAULT TRUE");

        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS race_registration (
                id BIGSERIAL PRIMARY KEY,
                race_id BIGINT NOT NULL REFERENCES race(id) ON DELETE CASCADE,
                horse_id BIGINT NOT NULL REFERENCES horse(id),
                owner_user_id BIGINT NOT NULL REFERENCES access_user(id),
                registered_at TIMESTAMPTZ NOT NULL,
                UNIQUE (race_id, horse_id)
            )
            """);

        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS race_result (
                id BIGSERIAL PRIMARY KEY,
                race_id BIGINT NOT NULL UNIQUE REFERENCES race(id) ON DELETE CASCADE,
                first_horse_id BIGINT NOT NULL REFERENCES horse(id),
                second_horse_id BIGINT REFERENCES horse(id),
                third_horse_id BIGINT REFERENCES horse(id),
                awarded_first NUMERIC(12,2) NOT NULL CHECK (awarded_first >= 0),
                awarded_second NUMERIC(12,2) NOT NULL CHECK (awarded_second >= 0),
                awarded_third NUMERIC(12,2) NOT NULL CHECK (awarded_third >= 0),
                recorded_by_user_id BIGINT NOT NULL REFERENCES access_user(id),
                recorded_at TIMESTAMPTZ NOT NULL
            )
            """);

        jdbcTemplate.execute("CREATE INDEX IF NOT EXISTS idx_horse_ownership_owner ON horse_ownership(owner_user_id)");
        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS horse_registry_movement (
                id BIGSERIAL PRIMARY KEY,
                horse_id BIGINT NOT NULL REFERENCES horse(id) ON DELETE CASCADE,
                movement_type VARCHAR(20) NOT NULL CHECK (movement_type IN ('ENTRADA', 'SALIDA')),
                quantity INTEGER NOT NULL CHECK (quantity >= 1),
                reason VARCHAR(220) NOT NULL,
                performed_by_user_id BIGINT NOT NULL REFERENCES access_user(id),
                movement_date TIMESTAMPTZ NOT NULL
            )
            """);
        jdbcTemplate.execute("CREATE INDEX IF NOT EXISTS idx_horse_registry_date ON horse_registry_movement(movement_date DESC)");
        jdbcTemplate.execute("CREATE INDEX IF NOT EXISTS idx_race_status ON race(status)");
        jdbcTemplate.execute("CREATE INDEX IF NOT EXISTS idx_race_registration_race ON race_registration(race_id)");
        jdbcTemplate.execute("CREATE INDEX IF NOT EXISTS idx_race_registration_owner ON race_registration(owner_user_id)");

        jdbcTemplate.execute("""
            INSERT INTO horse_ownership (horse_id, owner_user_id, acquired_from_user_id, acquired_type, acquired_price, acquired_at)
            SELECT h.id, h.created_by_user_id, NULL, 'CREACION', h.unit_price, h.created_at
            FROM horse h
            LEFT JOIN horse_ownership ho ON ho.horse_id = h.id
            WHERE ho.id IS NULL
            """);
    }
}
