package io.github.otaviofidencio24.financial_assistant.accounts;

import io.github.otaviofidencio24.financial_assistant.users.UserEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

@Entity
@Table(name = "account")
@Getter
@Setter
public class AccountEntity {

    @UuidGenerator
    @Id
    private UUID idAccount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccountType type;

    @Column(nullable = false)
    private String idBank;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_user")
    private UserEntity user;

}
