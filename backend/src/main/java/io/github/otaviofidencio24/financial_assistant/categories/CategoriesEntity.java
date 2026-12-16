package io.github.otaviofidencio24.financial_assistant.categories;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

@Entity
@Table(name = "categories")
@Getter
@Setter
@NoArgsConstructor
public class CategoriesEntity {

    @UuidGenerator
    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;


    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private CategoriesKind kind;

}
