package com.neerumarga.neerumarga_api.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateWaterQuotaRequest {

    @NotBlank(message = "Field number is required")
    private String fieldNo;

    public String getFieldNo() {
        return fieldNo;
    }

    public void setFieldNo(String fieldNo) {
        this.fieldNo = fieldNo;
    }
}
