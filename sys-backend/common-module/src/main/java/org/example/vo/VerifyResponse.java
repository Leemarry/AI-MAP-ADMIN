package org.example.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VerifyResponse {
    
    private Boolean valid;
    
    private Long userId;
    
    private String username;

    /** 所属公司ID */
    private Long companyId;
}
