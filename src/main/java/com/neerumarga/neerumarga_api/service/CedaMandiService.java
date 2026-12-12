
package com.neerumarga.neerumarga_api.service;

import com.neerumarga.neerumarga_api.dto.MandiPriceRequest;
import com.neerumarga.neerumarga_api.dto.MandiMarketRequest;
import tools.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.HashMap;
import java.util.Map;

@Service
public class CedaMandiService {

    private final RestClient cedaRestClient;

    public CedaMandiService(RestClient cedaRestClient) {
        this.cedaRestClient = cedaRestClient;
    }

    // Get all commodities
    public JsonNode getCommodities() {
        return cedaRestClient.get()
                .uri("/agmarknet/commodities")
                .retrieve()
                .body(JsonNode.class);
    }

    // Get states and districts
    public JsonNode getGeographies() {
        return cedaRestClient.get()
                .uri("/agmarknet/geographies")
                .retrieve()
                .body(JsonNode.class);
    }

    // Get markets for a selected commodity, state and district
    public JsonNode getMarkets(MandiMarketRequest request) {

        Map<String, Object> requestBody = new HashMap<>();

        requestBody.put("commodity_id", request.getCommodityId());
        requestBody.put("state_id", request.getStateId());
        requestBody.put("district_id", request.getDistrictId());
        requestBody.put("indicator", request.getIndicator());

        return cedaRestClient.post()
                .uri("/agmarknet/markets")
                .body(requestBody)
                .retrieve()
                .body(JsonNode.class);
    }

    // Get mandi prices
    public JsonNode getPrices(MandiPriceRequest request) {

        Map<String, Object> requestBody = new HashMap<>();

        requestBody.put("commodity_id", request.getCommodityId());
        requestBody.put("state_id", request.getStateId());
        requestBody.put("district_id", request.getDistrictId());
        requestBody.put("market_id", request.getMarketId());
        requestBody.put("from_date", request.getFromDate());
        requestBody.put("to_date", request.getToDate());

        return cedaRestClient.post()
                .uri("/agmarknet/prices")
                .body(requestBody)
                .retrieve()
                .body(JsonNode.class);
    }
}
