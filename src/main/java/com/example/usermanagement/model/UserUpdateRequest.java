package com.example.usermanagement.model;

import lombok.Data;

@Data
public class UserUpdateRequest {
    private String name;
    private String lastName;
    private String email;
    private String phone;
}
