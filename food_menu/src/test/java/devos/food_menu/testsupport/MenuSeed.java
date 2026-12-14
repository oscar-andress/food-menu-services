package devos.food_menu.testsupport;

import org.springframework.jdbc.core.JdbcTemplate;

/** Known menu data inserted with plain SQL, so the tests do not depend on production classes. */
public final class MenuSeed {

    public static final String MENU_ID = "550e8400-e29b-41d4-a716-446655440000";
    public static final String SOUPS_ID = "aaaaaaaa-0000-0000-0000-000000000001";
    public static final String LOCRO_ID = "bbbbbbbb-0000-0000-0000-000000000001";
    public static final String WATER_ID = "bbbbbbbb-0000-0000-0000-000000000002";
    public static final String POTATO_ID = "cccccccc-0000-0000-0000-000000000001";
    public static final String UNKNOWN_ID = "ffffffff-0000-0000-0000-00000000000f";

    private MenuSeed() {
    }

    public static void insert(JdbcTemplate jdbc) {
        jdbc.update("INSERT INTO tbl_menu VALUES (?::uuid, 'Carta', 'Comida casera', '2026-01-02T10:30:00')", MENU_ID);
        jdbc.update("INSERT INTO tbl_food_type VALUES (?::uuid, 'Sopas', true)", SOUPS_ID);
        jdbc.update("INSERT INTO tbl_menu_food_type VALUES (?::uuid, ?::uuid)", MENU_ID, SOUPS_ID);
        insertFood(jdbc, LOCRO_ID, "Locro", "4.50", true);
        insertFood(jdbc, WATER_ID, "Agua", "1.25", false);
        jdbc.update("INSERT INTO tbl_ingredient VALUES (?::uuid, 'Papa', 0.30)", POTATO_ID);
        jdbc.update("INSERT INTO tbl_food_ingredient VALUES (?::uuid, ?::uuid)", LOCRO_ID, POTATO_ID);
    }

    private static void insertFood(JdbcTemplate jdbc, String id, String name, String price, boolean active) {
        jdbc.update("""
                INSERT INTO tbl_food (food_id, food_name, food_type_id, food_price, active)
                VALUES (?::uuid, ?, ?::uuid, ?::numeric, ?)
                """, id, name, SOUPS_ID, price, active);
    }
}
