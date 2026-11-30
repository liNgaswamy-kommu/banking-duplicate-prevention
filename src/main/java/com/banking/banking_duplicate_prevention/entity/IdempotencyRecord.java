package com.banking.banking_duplicate_prevention.entity;

import com.banking.banking_duplicate_prevention.enums.IdempotencyStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "idempotency_records", uniqueConstraints = {
        @UniqueConstraint(name = "uk_customer_operation_key", columnNames = {
                "customer_id",
                "operation",
                "idempotency_key"
        })
})
@Getter
@Setter
@NoArgsConstructor
public class IdempotencyRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id",nullable = false)
    private Customer customer;

    @Column(nullable = false,length = 50)
    private String operation;

    @Column(name = "idempotency_key",nullable = false,length = 100)
    private String idempotencyKey;

    @Column(nullable = false,length = 64)
    private String requestHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length = 20)
    private IdempotencyStatus status;

    @Column(columnDefinition = "TEXT")
    private String responsePayload;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist(){
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate(){
        this.updatedAt = LocalDateTime.now();
    }
}
