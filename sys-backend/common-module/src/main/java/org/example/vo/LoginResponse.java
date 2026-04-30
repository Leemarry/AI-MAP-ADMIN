package org.example.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    
    private String accessToken;
    
    private String refreshToken;
    
    private Long userId;
    
    private String username;
    
    private String nickname;
    
    private String ticket;
    
    private String portalUrl;

    private String avatarUrl;

    /** 所属公司ID */
    private Long companyId;
}
