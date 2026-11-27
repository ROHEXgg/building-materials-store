package com.store.orders;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderRepository repository;
    private final CatalogClient catalogClient;
    private final NotificationClient notificationClient;

    public OrderController(OrderRepository repository,
                           CatalogClient catalogClient,
                           NotificationClient notificationClient) {
        this.repository = repository;
        this.catalogClient = catalogClient;
        this.notificationClient = notificationClient;
    }

    @GetMapping
    public List<Order> getAll() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getById(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Order> create(@RequestBody Map<String, Object> body) {
        long productId = Long.parseLong(String.valueOf(body.get("productId")));
        int quantity = Integer.parseInt(String.valueOf(body.get("quantity")));

        // обращение к catalog-service по HTTP: проверка товара и получение цены
        Map<String, Object> product = catalogClient.getProduct(productId);

        Order order = new Order();
        order.setProductId(productId);
        order.setProductName(CatalogClient.nameOf(product));
        order.setQuantity(quantity);
        order.setTotalPrice(CatalogClient.priceOf(product).multiply(BigDecimal.valueOf(quantity)));
        order.setStatus("CREATED");
        order.setCreatedAt(Instant.now());

        Order saved = repository.save(order);

        // обращение к notification-service по HTTP
        notificationClient.sendOrderNotification(saved.getId(),
                "Создан заказ №" + saved.getId() + ": " + saved.getProductName()
                        + " x" + quantity + " на сумму " + saved.getTotalPrice() + " руб.");

        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Order> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return repository.findById(id)
                .map(order -> {
                    String status = body.getOrDefault("status", order.getStatus());
                    order.setStatus(status);
                    Order saved = repository.save(order);
                    notificationClient.sendOrderNotification(saved.getId(),
                            "Заказ №" + saved.getId() + ": новый статус " + status);
                    return ResponseEntity.ok(saved);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(CatalogClient.ProductNotFoundException.class)
    public ResponseEntity<Map<String, String>> productNotFound(CatalogClient.ProductNotFoundException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
    }
}
