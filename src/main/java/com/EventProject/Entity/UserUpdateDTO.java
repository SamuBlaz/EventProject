package com.EventProject.Entity;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserUpdateDTO {
    @Size(max = 50)
    private String username;

    @Email
    @Size(max = 80)
    private String email;

    private String password;

    @Size(max = 50)
    private String firstName;

    @Size(max = 50)
    private String lastName;

    @Size(max = 500)
    private String avatarUrl;

    @Size(max = 300)
    private String bio;

    @Size(max = 100)
    private String location;
}