package com.cognizant.notification.dto;

import com.cognizant.notification.enums.Role;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {
    private Long id;
    private Long userId;
    private String name;
    private String email;
    private String username;
    private Role role;
}

