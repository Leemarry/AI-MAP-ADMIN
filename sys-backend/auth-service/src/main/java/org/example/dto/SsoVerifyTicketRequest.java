package org.example.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SsoVerifyTicketRequest {
    
    @NotBlank(message = "ticket不能为空")
    private String ticket;
}
