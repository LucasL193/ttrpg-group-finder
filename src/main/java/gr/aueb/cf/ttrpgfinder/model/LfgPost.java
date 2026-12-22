package gr.aueb.cf.ttrpgfinder.model;

import gr.aueb.cf.ttrpgfinder.model.enums.Experience;
import gr.aueb.cf.ttrpgfinder.model.enums.GameFrequency;
import gr.aueb.cf.ttrpgfinder.model.enums.LfgRole;
import gr.aueb.cf.ttrpgfinder.model.enums.SessionMode;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.DayOfWeek;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "lfg_posts")
@Getter
@Setter
@NoArgsConstructor
public class LfgPost extends AbstractEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter(AccessLevel.NONE)
    @Column(nullable = false, updatable = false, unique = true, columnDefinition = "BINARY(16)")
    private UUID uuid = UUID.randomUUID();

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GameFrequency gameFrequency;

    @Enumerated(EnumType.STRING)
    private Experience experience;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LfgRole lfgRole;

    @Column(nullable = false)
    private ZoneId timezone;

    @Column(length = 2000)
    private String description;

    private String location;

    @ElementCollection
    @CollectionTable(name = "lfg_post_modes",
            joinColumns = @JoinColumn(name = "lfg_post_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "session_mode", nullable = false)
    private Set<SessionMode> modes = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "lfg_post_days",
            joinColumns = @JoinColumn(name = "lfg_post_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "day_of_week", nullable = false)
    private Set<DayOfWeek> days = new HashSet<>();

    @ManyToMany
    @JoinTable(name = "lfg_post_systems",
            joinColumns = @JoinColumn(name = "lfg_post_id"),
            inverseJoinColumns = @JoinColumn(name = "game_system_id"))
    private Set<GameSystem> gameSystems = new HashSet<>();
}
