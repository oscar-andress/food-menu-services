package devos.food_menu.shared.infrastructure.web;

import java.util.List;
import java.util.function.Function;

import devos.food_menu.shared.application.PageResult;

public record PageResponseDTO<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages) {

    public static <S, T> PageResponseDTO<T> from(PageResult<S> result, Function<? super S, ? extends T> mapper) {
        PageResult<T> mapped = result.map(mapper);
        return new PageResponseDTO<>(mapped.content(), mapped.page(), mapped.size(),
                mapped.totalElements(), mapped.totalPages());
    }
}
