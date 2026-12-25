package gr.aueb.cf.ttrpgfinder.model;

import gr.aueb.cf.ttrpgfinder.model.enums.GameFrequency;
import gr.aueb.cf.ttrpgfinder.model.enums.GroupRole;
import gr.aueb.cf.ttrpgfinder.model.enums.SessionMode;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.Optional;

@Entity
@Table(name = "game_groups")
@Getter
@Setter
@NoArgsConstructor
public class GameGroup extends AbstractEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter(AccessLevel.NONE)
    @Column(nullable = false, updatable = false, unique = true, columnDefinition = "BINARY(16)")
    private UUID uuid = UUID.randomUUID();

    @Column(nullable = false, length = 255)
    private String groupName;

    @Column(nullable = false)
    private int groupMemberLimit;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false)
    private LocalTime time;

    @Column(nullable = false)
    private ZoneId timezone;

    @ElementCollection
    @CollectionTable(name = "game_group_days",
            joinColumns = @JoinColumn(name = "game_group_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "day_of_week", nullable = false)
    private Set<DayOfWeek> day = new HashSet<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GameFrequency gameFrequency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SessionMode mode;

    private String location;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "game_system_id", nullable = false)
    private GameSystem gameSystem;

    @OneToMany(mappedBy = "gameGroup", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<GroupMember> members = new HashSet<>();

    public void addMember(GroupMember member) {
        members.add(member);
        member.setGameGroup(this);
    }

    public Optional<GroupMember> findMember(User user) {
        return members.stream()
                .filter(m -> m.getUser().getId().equals(user.getId()))
                .findFirst();
    }

    public void removeMember(GroupMember member) {
        members.remove(member);
    }

    public boolean isFull() {
        return members.size() >= groupMemberLimit;
    }

    public boolean hasGm() {
        return members.stream().anyMatch(m -> m.getGroupRole() == GroupRole.GM);
    }

    public boolean isOwnedBy(User user) {
        return owner.getId().equals(user.getId());
    }
}
