
package com.neerumarga.neerumarga_api.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class StartWaterFlowRequest {

    @NotBlank(message = "Field number is required")
    private String fieldNo;

    @NotNull(message = "Flow rate is required")
    @DecimalMin(
            value = "0.01",
            message = "Flow rate must be greater than zero"
    )
    @DecimalMax(
            value = "250.00",
            message = "Maximum flow rate per field is 250 litres per minute"
    )
    private BigDecimal flowRateLitresPerMinute;

    public String getFieldNo() {
        return fieldNo;
    }

    public void setFieldNo(String fieldNo) {
        this.fieldNo = fieldNo;
    }

    public BigDecimal getFlowRateLitresPerMinute() {
        return flowRateLitresPerMinute;
    }

    public void setFlowRateLitresPerMinute(
            BigDecimal flowRateLitresPerMinute) {
        this.flowRateLitresPerMinute = flowRateLitresPerMinute;
    }
}
