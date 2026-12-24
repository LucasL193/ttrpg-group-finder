package gr.aueb.cf.ttrpgfinder.model;

import gr.aueb.cf.ttrpgfinder.model.enums.GroupRole;
import gr.aueb.cf.ttrpgfinder.model.enums.RequestStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "invites")
@Getter
@Setter
@NoArgsConstructor
public class Invite extends AbstractEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter(AccessLevel.NONE)
    @Column(nullable = false, updatable = false, unique = true, columnDefinition = "BINARY(16)")
    private UUID uuid = UUID.randomUUID();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "game_group_id", nullable = false)
    private GameGroup gameGroup;

    @Enumerated(EnumType.STRING)
    @Column(name = "offered_role", nullable = false)
    private GroupRole offeredRole;

    @Enumerated(EnumType.STRING)
    @Column(name = "invite_status", nullable = false)
    private RequestStatus inviteStatus = RequestStatus.PENDING;

    public boolean isPending() {
        return inviteStatus == RequestStatus.PENDING;
    }
}
