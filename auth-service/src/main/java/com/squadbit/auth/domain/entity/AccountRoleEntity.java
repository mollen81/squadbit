package com.squadbit.auth.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import com.squadbit.auth.domain.enums.AccountRole;

@Entity
@Table(name = "account_roles")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class AccountRoleEntity {
    @Id
    Integer id;

    @Column(name = "role_name", unique = true, nullable = false)
    @Enumerated(EnumType.STRING)
    AccountRole roleName;
}
