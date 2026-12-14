package devos.food_menu.testsupport;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Starts the whole application against a real PostgreSQL migrated by Flyway.
 * The container is a JVM-wide singleton shared by every *IT; Ryuk removes it at the end.
 */
@SpringBootTest
@AutoConfigureMockMvc
public abstract class AbstractPostgresIT {

    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:16-alpine");

    static {
        POSTGRES.start();
    }

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected JdbcTemplate jdbc;

    @BeforeEach
    void cleanDatabase() {
        jdbc.execute("""
                TRUNCATE tbl_order_detail, tbl_order, tbl_food_ingredient, tbl_food,
                         tbl_ingredient, tbl_menu_food_type, tbl_food_type, tbl_menu
                """);
        jdbc.execute("ALTER SEQUENCE order_number_seq RESTART WITH 1");
    }
}
