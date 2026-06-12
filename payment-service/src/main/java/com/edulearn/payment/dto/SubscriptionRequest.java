package com.edulearn.payment.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SubscriptionRequest {

    @NotBlank(message = "Plan is required")
    private String plan; // Free, Monthly, Annual

    private Double amountPaid;

    private Boolean autoRenew = false;
}