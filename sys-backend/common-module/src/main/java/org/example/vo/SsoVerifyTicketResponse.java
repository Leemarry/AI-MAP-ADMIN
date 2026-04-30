package org.example.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SsoVerifyTicketResponse {
    
    private String token;
    
    private Long userId;
    
    private String username;
    
    private String nickname;

    private String avatarUrl;

    /** 所属公司ID */
    private Long companyId;
}
