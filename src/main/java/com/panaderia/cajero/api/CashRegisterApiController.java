package com.panaderia.cajero.api;

import com.panaderia.cajero.dto.CartView;
import com.panaderia.cajero.dto.CheckoutPreview;
import com.panaderia.cajero.model.Sale;
import com.panaderia.cajero.service.CartService;
import com.panaderia.cajero.service.CashSessionService;
import com.panaderia.cajero.service.CheckoutService;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cash-register")
public class CashRegisterApiController {

    private final CartService cartService;
    private final CheckoutService checkoutService;
    private final CashSessionService cashSessionService;

    public CashRegisterApiController(CartService cartService,
                                     CheckoutService checkoutService,
                                     CashSessionService cashSessionService) {
        this.cartService = cartService;
        this.checkoutService = checkoutService;
        this.cashSessionService = cashSessionService;
    }

    @GetMapping("/summary")
    public Map<String, Object> summary(HttpSession session) {
        CartView cart = cartService.getCartView(session);
        List<Map<String, Object>> pendingTickets = checkoutService.findPendingTickets().stream()
                .map(this::toTicketResponse)
                .toList();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("cartItems", cart.getItems());
        response.put("subtotal", cart.getSubtotal());
        response.put("tax", cart.getTax());
        response.put("total", cart.getTotal());
        response.put("openSession", cashSessionService.findOpenSession().map(s -> {
            Map<String, Object> openSessionResponse = new LinkedHashMap<>();
            openSessionResponse.put("id", s.getId());
            openSessionResponse.put("code", s.getCode());
            openSessionResponse.put("openedAt", s.getOpenedAt());
            openSessionResponse.put("openingBase", s.getOpeningBase());
            return openSessionResponse;
        }).orElse(null));
        response.put("pendingTickets", pendingTickets);
        return response;
    }

    @GetMapping("/change-preview")
    public CheckoutPreview preview(@RequestParam BigDecimal total, @RequestParam BigDecimal amountReceived) {
        return checkoutService.previewChange(total, amountReceived);
    }

    private Map<String, Object> toTicketResponse(Sale sale) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", sale.getId());
        response.put("ticketNumber", sale.getTicketNumber());
        response.put("tableLabel", sale.getTableLabel());
        response.put("total", sale.getTotal());
        response.put("createdAt", sale.getCreatedAt());
        response.put("items", sale.getItems().stream()
                .map(item -> {
                    Map<String, Object> itemResponse = new LinkedHashMap<>();
                    itemResponse.put("product", item.getProduct().getName());
                    itemResponse.put("quantity", item.getQuantity());
                    itemResponse.put("lineTotal", item.getLineTotal());
                    return itemResponse;
                })
                .toList());
        return response;
    }
}
