package com.jilani.inventory_service.controller;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

//    @CrossOrigin(origins = "http://localhost:4200")
    @GetMapping("/{skuCode}")
    public Map<String, Object> getStock(@PathVariable String skuCode) {
        boolean inStock = !"sku-123".equalsIgnoreCase(skuCode); // fake rule
        return Map.of(
                "skuCode", skuCode,
                "inStock", inStock
        );
    }
}
