package io.github.otaviofidencio24.financial_assistant.users;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UuidGenerator;
import java.time.Instant;
import java.util.UUID;


@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class UserEntity {

    @UuidGenerator
    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private  String email;

    @Column(nullable = false)
    private String password; // password need to add hash

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private boolean majorityConfirmation;
}
