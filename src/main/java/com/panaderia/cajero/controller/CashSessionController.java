package com.panaderia.cajero.controller;

import com.panaderia.cajero.model.UserAccount;
import com.panaderia.cajero.service.CashSessionService;
import com.panaderia.cajero.service.UserAccountService;
import java.math.BigDecimal;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CashSessionController {

    private final CashSessionService cashSessionService;
    private final UserAccountService userAccountService;

    public CashSessionController(CashSessionService cashSessionService, UserAccountService userAccountService) {
        this.cashSessionService = cashSessionService;
        this.userAccountService = userAccountService;
    }

    @PostMapping("/turnos/abrir")
    public String openShift(@RequestParam BigDecimal openingBase,
                            @RequestParam(required = false) String notes,
                            Principal principal,
                            RedirectAttributes redirectAttributes) {
        try {
            UserAccount user = userAccountService.findByUsername(principal.getName());
            cashSessionService.openSession(openingBase, notes, user);
            redirectAttributes.addFlashAttribute("successMessage", "Caja abierta correctamente");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/turnos/cerrar")
    public String closeShift(@RequestParam BigDecimal closingAmount,
                             @RequestParam(required = false) String notes,
                             Principal principal,
                             RedirectAttributes redirectAttributes) {
        try {
            UserAccount user = userAccountService.findByUsername(principal.getName());
            cashSessionService.closeSession(closingAmount, notes, user);
            redirectAttributes.addFlashAttribute("successMessage", "Caja cerrada correctamente");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/";
    }
}
