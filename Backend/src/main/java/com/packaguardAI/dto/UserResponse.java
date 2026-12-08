package com.packaguardAI.dto;



import java.time.LocalDateTime;

import com.packaguardAI.entity.Role;





public record UserResponse(

    String userId,

    String fullName,

    String email,

    Role role,

    boolean active,

    LocalDateTime createdAt

) {
	
	
	
	
	
}