
package com.neerumarga.neerumarga_api.controller;

import com.neerumarga.neerumarga_api.dto.MandiPriceRequest;
import com.neerumarga.neerumarga_api.dto.MandiMarketRequest;
import com.neerumarga.neerumarga_api.service.CedaMandiService;
import tools.jackson.databind.JsonNode;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mandi")
public class MandiController {

    private final CedaMandiService cedaMandiService;

    public MandiController(CedaMandiService cedaMandiService) {
        this.cedaMandiService = cedaMandiService;
    }

    // Get all commodities
    @GetMapping("/commodities")
    public JsonNode getCommodities() {
        return cedaMandiService.getCommodities();
    }

    // Get states and districts
    @GetMapping("/geographies")
    public JsonNode getGeographies() {
        return cedaMandiService.getGeographies();
    }

    // Get markets
    @PostMapping("/markets")
    public JsonNode getMarkets(@RequestBody MandiMarketRequest request) {
        return cedaMandiService.getMarkets(request);
    }

    // Get mandi prices
    @PostMapping("/prices")
    public JsonNode getPrices(@RequestBody MandiPriceRequest request) {
        return cedaMandiService.getPrices(request);
    }
}
