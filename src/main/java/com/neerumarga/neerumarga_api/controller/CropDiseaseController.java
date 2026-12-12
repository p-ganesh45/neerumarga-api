
package com.neerumarga.neerumarga_api.controller;

import com.neerumarga.neerumarga_api.dto.CropDiseaseResponse;
import com.neerumarga.neerumarga_api.service.CropDiseaseService;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/ai")
public class CropDiseaseController {

    private final CropDiseaseService cropDiseaseService;

    public CropDiseaseController(CropDiseaseService cropDiseaseService) {
        this.cropDiseaseService = cropDiseaseService;
    }

    @PostMapping(
            value = "/crop-disease",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @ResponseStatus(HttpStatus.OK)
    public CropDiseaseResponse detectDisease(
            @RequestParam("cropName") String cropName,
            @RequestParam("image") MultipartFile image) {

        if (cropName == null || cropName.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Crop name cannot be empty"
            );
        }

        if (image == null || image.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please upload a crop image"
            );
        }

        String contentType = image.getContentType();

        if (contentType == null ||
                !(contentType.equals("image/jpeg") ||
                        contentType.equals("image/png") ||
                        contentType.equals("image/webp"))) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only JPEG, PNG and WEBP images are supported"
            );
        }

        return cropDiseaseService.detectDisease(cropName, image);
    }
}
