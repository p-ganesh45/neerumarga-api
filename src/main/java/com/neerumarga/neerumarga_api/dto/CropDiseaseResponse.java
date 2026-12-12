
package com.neerumarga.neerumarga_api.dto;

public class CropDiseaseResponse {

    private String diseaseName;
    private String confidence;
    private String symptoms;
    private String treatment;
    private String prevention;

    public CropDiseaseResponse() {
    }

    public CropDiseaseResponse(
            String diseaseName,
            String confidence,
            String symptoms,
            String treatment,
            String prevention) {

        this.diseaseName = diseaseName;
        this.confidence = confidence;
        this.symptoms = symptoms;
        this.treatment = treatment;
        this.prevention = prevention;
    }

    public String getDiseaseName() {
        return diseaseName;
    }

    public void setDiseaseName(String diseaseName) {
        this.diseaseName = diseaseName;
    }

    public String getConfidence() {
        return confidence;
    }

    public void setConfidence(String confidence) {
        this.confidence = confidence;
    }

    public String getSymptoms() {
        return symptoms;
    }

    public void setSymptoms(String symptoms) {
        this.symptoms = symptoms;
    }

    public String getTreatment() {
        return treatment;
    }

    public void setTreatment(String treatment) {
        this.treatment = treatment;
    }

    public String getPrevention() {
        return prevention;
    }

    public void setPrevention(String prevention) {
        this.prevention = prevention;
    }
}
