package devos.food_menu.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import devos.food_menu.testsupport.AbstractPostgresIT;
import devos.food_menu.testsupport.MenuSeed;
import jakarta.persistence.EntityManagerFactory;

/** The number of SQL queries of a listing must not grow with the number of rows (N+1). */
class QueryCountIT extends AbstractPostgresIT {

    private static final int ROWS = 8;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    private Statistics statistics;

    @BeforeEach
    void seed() {
        MenuSeed.insert(jdbc);
        statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.setStatisticsEnabled(true);
    }

    @AfterEach
    void disableStatistics() {
        statistics.setStatisticsEnabled(false);
    }

    @Test
    void listingOrders() throws Exception {
        jdbc.update("""
                INSERT INTO tbl_food (food_name, food_type_id, food_price)
                SELECT 'Plato ' || n, ?::uuid, n FROM generate_series(1, ?) n
                """, MenuSeed.SOUPS_ID, ROWS);
        jdbc.update("""
                WITH foods AS (SELECT food_id FROM tbl_food WHERE food_name LIKE 'Plato %'),
                     orders AS (INSERT INTO tbl_order (order_date, order_total, order_subtotal, order_tax, status)
                                SELECT '2026-03-10', 1, 1, 0, 'PENDING' FROM foods RETURNING order_id)
                INSERT INTO tbl_order_detail (order_id, food_id, quantity, price)
                SELECT o.order_id, f.food_id, 1, 1 FROM orders o CROSS JOIN foods f
                """);
        statistics.clear();

        mockMvc.perform(get("/api/v1/menus/orders/10-03-2026/10-03-2026/0/50/ALL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(ROWS));

        // orders, their lines, their foods and the ingredients of those foods
        assertThat(statistics.getPrepareStatementCount()).isLessThanOrEqualTo(4);
    }

    @Test
    void listingFoods() throws Exception {
        jdbc.update("""
                WITH foods AS (INSERT INTO tbl_food (food_name, food_type_id, food_price)
                               SELECT 'Plato ' || n, ?::uuid, n FROM generate_series(1, ?) n RETURNING food_id)
                INSERT INTO tbl_food_ingredient SELECT food_id, ?::uuid FROM foods
                """, MenuSeed.SOUPS_ID, ROWS, MenuSeed.POTATO_ID);
        statistics.clear();

        mockMvc.perform(get("/api/v1/menus/foods/" + MenuSeed.SOUPS_ID + "/0/50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(ROWS + 2));

        // foods and their ingredients
        assertThat(statistics.getPrepareStatementCount()).isLessThanOrEqualTo(2);
    }
}
