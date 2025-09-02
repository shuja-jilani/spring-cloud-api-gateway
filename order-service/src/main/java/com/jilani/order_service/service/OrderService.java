package com.jilani.order_service.service;

import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final WebClient.Builder webClientBuilder;

    public String placeOrder(String skuCode) {
        Map<String, Object> stockResponse = webClientBuilder.build()
                .get()
                .uri("http://inventory-service/api/inventory/{skuCode}", skuCode)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                .block(); // block for simplicity (later we can make it reactive)

        if ((boolean) stockResponse.get("inStock")) {
            return "Order placed successfully for SKU: " + skuCode;
        } else {
            return "Order failed. SKU: " + skuCode + " is out of stock.";
        }
    }
}
