package com.store.orders;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.Map;

/**
 * HTTP-клиент к catalog-service: проверяет, что товар существует,
 * и получает его название и цену.
 */
@Component
public class CatalogClient {

    private final RestClient restClient;

    public CatalogClient(@Value("${catalog.url:http://localhost:8081}") String catalogUrl) {
        this.restClient = RestClient.builder().baseUrl(catalogUrl).build();
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> getProduct(long productId) {
        return restClient.get()
                .uri("/products/{id}", productId)
                .retrieve()
                .onStatus(status -> status.value() == 404, (req, res) -> {
                    throw new ProductNotFoundException(productId);
                })
                .body(Map.class);
    }

    public static BigDecimal priceOf(Map<String, Object> product) {
        return new BigDecimal(String.valueOf(product.get("price")));
    }

    public static String nameOf(Map<String, Object> product) {
        return String.valueOf(product.get("name"));
    }

    public static class ProductNotFoundException extends RuntimeException {
        public ProductNotFoundException(long productId) {
            super("Товар с id=" + productId + " не найден в каталоге");
        }
    }
}
