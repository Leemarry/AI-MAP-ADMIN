package org.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("users")
public class User {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String username;
    
    private String password;
    
    private String salt;
    
    private String nickname;
    
    private String email;
    
    private String phone;
    
    private Long avatar;
    
    private Integer gender;
    
    private LocalDate birthday;
    
    private Integer status;
    
    private Integer userType;
    
    /** 所属公司ID */
    private Long companyId;
    
    private String lastLoginIp;
    
    private LocalDateTime lastLoginTime;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    @TableLogic
    private LocalDateTime deletedAt;
}
