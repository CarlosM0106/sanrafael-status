package dev.carmej.sanrafael.adapter.ui.spring.controller;

import dev.carmej.sanrafael.core.entity.Product;
import dev.carmej.sanrafael.core.service.StatusService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class StatusController {

    private final StatusService statusService;

    public StatusController(StatusService statusService) {
        this.statusService = statusService;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/status";
    }

    // HU-01 + HU-13 + HU-15: portal público con todos los productos y estado global
    @GetMapping("/status")
    public String index(HttpSession session, Model model) {
        model.addAttribute("products", statusService.findAllProducts());
        model.addAttribute("globalCondition", statusService.calculateGlobalCondition());
        model.addAttribute("isAdmin", isAdminSession(session));
        return "index";
    }

    // HU-02: detalle de un producto con historial de reportes
    @GetMapping("/products/{name}")
    public String productDetail(@PathVariable String name, HttpSession session, Model model) {
        Product product = statusService.findProductByName(name);
        if (product == null) return "redirect:/status";
        model.addAttribute("product", product);
        model.addAttribute("isAdmin", isAdminSession(session));
        return "product";
    }

    // HU-03: historial global cronológico de todos los reportes
    @GetMapping("/history")
    public String history(HttpSession session, Model model) {
        model.addAttribute("entries", statusService.getAllReportsOrderedByDate());
        model.addAttribute("isAdmin", isAdminSession(session));
        return "history";
    }

    // Verdadero solo si la sesión pertenece a un admin del arranque actual
    private boolean isAdminSession(HttpSession session) {
        if (session.getAttribute("admin") == null) return false;
        return ServerInstance.STARTUP_ID.equals(session.getAttribute("startupId"));
    }
}
