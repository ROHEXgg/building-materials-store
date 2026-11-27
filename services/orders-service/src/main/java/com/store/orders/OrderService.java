package com.store.orders;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository repository;
    private final CatalogClient catalogClient;
    private final NotificationClient notificationClient;

    public OrderService(OrderRepository repository,
                        CatalogClient catalogClient,
                        NotificationClient notificationClient) {
        this.repository = repository;
        this.catalogClient = catalogClient;
        this.notificationClient = notificationClient;
    }

    public List<Order> findAll() {
        return repository.findAll();
    }

    public Optional<Order> findById(Long id) {
        return repository.findById(id);
    }

    public Order create(long productId, int quantity) {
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
        log.info("Создан заказ: id={}, productId={}, quantity={}, total={}",
                saved.getId(), saved.getProductId(), saved.getQuantity(), saved.getTotalPrice());

        // обращение к notification-service по HTTP
        notificationClient.sendOrderNotification(saved.getId(),
                "Создан заказ №" + saved.getId() + ": " + saved.getProductName()
                        + " x" + quantity + " на сумму " + saved.getTotalPrice() + " руб.");

        return saved;
    }

    public Optional<Order> updateStatus(long id, String status) {
        return repository.findById(id)
                .map(order -> {
                    order.setStatus(status);
                    Order saved = repository.save(order);
                    notificationClient.sendOrderNotification(saved.getId(),
                            "Заказ №" + saved.getId() + ": новый статус " + status);
                    return saved;
                });
    }

    public boolean delete(long id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }
}
