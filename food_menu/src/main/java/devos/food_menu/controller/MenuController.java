package devos.food_menu.controller;

import devos.food_menu.dto.response.MenuResponseDTO;
import devos.food_menu.service.MenuService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/menus")
@RequiredArgsConstructor
@CrossOrigin
public class MenuController {

    private final MenuService menuService;

    @GetMapping("/{menuId}")
    public ResponseEntity<MenuResponseDTO> getMenu(@PathVariable UUID menuId) {
        MenuResponseDTO response = menuService.getMenuWithFoodTypes(menuId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
