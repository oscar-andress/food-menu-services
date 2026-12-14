package devos.food_menu.api;

import static devos.food_menu.testsupport.MenuSeed.LOCRO_ID;
import static devos.food_menu.testsupport.MenuSeed.MENU_ID;
import static devos.food_menu.testsupport.MenuSeed.POTATO_ID;
import static devos.food_menu.testsupport.MenuSeed.SOUPS_ID;
import static devos.food_menu.testsupport.MenuSeed.UNKNOWN_ID;
import static devos.food_menu.testsupport.MenuSeed.WATER_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import devos.food_menu.testsupport.AbstractPostgresIT;
import devos.food_menu.testsupport.MenuSeed;

/** Pins the HTTP contract of the menu endpoints that the frontend consumes. */
class MenuApiIT extends AbstractPostgresIT {

    private static final String BASE = "/api/v1/menus";

    @BeforeEach
    void seed() {
        MenuSeed.insert(jdbc);
    }

    @Test
    void returnsMenuWithItsFoodTypes() throws Exception {
        mockMvc.perform(get(BASE + "/" + MENU_ID))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"menuId":"%s","menuTitle":"Carta","menuDescription":"Comida casera",
                         "menuCreatedAt":"2026-01-02T10:30:00",
                         "foodTypes":[{"foodTypeId":"%s","foodTypeName":"Sopas"}]}
                        """.formatted(MENU_ID, SOUPS_ID), JsonCompareMode.STRICT));
    }

    @Test
    void unknownMenu() throws Exception {
        mockMvc.perform(get(BASE + "/" + UNKNOWN_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(content().json("""
                        {"status":404,"message":"Menu not found with id: %s",
                         "errorCode":"MENU_NOT_FOUND","path":"/api/v1/menus/%s"}
                        """.formatted(UNKNOWN_ID, UNKNOWN_ID)));
    }

    @Test
    void malformedMenuId() throws Exception {
        mockMvc.perform(get(BASE + "/not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INVALID_REQUEST"));
    }

    @Test
    void listsFoodsOfATypeIncludingInactiveOnes() throws Exception {
        mockMvc.perform(get(BASE + "/foods/" + SOUPS_ID + "/0/6"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"content":[
                           {"foodId":"%s","foodName":"Locro","foodPrice":4.50,"ingredients":[
                              {"foodId":"%s","ingredientId":"%s","ingredientName":"Papa","ingredientWeightKg":0.30}]},
                           {"foodId":"%s","foodName":"Agua","foodPrice":1.25,"ingredients":[]}],
                         "page":0,"size":6,"totalElements":2,"totalPages":1}
                        """.formatted(LOCRO_ID, LOCRO_ID, POTATO_ID, WATER_ID), JsonCompareMode.STRICT));
    }

    @Test
    void paginatesFoods() throws Exception {
        mockMvc.perform(get(BASE + "/foods/" + SOUPS_ID + "/1/1"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"content":[{"foodId":"%s","foodName":"Agua","foodPrice":1.25,"ingredients":[]}],
                         "page":1,"size":1,"totalElements":2,"totalPages":2}
                        """.formatted(WATER_ID), JsonCompareMode.STRICT));
    }

    @Test
    void unknownFoodTypeHasNoFoods() throws Exception {
        mockMvc.perform(get(BASE + "/foods/" + UNKNOWN_ID + "/0/6"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"content":[],"page":0,"size":6,"totalElements":0,"totalPages":0}
                        """, JsonCompareMode.STRICT));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/0/0", "/-1/6", "/0/101", "/x/6"})
    void invalidPagination(String pagination) throws Exception {
        mockMvc.perform(get(BASE + "/foods/" + SOUPS_ID + pagination))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INVALID_REQUEST"));
    }

    @Test
    void unknownRoute() throws Exception {
        mockMvc.perform(get("/api/v1/nothing-here"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createsFood() throws Exception {
        mockMvc.perform(createFood("Caldo", "\"3.75\"", SOUPS_ID, POTATO_ID))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.foodId").isNotEmpty())
                .andExpect(content().json("""
                        {"foodName":"Caldo","foodPrice":3.75,"foodTypeId":"%s","active":true,
                         "ingredients":[{"ingredientId":"%s","ingredientName":"Papa","ingredientWeightKg":0.30}]}
                        """.formatted(SOUPS_ID, POTATO_ID)));

        Integer stored = jdbc.queryForObject("""
                SELECT count(*) FROM tbl_food f JOIN tbl_food_ingredient fi USING (food_id)
                WHERE f.food_name = 'Caldo' AND f.food_price = 3.75 AND f.active
                """, Integer.class);
        assertThat(stored).isEqualTo(1);
    }

    @Test
    void createFoodWithUnknownIngredient() throws Exception {
        mockMvc.perform(createFood("Caldo", "3.75", SOUPS_ID, UNKNOWN_ID))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("UNKNOWN_REFERENCE"))
                .andExpect(jsonPath("$.message").value("Unknown ingredients: [" + UNKNOWN_ID + "]"));

        assertThat(countFoods()).isEqualTo(2);
    }

    @Test
    void createFoodWithUnknownFoodType() throws Exception {
        mockMvc.perform(createFood("Caldo", "3.75", UNKNOWN_ID, POTATO_ID))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("UNKNOWN_REFERENCE"));
    }

    @Test
    void createFoodWithInvalidBody() throws Exception {
        mockMvc.perform(createFood(" ", "0", SOUPS_ID, POTATO_ID))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.message").value("foodName: The food name cannot be empty or blank; "
                        + "foodPrice: The food price must be greater than zero"));

        assertThat(countFoods()).isEqualTo(2);
    }

    private Integer countFoods() {
        return jdbc.queryForObject("SELECT count(*) FROM tbl_food", Integer.class);
    }

    private static MockHttpServletRequestBuilder createFood(
            String name, String jsonPrice, String foodTypeId, String ingredientId) {
        return post(BASE + "/food").contentType(MediaType.APPLICATION_JSON).content("""
                {"foodName":"%s","foodPrice":%s,"foodTypeId":"%s","active":true,"ingredientIds":["%s"]}
                """.formatted(name, jsonPrice, foodTypeId, ingredientId));
    }
}
