package devos.food_menu.controller;

import devos.food_menu.dto.request.CreateFoodRequestDTO;
import devos.food_menu.dto.response.CreateFoodResposeDTO;
import devos.food_menu.dto.response.FoodResponseDTO;
import devos.food_menu.dto.response.MenuResponseDTO;
import devos.food_menu.dto.response.PageResponseDTO;
import devos.food_menu.service.FoodService;
import devos.food_menu.service.MenuService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/api/v1/menus")
@RequiredArgsConstructor
@CrossOrigin
public class MenuController {

    private final MenuService menuService;
    private final FoodService foodService;

    @GetMapping("/{menuId}")
    public ResponseEntity<MenuResponseDTO> getMenu(@PathVariable UUID menuId) {
        MenuResponseDTO response = menuService.getMenuWithFoodTypes(menuId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/foods/{foodTypeId}/{pageNumber}/{pageSize}")
    public ResponseEntity<PageResponseDTO<FoodResponseDTO>> getFoods(
            @PathVariable UUID foodTypeId,
            @PathVariable int pageNumber,
            @PathVariable int pageSize) {
        // return new ResponseEntity<>(foodService.getFoods(foodTypeId, pageNumber, pageSize), HttpStatus.OK);
        return ResponseEntity.status(HttpStatus.OK).body(foodService.getFoods(foodTypeId, pageNumber, pageSize));
    }

    @PostMapping("/food")
    public ResponseEntity<CreateFoodResposeDTO> createFood(@RequestBody @Valid CreateFoodRequestDTO request) {
        return new ResponseEntity<>(foodService.createFood(request), HttpStatus.CREATED);
    }
    
}
