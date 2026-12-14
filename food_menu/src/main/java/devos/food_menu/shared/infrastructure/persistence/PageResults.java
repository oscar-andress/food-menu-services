package devos.food_menu.shared.infrastructure.persistence;

import org.springframework.data.domain.Page;

import devos.food_menu.shared.application.PageResult;

public final class PageResults {

    private PageResults() {
    }

    public static <T> PageResult<T> from(Page<T> page) {
        return new PageResult<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }
}
