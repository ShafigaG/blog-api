package com.shafigag.mb.data.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateUserRequest {
    @NotBlank(message = "Username cannot be empty.")
    @Size(min = 5, max = 25, message = "Must be between 5 and 25 characters.")
    private String userName;

    @NotBlank(message = "Password cannot be empty.")
    @Size(min = 6, max = 50, message = "Must be between 6 and 50 characters.")
    private String password;

    public @NotBlank(message = "Username cannot be empty.") @Size(min = 5, max = 25, message = "Must be between 5 and 25 characters.") String getUserName() {
        return userName;
    }

    public void setUserName(@NotBlank(message = "Username cannot be empty.") @Size(min = 5, max = 25, message = "Must be between 5 and 25 characters.") String userName) {
        this.userName = userName;
    }

    public @NotBlank(message = "Password cannot be empty.") @Size(min = 6, max = 50, message = "Must be between 6 and 50 characters.") String getPassword() {
        return password;
    }

    public void setPassword(@NotBlank(message = "Password cannot be empty.") @Size(min = 6, max = 50, message = "Must be between 6 and 50 characters.") String password) {
        this.password = password;
    }
}
