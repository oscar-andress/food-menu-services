package devos.food_menu.api;

import static devos.food_menu.testsupport.MenuSeed.LOCRO_ID;
import static devos.food_menu.testsupport.MenuSeed.UNKNOWN_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import devos.food_menu.testsupport.AbstractPostgresIT;
import devos.food_menu.testsupport.MenuSeed;

/** Pins the HTTP contract of the order endpoints that the frontend consumes. */
class OrderApiIT extends AbstractPostgresIT {

    private static final String BASE = "/api/v1/menus/orders";
    private static final String PENDING_ID = "dddddddd-0000-0000-0000-000000000001";
    private static final String COMPLETED_ID = "dddddddd-0000-0000-0000-000000000002";

    @BeforeEach
    void seed() {
        MenuSeed.insert(jdbc);
    }

    @Test
    void createsOrder() throws Exception {
        mockMvc.perform(createOrder(LOCRO_ID, 2))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderId").isNotEmpty())
                .andExpect(jsonPath("$.orderDate").isNotEmpty())
                .andExpect(jsonPath("$.orderDetails[0].orderDetailId").isNotEmpty())
                .andExpect(content().json("""
                        {"orderNumber":"1","orderTotal":10.08,"orderSubtotal":9.00,"orderTax":1.08,"status":"PENDING",
                         "orderDetails":[{"foodId":"%s","quantity":2,"price":4.50,"foodName":"Locro"}]}
                        """.formatted(LOCRO_ID)));

        assertThat(jdbc.queryForObject("""
                SELECT count(*) FROM tbl_order o JOIN tbl_order_detail d USING (order_id)
                WHERE o.order_total = 10.08 AND o.status = 'PENDING'
                  AND d.food_id = ?::uuid AND d.quantity = 2 AND d.price = 4.50
                """, Integer.class, LOCRO_ID)).isEqualTo(1);
    }

    @Test
    void ignoresTheAmountsSentByTheClient() throws Exception {
        mockMvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content("""
                {"orderTotal":0.01,"orderSubtotal":0.01,"orderTax":0,"orderDetails":[
                  {"foodId":"%s","quantity":2,"price":0.01}]}
                """.formatted(LOCRO_ID)))
                .andExpect(status().isCreated())
                .andExpect(content().json("""
                        {"orderTotal":10.08,"orderSubtotal":9.00,"orderTax":1.08}
                        """));

