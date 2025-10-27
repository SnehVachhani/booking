package com.glyphit.booking.model;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.OffsetDateTime;

@MappedSuperclass
@Getter
@Setter
public abstract class SoftDeleteBase {
    @Column(name = "deleted", nullable = false)
    protected boolean deleted = false;

    @Column(name = "deleted_at")
    protected Instant deletedAt;

    @Version
    @Column(name = "version", nullable = false)
    protected Long version= 0L;

    @CreationTimestamp
    @Column(updatable = false, nullable = false)
    private Instant createdAt  = Instant.now();

    @CreationTimestamp
    private Instant updatedAt;
}
