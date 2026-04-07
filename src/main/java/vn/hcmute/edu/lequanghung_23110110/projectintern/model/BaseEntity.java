package vn.hcmute.edu.lequanghung_23110110.projectintern.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.io.Serializable;
import java.time.Instant;

@MappedSuperclass
@Getter
@Setter
public abstract class BaseEntity<T extends Serializable> implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "created_at", length = 255)
    @CreationTimestamp
    private Instant createdAt;

    @Column(name = "updated_at", length = 255)
    @UpdateTimestamp
    private Instant updatedAt;
}
