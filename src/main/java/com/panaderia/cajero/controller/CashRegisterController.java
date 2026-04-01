package com.panaderia.cajero.controller;

import com.panaderia.cajero.model.Sale;
import com.panaderia.cajero.service.CartService;
import com.panaderia.cajero.service.CashSessionService;
import com.panaderia.cajero.service.CatalogService;
import com.panaderia.cajero.service.CheckoutService;
import com.panaderia.cajero.service.UserAccountService;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CashRegisterController {

    private final CatalogService catalogService;
    private final CartService cartService;
    private final CheckoutService checkoutService;
    private final CashSessionService cashSessionService;
    private final UserAccountService userAccountService;

    public CashRegisterController(CatalogService catalogService,
                                  CartService cartService,
                                  CheckoutService checkoutService,
                                  CashSessionService cashSessionService,
                                  UserAccountService userAccountService) {
        this.catalogService = catalogService;
        this.cartService = cartService;
        this.checkoutService = checkoutService;
        this.cashSessionService = cashSessionService;
        this.userAccountService = userAccountService;
    }

    @GetMapping("/caja")
    public String cashRegister(Model model, HttpSession session) {
        model.addAttribute("products", catalogService.findAllActiveProducts());
        model.addAttribute("cart", cartService.getCartView(session));
        model.addAttribute("openSession", cashSessionService.findOpenSession().orElse(null));
        model.addAttribute("pendingTickets", checkoutService.findPendingTickets());
        return "cash-register";
    }

    @PostMapping("/caja/agregar/{productId}")
    public String addToCart(@PathVariable Long productId,
                            @RequestParam(defaultValue = "1") int quantity,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        try {
            cartService.addProduct(session, catalogService.findActiveProductById(productId), quantity);
            redirectAttributes.addFlashAttribute("successMessage", "Producto agregado a la venta");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/caja";
    }

    @PostMapping("/caja/eliminar/{productId}")
    public String removeFromCart(@PathVariable Long productId,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        cartService.removeProduct(session, productId);
        redirectAttributes.addFlashAttribute("successMessage", "Producto retirado del carrito");
        return "redirect:/caja";
    }

    @PostMapping("/caja/cobrar")
    public String checkout(@RequestParam(defaultValue = "EFECTIVO") String paymentMethod,
                           @RequestParam(required = false) BigDecimal amountReceived,
                           HttpSession session,
                           Principal principal,
                           RedirectAttributes redirectAttributes) {
        try {
            Sale sale = checkoutService.checkout(session, paymentMethod, amountReceived, userAccountService.findByUsername(principal.getName()));
            redirectAttributes.addFlashAttribute("successMessage",
                    "Venta registrada con factura " + sale.getInvoiceNumber() + " y cambio " + sale.getChangeDue());
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/caja";
    }

    @PostMapping("/caja/guardar-ticket")
    public String savePendingTicket(@RequestParam String tableLabel,
                                    HttpSession session,
                                    Principal principal,
                                    RedirectAttributes redirectAttributes) {
        try {
            Sale sale = checkoutService.createPendingTicket(session, tableLabel, userAccountService.findByUsername(principal.getName()));
            redirectAttributes.addFlashAttribute("successMessage", "Ticket " + sale.getTicketNumber() + " guardado para " + sale.getTableLabel());
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/caja";
    }

    @PostMapping("/caja/cobrar-ticket/{saleId}")
    public String payPendingTicket(@PathVariable Long saleId,
                                   @RequestParam(defaultValue = "EFECTIVO") String paymentMethod,
                                   @RequestParam(required = false) BigDecimal amountReceived,
                                   Principal principal,
                                   RedirectAttributes redirectAttributes) {
        try {
            Sale sale = checkoutService.payPendingTicket(saleId, paymentMethod, amountReceived, userAccountService.findByUsername(principal.getName()));
            redirectAttributes.addFlashAttribute("successMessage",
                    "Ticket " + sale.getTicketNumber() + " pagado. Cambio: " + sale.getChangeDue());
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/caja";
    }
}
