
package com.neerumarga.neerumarga_api.dto;

import jakarta.validation.constraints.NotBlank;

public class CropDiseaseRequest {

    @NotBlank(message = "Crop name cannot be empty")
    private String cropName;

    public CropDiseaseRequest() {
    }

    public CropDiseaseRequest(String cropName) {
        this.cropName = cropName;
    }

    public String getCropName() {
        return cropName;
    }

    public void setCropName(String cropName) {
        this.cropName = cropName;
    }
}
