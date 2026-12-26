package com.daj.backend.domain.models;

import lombok.*;
import java.time.LocalDateTime;


@AllArgsConstructor
@Getter
@Setter
@NoArgsConstructor
@Builder
public class User {

    private Long id;
    private String username;
    private String email;
    private String password;
    @Builder.Default
    private LocalDateTime registrationDate = LocalDateTime.now();
    private String profilePhotoUrl;
    private LocalDateTime passwordChangedAt;
    @Builder.Default
    private Role role = Role.USER;
    private boolean blocked;


}
