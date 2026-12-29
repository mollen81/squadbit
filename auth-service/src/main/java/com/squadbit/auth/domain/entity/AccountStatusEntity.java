package com.squadbit.auth.domain.entity;

import com.squadbit.auth.domain.enums.AccountStatus;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "account_statuses")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class AccountStatusEntity {
    @Id
    private int id;

    @Column(name = "status_name", unique = true, nullable = false)
    @Enumerated(EnumType.STRING)
    private AccountStatus status;
}
