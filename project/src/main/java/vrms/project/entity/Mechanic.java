package vrms.project.entity;



import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "mechanics")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Mechanic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false, unique = true)
    private String email;


    @Column(nullable = false, unique = true)
    private String phone;
    
    

    @Column(nullable = false)
    private String specialization;   // e.g. "Engine Repair", "General Service"

    private Integer experienceYears;

    private String address;

    @Column(nullable = false)
    @Builder.Default
    private boolean available = true;  // Is currently free to take job

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;     // Is employed / not removed

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "mechanic", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Booking> assignedBookings = new ArrayList<>();
}
