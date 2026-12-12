
package com.neerumarga.neerumarga_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class CreateFieldRequest {

    @NotBlank(message = "Field name is required")
    @Size(max = 100, message = "Field name cannot exceed 100 characters")
    private String fieldName;

    @NotNull(message = "Area is required")
    @Positive(message = "Area must be greater than zero")
    private Double areaInAcres;

    @NotBlank(message = "Location is required")
    private String location;

    @NotBlank(message = "Crop type is required")
    private String cropType;

    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    public Double getAreaInAcres() {
        return areaInAcres;
    }

    public void setAreaInAcres(Double areaInAcres) {
        this.areaInAcres = areaInAcres;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getCropType() {
        return cropType;
    }

    public void setCropType(String cropType) {
        this.cropType = cropType;
    }
}
