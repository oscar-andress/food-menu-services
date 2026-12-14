package devos.food_menu.menu.infrastructure.adapter.in.web;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import devos.food_menu.menu.application.port.in.FoodUseCases;
import devos.food_menu.menu.application.port.in.MenuUseCases;
import devos.food_menu.menu.domain.model.Food;
import devos.food_menu.menu.infrastructure.adapter.in.web.dto.request.CreateFoodRequestDTO;
import devos.food_menu.menu.infrastructure.adapter.in.web.dto.response.CreateFoodResponseDTO;
import devos.food_menu.menu.infrastructure.adapter.in.web.dto.response.FoodResponseDTO;
import devos.food_menu.menu.infrastructure.adapter.in.web.dto.response.MenuResponseDTO;
import devos.food_menu.menu.infrastructure.adapter.in.web.mapper.FoodWebMapper;
import devos.food_menu.menu.infrastructure.adapter.in.web.mapper.MenuWebMapper;
import devos.food_menu.shared.infrastructure.web.PageResponseDTO;
import devos.food_menu.shared.infrastructure.web.Pagination;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/menus")
@RequiredArgsConstructor
@CrossOrigin
public class MenuController {

    private final MenuUseCases menuUseCases;
    private final FoodUseCases foodUseCases;

    @GetMapping("/{menuId}")
    public MenuResponseDTO getMenu(@PathVariable UUID menuId) {
        return MenuWebMapper.toResponse(menuUseCases.getMenu(menuId));
    }

    @GetMapping("/foods/{foodTypeId}/{pageNumber}/{pageSize}")
    public PageResponseDTO<FoodResponseDTO> getFoods(
            @PathVariable UUID foodTypeId,
            @PathVariable @Min(0) int pageNumber,
            @PathVariable @Min(1) @Max(Pagination.MAX_PAGE_SIZE) int pageSize) {
        return PageResponseDTO.from(foodUseCases.listFoods(foodTypeId, pageNumber, pageSize),
                FoodWebMapper::toResponse);
    }

    @PostMapping("/food")
    @ResponseStatus(HttpStatus.CREATED)
    public CreateFoodResponseDTO createFood(@RequestBody @Valid CreateFoodRequestDTO request) {
        Food created = foodUseCases.createFood(FoodWebMapper.toCommand(request));
        return FoodWebMapper.toCreatedResponse(created);
    }
}
