package gr.aueb.cf.ttrpgfinder.model;

import gr.aueb.cf.ttrpgfinder.model.enums.GroupRole;
import gr.aueb.cf.ttrpgfinder.model.enums.RequestStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "join_requests")
@Getter
@Setter
@NoArgsConstructor
public class JoinRequest extends AbstractEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, updatable = false, columnDefinition = "BINARY(16)")
    private UUID uuid;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "game_group_id", nullable = false)
    private GameGroup gameGroup;

    @Enumerated(EnumType.STRING)
    @Column(name = "requested_role", nullable = false)
    private GroupRole requestedRole;

    @Enumerated(EnumType.STRING)
    @Column(name = "join_request_status", nullable = false)
    private RequestStatus joinRequestStatus = RequestStatus.PENDING;

    @PrePersist
    private void generateUuid() {
        if (uuid == null) {
            uuid = UUID.randomUUID();
        }
    }

    public boolean isPending() {
        return joinRequestStatus == RequestStatus.PENDING;
    }
}
