package com.cognizant.notification.client;

import com.cognizant.notification.dto.UserDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "tourismgov-app")
public interface UserClient {
    
    @GetMapping("/tourismgov/users/fetchUsers")
    List<UserDTO> getAllUsers();
}

