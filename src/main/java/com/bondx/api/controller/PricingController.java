
package com.bondx.api.controller;

import com.bondx.api.dto.request.PricingRequest;
import com.bondx.api.dto.response.PricingResponse;
import com.bondx.service.PricingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/pricing")
public class PricingController {

    private final PricingService pricingService;

    public PricingController(PricingService pricingService) {
        this.pricingService = pricingService;
    }

    @PostMapping("/calculate")
    public ResponseEntity<PricingResponse> calculatePrice(
            @Valid @RequestBody PricingRequest request) {

        PricingResponse response =
                pricingService.calculatePrice(request);

        return ResponseEntity.ok(response);
    }
}
