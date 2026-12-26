package com.daj.backend.infra.entities;

import com.daj.backend.domain.models.Role;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "users")
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String email;
    private String password;
    private String profilePhotoUrl;
    private LocalDateTime registrationDate;
    private LocalDateTime passwordChangedAt;
    @Enumerated(EnumType.STRING)
    private Role role = Role.USER;
    private boolean blocked;

    @OneToMany(mappedBy = "seller", fetch = FetchType.LAZY)
    private List<ArticleEntity> postedArticles;

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private List<BidEntity> bids;


}