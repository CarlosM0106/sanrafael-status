package dev.carmej.sanrafael.adapter.ui.spring.controller;

import dev.carmej.sanrafael.core.constant.Condition;
import dev.carmej.sanrafael.core.entity.Event;
import dev.carmej.sanrafael.core.service.StatusService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Controller
public class ProductController {

    private final StatusService statusService;

    public ProductController(StatusService statusService) {
        this.statusService = statusService;
    }

    // HU-04 + HU-05 + HU-06: página de administración (protegida)
    @GetMapping("/admin")
    public String adminPage(HttpSession session, Model model, HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        if (!isValidSession(session)) {
            session.invalidate();
            return "redirect:/login";
        }
        model.addAttribute("products", statusService.findAllProducts());
        return "admin";
    }

    // HU-04: crear producto
    @PostMapping("/admin/products")
    public String createProduct(@RequestParam String name,
                                @RequestParam String healthUrl,
                                HttpSession session) {
        if (!isValidSession(session)) return "redirect:/login";
        try {
            statusService.saveProduct(name, healthUrl);
        } catch (Exception ignored) {}
        return "redirect:/admin";
    }

    // HU-06: eliminar producto
    @PostMapping("/admin/products/{name}/delete")
    public String deleteProduct(@PathVariable String name, HttpSession session) {
        if (!isValidSession(session)) return "redirect:/login";
        statusService.deleteProduct(name);
        return "redirect:/admin";
    }

    // HU-05: editar producto
    @PostMapping("/admin/products/{name}/edit")
    public String editProduct(@PathVariable String name,
                              @RequestParam String newName,
                              @RequestParam String newHealthUrl,
                              HttpSession session) {
        if (!isValidSession(session)) return "redirect:/login";
        try {
            statusService.updateProduct(name, newName, newHealthUrl);
        } catch (Exception ignored) {}
        return "redirect:/admin";
    }

    // HU-09: registrar evento manualmente en un reporte
    @PostMapping("/products/{name}/events")
    public String addEvent(@PathVariable String name,
                           @RequestParam String reportId,
                           @RequestParam String condition,
                           @RequestParam String description,
                           HttpSession session) {
        if (!isValidSession(session)) return "redirect:/login";
        Condition cond;
        if ("CONDITION_WARNING".equals(condition)) {
            cond = Condition.CONDITION_WARNING;
        } else if ("CONDITION_ERROR".equals(condition)) {
            cond = Condition.CONDITION_ERROR;
        } else {
            cond = Condition.CONDITION_ACTIVE;
        }
        Event event = new Event(UUID.randomUUID().toString(), cond, description);
        statusService.addEventToReport(reportId, event);
        String encodedName = URLEncoder.encode(name, StandardCharsets.UTF_8);
        return "redirect:/products/" + encodedName;
    }

    // HU-11: eliminar evento de un reporte (solo admin)
    @PostMapping("/products/{name}/events/{eventId}/delete")
    public String deleteEvent(@PathVariable String name,
                              @PathVariable String eventId,
                              HttpSession session) {
        if (!isValidSession(session)) return "redirect:/login";
        statusService.deleteEvent(eventId);
        String encodedName = URLEncoder.encode(name, StandardCharsets.UTF_8);
        return "redirect:/products/" + encodedName;
    }

    // Verifica que la sesión pertenezca al arranque actual del servidor
    private boolean isValidSession(HttpSession session) {
        if (session.getAttribute("admin") == null) return false;
        return ServerInstance.STARTUP_ID.equals(session.getAttribute("startupId"));
    }
}
