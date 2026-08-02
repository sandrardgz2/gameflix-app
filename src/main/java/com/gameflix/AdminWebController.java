package com.gameflix;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * The admin page and its form handlers.
 *
 * Every path starts with /admin, so the existing rule in SecurityConfig
 * (/admin/** requires ADMIN) protects these without any checks in this class.
 * The form handlers sit under /admin/web/ to keep them clear of the JSON API
 * in AdminGameController.
 */
@Controller
public class AdminWebController {

    private final GameService gameService;

    public AdminWebController(GameService gameService) {
        this.gameService = gameService;
    }

    /**
     * @param edit optional id of the game being edited; when present the form is
     *             pre-filled and switches from "add" mode to "update" mode.
     */
    @GetMapping("/admin")
    public String adminPage(@RequestParam(required = false) Long edit, Model model) {
        model.addAttribute("games", gameService.findAll(null, null));
        model.addAttribute("editing",
                edit == null ? null : gameService.findById(edit).orElse(null));
        return "admin";
    }

    @PostMapping("/admin/web/games")
    public String create(@RequestParam String title,
                         @RequestParam String genre,
                         @RequestParam(required = false) String description) {

        if (title.isBlank() || genre.isBlank()) {
            return "redirect:/admin?error";
        }
        gameService.create(title, genre, description);
        return "redirect:/admin?added";
    }

    @PostMapping("/admin/web/games/{id}/update")
    public String update(@PathVariable Long id,
                         @RequestParam String title,
                         @RequestParam String genre,
                         @RequestParam(required = false) String description) {

        if (title.isBlank() || genre.isBlank()) {
            return "redirect:/admin?error";
        }
        gameService.update(id, title, genre, description);
        return "redirect:/admin?updated";
    }

    /**
     * Deletion uses POST rather than a link because a GET should never change data
     * (browsers and crawlers pre-fetch links).
     */
    @PostMapping("/admin/web/games/{id}/delete")
    public String delete(@PathVariable Long id) {
        gameService.delete(id);
        return "redirect:/admin?deleted";
    }
}
