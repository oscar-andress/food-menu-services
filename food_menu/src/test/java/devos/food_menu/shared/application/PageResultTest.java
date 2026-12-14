package devos.food_menu.shared.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

class PageResultTest {

    @Test
    void mapsTheContentAndKeepsThePagination() {
        PageResult<Integer> page = new PageResult<>(List.of(1, 2), 3, 2, 8, 4);

        assertThat(page.map(number -> "n" + number))
                .isEqualTo(new PageResult<>(List.of("n1", "n2"), 3, 2, 8, 4));
    }
}
