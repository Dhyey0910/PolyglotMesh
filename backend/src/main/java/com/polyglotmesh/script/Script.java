package com.polyglotmesh.script;

import com.polyglotmesh.model.Language;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;

/** A polyglot script saved from the IDE. */
@Entity
@Table(name = "scripts")
public class Script {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Language language;

    @Column(nullable = false, length = 20000)
    private String code;

    @Column(nullable = false)
    private Instant updatedAt;

    protected Script() {
        // required by JPA
    }

    public Script(String name, Language language, String code) {
        this.name = name;
        this.language = language;
        this.code = code;
    }

    @PrePersist
    @PreUpdate
    void touch() {
        this.updatedAt = Instant.now();
    }

    public void update(String name, Language language, String code) {
        this.name = name;
        this.language = language;
        this.code = code;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Language getLanguage() {
        return language;
    }

    public String getCode() {
        return code;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
