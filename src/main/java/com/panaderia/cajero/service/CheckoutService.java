package com.panaderia.cajero.service;

import com.panaderia.cajero.dto.CartItem;
import com.panaderia.cajero.dto.CartView;
import com.panaderia.cajero.dto.CheckoutPreview;
import com.panaderia.cajero.model.CashSession;
import com.panaderia.cajero.model.Product;
import com.panaderia.cajero.model.Sale;
import com.panaderia.cajero.model.SaleItem;
import com.panaderia.cajero.model.SaleStatus;
import com.panaderia.cajero.model.UserAccount;
import com.panaderia.cajero.repository.ProductRepository;
import com.panaderia.cajero.repository.SaleRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CheckoutService {

    private final CartService cartService;
    private final ProductRepository productRepository;
    private final SaleRepository saleRepository;
    private final CashSessionService cashSessionService;

    public CheckoutService(CartService cartService,
                           ProductRepository productRepository,
                           SaleRepository saleRepository,
                           CashSessionService cashSessionService) {
        this.cartService = cartService;
        this.productRepository = productRepository;
        this.saleRepository = saleRepository;
        this.cashSessionService = cashSessionService;
    }

    @Transactional
    public Sale checkout(HttpSession session, String paymentMethod, BigDecimal amountReceived, UserAccount user) {
        CartView cart = cartService.getCartView(session);
        if (cart.getItems().isEmpty()) {
            throw new IllegalStateException("No hay productos en el carrito");
        }

        CashSession cashSession = cashSessionService.findOpenSession()
                .orElseThrow(() -> new IllegalStateException("Debes abrir caja antes de registrar ventas"));

        Sale sale = buildSaleSkeleton(cart, user, cashSession);
        applyPayment(sale, paymentMethod, amountReceived);

        for (CartItem item : cart.getItems()) {
            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado"));

            if (product.getStock() < item.getQuantity()) {
                throw new IllegalStateException("Stock insuficiente para " + product.getName());
            }

            product.setStock(product.getStock() - item.getQuantity());
            productRepository.save(product);

            sale.addItem(new SaleItem(product, item.getQuantity(), item.getPrice(), item.getLineTotal()));
        }

        Sale savedSale = saleRepository.save(sale);
        cartService.clear(session);
        return savedSale;
    }

    @Transactional
    public Sale createPendingTicket(HttpSession session, String tableLabel, UserAccount user) {
        CartView cart = cartService.getCartView(session);
        if (cart.getItems().isEmpty()) {
            throw new IllegalStateException("No hay productos en el carrito");
        }

        if (tableLabel == null || tableLabel.isBlank()) {
            throw new IllegalArgumentException("Debes indicar la mesa o nombre de la cuenta");
        }

        CashSession cashSession = cashSessionService.findOpenSession()
                .orElseThrow(() -> new IllegalStateException("Debes abrir caja antes de guardar tickets"));

        Sale sale = buildSaleSkeleton(cart, user, cashSession);
        sale.setStatus(SaleStatus.PENDIENTE);
        sale.setPaymentMethod("PENDIENTE");
        sale.setTableLabel(tableLabel.trim());

        for (CartItem item : cart.getItems()) {
            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado"));
            sale.addItem(new SaleItem(product, item.getQuantity(), item.getPrice(), item.getLineTotal()));
        }

        Sale savedSale = saleRepository.save(sale);
        cartService.clear(session);
        return savedSale;
    }

    @Transactional
    public Sale payPendingTicket(Long saleId, String paymentMethod, BigDecimal amountReceived, UserAccount user) {
        Sale sale = saleRepository.findById(saleId)
                .orElseThrow(() -> new EntityNotFoundException("Ticket no encontrado"));

        if (sale.getStatus() != SaleStatus.PENDIENTE) {
            throw new IllegalStateException("Ese ticket ya fue procesado");
        }

        applyPayment(sale, paymentMethod, amountReceived);
        sale.setSoldBy(user);

        for (SaleItem item : sale.getItems()) {
            Product product = productRepository.findById(item.getProduct().getId())
                    .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado"));

            if (product.getStock() < item.getQuantity()) {
                throw new IllegalStateException("Stock insuficiente para " + product.getName());
            }

            product.setStock(product.getStock() - item.getQuantity());
            productRepository.save(product);
        }

        return saleRepository.save(sale);
    }

    public List<Sale> findPendingTickets() {
        return saleRepository.findByStatusOrderByCreatedAtAsc(SaleStatus.PENDIENTE);
    }

    public CheckoutPreview previewChange(BigDecimal total, BigDecimal amountReceived) {
        BigDecimal received = amountReceived == null ? BigDecimal.ZERO : amountReceived;
        BigDecimal change = received.subtract(total).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        return new CheckoutPreview(total.setScale(2, RoundingMode.HALF_UP), received.setScale(2, RoundingMode.HALF_UP), change);
    }

    private String generateInvoiceNumber() {
        return "PAN-" + DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS").format(LocalDateTime.now());
    }

    private String generateTicketNumber() {
        return "TCK-" + DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS").format(LocalDateTime.now());
    }

    private Sale buildSaleSkeleton(CartView cart, UserAccount user, CashSession cashSession) {
        Sale sale = new Sale();
        sale.setInvoiceNumber(generateInvoiceNumber());
        sale.setTicketNumber(generateTicketNumber());
        sale.setCreatedAt(LocalDateTime.now());
        sale.setSubtotal(cart.getSubtotal());
        sale.setTax(cart.getTax());
        sale.setTotal(cart.getTotal());
        sale.setSoldBy(user);
        sale.setCashSession(cashSession);
        sale.setStatus(SaleStatus.PENDIENTE);
        sale.setPaymentMethod("PENDIENTE");
        return sale;
    }

    private void applyPayment(Sale sale, String paymentMethod, BigDecimal amountReceived) {
        sale.setStatus(SaleStatus.PAGADA);
        sale.setPaymentMethod(paymentMethod);
        sale.setPaidAt(LocalDateTime.now());

        if ("EFECTIVO".equalsIgnoreCase(paymentMethod)) {
            if (amountReceived == null) {
                throw new IllegalArgumentException("Debes ingresar el valor recibido");
            }
            if (amountReceived.compareTo(sale.getTotal()) < 0) {
                throw new IllegalArgumentException("El valor recibido no cubre el total de la venta");
            }
            sale.setAmountReceived(amountReceived.setScale(2, RoundingMode.HALF_UP));
            sale.setChangeDue(amountReceived.subtract(sale.getTotal()).setScale(2, RoundingMode.HALF_UP));
            return;
        }

        sale.setAmountReceived(sale.getTotal());
        sale.setChangeDue(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
    }
}
