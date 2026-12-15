package com.carddemo.menu;

import com.carddemo.security.CurrentUser;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** CM00 / COMEN01C (main menu) and CA00 / COADM01C (admin menu). */
@RestController
@RequestMapping("/api/menu")
public class MenuController {

    public record SelectionRequest(String option) {
    }

    private final MenuService menuService;

    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    @GetMapping("/main")
    public List<MenuOption> mainMenu() {
        return menuService.mainMenu();
    }

    @PostMapping("/main/select")
    public MenuOption selectMain(@RequestBody SelectionRequest request, @AuthenticationPrincipal CurrentUser user) {
        return menuService.selectMain(request.option(), user);
    }

    @GetMapping("/admin")
    public List<MenuOption> adminMenu() {
        return menuService.adminMenu();
    }

    @PostMapping("/admin/select")
    public MenuOption selectAdmin(@RequestBody SelectionRequest request) {
        return menuService.selectAdmin(request.option());
    }
}
