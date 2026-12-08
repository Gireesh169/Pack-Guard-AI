package com.packaguardAI.dto;



import com.packaguardAI.entity.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UserRequest (
		  @NotBlank(message = "Name is required")
		    @Size(max = 100)
		    String fullName,

		    @NotBlank(message = "Email is required")
		    @Email(message = "Enter a valid email")
		    @Size(max = 150)
		    String email,

		    @NotBlank(message = "Password is required")
		    @Size(min = 8, max = 72)
		    String password,

		    @NotNull(message = "Role is required")
		    Role role
		    ){

}
