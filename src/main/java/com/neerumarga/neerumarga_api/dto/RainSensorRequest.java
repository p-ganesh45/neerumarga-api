
package com.neerumarga.neerumarga_api.dto;

import jakarta.validation.constraints.NotNull;

public class RainSensorRequest {

    @NotNull(message = "Rain status is required")
    private Boolean raining;

    public Boolean getRaining() {
        return raining;
    }

    public void setRaining(Boolean raining) {
        this.raining = raining;
    }
}
