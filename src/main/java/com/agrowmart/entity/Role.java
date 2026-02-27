package com.agrowmart.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "roles",
    indexes = {
        @Index(name = "idx_role_name", columnList = "name", unique = true),     // Fast lookup by role name
                 // Soft-delete filter
    }
)

public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "SMALLINT UNSIGNED")
    private Short id;

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    // Constructors
    public Role() {}

    public Role(String name) {
        this.name = name;
    }

    // Getters and Setters
    public Short getId() {
        return id;
    }

    public void setId(Short id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
