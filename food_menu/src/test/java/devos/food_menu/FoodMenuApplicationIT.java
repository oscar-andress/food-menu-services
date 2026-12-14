package devos.food_menu;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import devos.food_menu.testsupport.AbstractPostgresIT;

class FoodMenuApplicationIT extends AbstractPostgresIT {

    @Test
    void startsAgainstTheSchemaCreatedByFlyway() {
        Integer appliedMigrations = jdbc.queryForObject(
                "SELECT count(*) FROM flyway_schema_history WHERE success", Integer.class);

        assertThat(appliedMigrations).isPositive();
    }
}
