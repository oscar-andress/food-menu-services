package devos.food_menu.shared.infrastructure.web;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void doesNotRevealTheCauseOfAnUnexpectedError() {
        ResponseEntity<ErrorResponse> response = handler.handleUnexpected(
                new IllegalStateException("relation tbl_secret does not exist"),
                new MockHttpServletRequest("GET", "/api/v1/menus"));

        assertThat(response.getStatusCode().value()).isEqualTo(500);
        assertThat(response.getBody().message()).isEqualTo("An unexpected error occurred");
        assertThat(response.getBody().errorCode()).isEqualTo("INTERNAL_ERROR");
        assertThat(response.getBody().path()).isEqualTo("/api/v1/menus");
    }
}