        assertThat(jdbc.queryForObject("SELECT price FROM tbl_order_detail", BigDecimal.class))
                .isEqualByComparingTo("4.50");
    }

    @Test
    void createOrderWithUnknownFood() throws Exception {
        mockMvc.perform(createOrder(UNKNOWN_ID, 1))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("UNKNOWN_FOOD"))
                .andExpect(jsonPath("$.message").value("Unknown foods: [" + UNKNOWN_ID + "]"));

        assertThat(countOrders()).isZero();
    }

    @Test
    void createOrderWithoutDetails() throws Exception {
        mockMvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content("""
                {"orderDetails":[]}
                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INVALID_ORDER"));

        assertThat(countOrders()).isZero();
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"orderDetails\":[{\"quantity\":1}]}", "{\"orderDetails\":[null]}", "not json"})
    void createOrderWithIncompleteBody(String body) throws Exception {
        mockMvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INVALID_REQUEST"));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void createOrderWithInvalidQuantity(int quantity) throws Exception {
        mockMvc.perform(createOrder(LOCRO_ID, quantity))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INVALID_ORDER"));

        assertThat(countOrders()).isZero();
    }

    @Test
    void returnsOrderWithDetails() throws Exception {
        insertOrder(PENDING_ID, "2026-03-10T12:00:00", "PENDING");

        mockMvc.perform(get(BASE + "/detail/" + PENDING_ID))
                .andExpect(status().isOk())
                .andExpect(content().json(orderJson(PENDING_ID, "1", "2026-03-10T12:00:00", "PENDING"),
                        JsonCompareMode.STRICT));
    }

    @Test
    void unknownOrder() throws Exception {
        mockMvc.perform(get(BASE + "/detail/" + UNKNOWN_ID))
                .andExpect(status().isNotFound())
                .andExpect(content().json("""
                        {"status":404,"message":"Order not found with id: %s",
                         "errorCode":"ORDER_NOT_FOUND","path":"/api/v1/menus/orders/detail/%s"}
                        """.formatted(UNKNOWN_ID, UNKNOWN_ID)));
    }

    @Test
    void listsAllOrdersInRangeOldestFirst() throws Exception {
        insertOrder(COMPLETED_ID, "2026-03-11T23:59:59", "COMPLETED");
        insertOrder(PENDING_ID, "2026-03-10T00:00:00", "PENDING");
        insertOrder("dddddddd-0000-0000-0000-000000000003", "2026-03-09T23:59:59", "PENDING");
        insertOrder("dddddddd-0000-0000-0000-000000000004", "2026-03-12T00:00:01", "PENDING");

        mockMvc.perform(get(BASE + "/10-03-2026/11-03-2026/0/10/ALL"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"content":[%s,%s],"page":0,"size":10,"totalElements":2,"totalPages":1}
                        """.formatted(orderJson(PENDING_ID, "2", "2026-03-10T00:00:00", "PENDING"),
                        orderJson(COMPLETED_ID, "1", "2026-03-11T23:59:59", "COMPLETED")), JsonCompareMode.STRICT));
    }

    @Test
    void filtersOrdersByOneStatus() throws Exception {
        insertPendingAndCompleted();

        mockMvc.perform(get(BASE + "/10-03-2026/11-03-2026/0/10/COMPLETED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].orderId").value(COMPLETED_ID));
    }

    @Test
    void filtersOrdersBySeveralStatuses() throws Exception {
        insertPendingAndCompleted();

        mockMvc.perform(get(BASE + "/10-03-2026/11-03-2026/0/10/PENDING,COMPLETED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void allCombinedWithAnotherStatusOnlyFiltersByTheOther() throws Exception {
        insertPendingAndCompleted();

        mockMvc.perform(get(BASE + "/10-03-2026/11-03-2026/0/10/ALL,PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].orderId").value(PENDING_ID));
    }

    @Test
    void paginatesOrders() throws Exception {
        insertPendingAndCompleted();

        mockMvc.perform(get(BASE + "/10-03-2026/11-03-2026/1/1/ALL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.content[0].orderId").value(COMPLETED_ID));
    }

    @Test
    void alsoAcceptsIsoDates() throws Exception {
        insertPendingAndCompleted();

        mockMvc.perform(get(BASE + "/2026-03-10/2026-03-11/0/10/ALL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/not-a-date/11-03-2026/0/10/ALL",
            "/10-03-2026/11-03-2026/-1/10/ALL",
            "/10-03-2026/11-03-2026/0/0/ALL",
            "/10-03-2026/11-03-2026/0/101/ALL",
            "/10-03-2026/11-03-2026/0/10/CANCELLED"})
    void invalidSearch(String path) throws Exception {
        mockMvc.perform(get(BASE + path))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INVALID_REQUEST"));
    }

    @Test
    void searchWithReversedDates() throws Exception {
        mockMvc.perform(get(BASE + "/11-03-2026/10-03-2026/0/10/ALL"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INVALID_DATE_RANGE"));
    }

    @Test
    void updatesOrderStatus() throws Exception {
        insertOrder(PENDING_ID, "2026-03-10T12:00:00", "PENDING");

        mockMvc.perform(updateStatus(PENDING_ID, "PREPARING"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"orderId":"%s","status":"PREPARING"}
                        """.formatted(PENDING_ID), JsonCompareMode.STRICT));

        assertThat(storedStatus(PENDING_ID)).isEqualTo("PREPARING");
        assertThat(jdbc.queryForObject("SELECT count(*) FROM tbl_order_detail", Integer.class)).isEqualTo(1);
    }

    @Test
    void updateStatusOfUnknownOrder() throws Exception {
        mockMvc.perform(updateStatus(UNKNOWN_ID, "PREPARING"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("ORDER_NOT_FOUND"));
    }

    @Test
    void rejectsAllAsAnOrderStatus() throws Exception {
        insertOrder(PENDING_ID, "2026-03-10T12:00:00", "PENDING");

        mockMvc.perform(updateStatus(PENDING_ID, "ALL")).andExpect(status().isBadRequest());

        assertThat(storedStatus(PENDING_ID)).isEqualTo("PENDING");
    }

    @Test
    void updateStatusWithoutStatus() throws Exception {
        mockMvc.perform(put(BASE + "/status").contentType(MediaType.APPLICATION_JSON).content("""
                {"orderId":"%s"}
                """.formatted(PENDING_ID)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INVALID_REQUEST"));
    }

    private void insertPendingAndCompleted() {
        insertOrder(PENDING_ID, "2026-03-10T12:00:00", "PENDING");
        insertOrder(COMPLETED_ID, "2026-03-11T12:00:00", "COMPLETED");
    }

    private void insertOrder(String orderId, String date, String status) {
        jdbc.update("""
                INSERT INTO tbl_order (order_id, order_date, order_total, order_subtotal, order_tax, status)
                VALUES (?::uuid, ?::timestamp, 10.08, 9.00, 1.08, ?)
                """, orderId, date, status);
        jdbc.update("""
                INSERT INTO tbl_order_detail (order_detail_id, order_id, food_id, quantity, price)
                VALUES (?::uuid, ?::uuid, ?::uuid, 2, 4.50)
                """, detailIdOf(orderId), orderId, LOCRO_ID);
    }

    private static String orderJson(String orderId, String number, String date, String status) {
        return """
                {"orderId":"%s","orderNumber":"%s","orderDate":"%s","orderTotal":10.08,"orderSubtotal":9.00,
                 "orderTax":1.08,"status":"%s","orderDetails":[
                   {"orderDetailId":"%s","orderId":"%s","foodId":"%s","quantity":2,"price":4.50,"foodName":"Locro"}]}
                """.formatted(orderId, number, date, status, detailIdOf(orderId), orderId, LOCRO_ID);
    }

    private static String detailIdOf(String orderId) {
        return orderId.replace("dddddddd", "eeeeeeee");
    }

    private Integer countOrders() {
        return jdbc.queryForObject("SELECT count(*) FROM tbl_order", Integer.class);
    }

    private String storedStatus(String orderId) {
        return jdbc.queryForObject("SELECT status FROM tbl_order WHERE order_id = ?::uuid", String.class, orderId);
    }

    /** Same body the frontend sends, including the extra fields the backend ignores. */
    private static MockHttpServletRequestBuilder createOrder(String foodId, int quantity) {
        return post(BASE).contentType(MediaType.APPLICATION_JSON).content("""
                {"orderTotal":10.08,"orderSubtotal":9.00,"orderTax":1.08,"orderDetails":[
                  {"foodId":"%s","quantity":%d,"price":4.50,"name":"Locro","description":"Papa","imageUrl":"x"}]}
                """.formatted(foodId, quantity));
    }

    private static MockHttpServletRequestBuilder updateStatus(String orderId, String status) {
        return put(BASE + "/status").contentType(MediaType.APPLICATION_JSON).content("""
                {"orderId":"%s","orderStatus":"%s"}
                """.formatted(orderId, status));
    }
}
