package gr.aueb.cf.ttrpgfinder.specification;

import gr.aueb.cf.ttrpgfinder.model.GameGroup;
import gr.aueb.cf.ttrpgfinder.model.GroupMember;
import gr.aueb.cf.ttrpgfinder.model.enums.GroupRole;
import gr.aueb.cf.ttrpgfinder.model.enums.SessionMode;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.util.Set;

public final class GameGroupSpecifications {

    private GameGroupSpecifications() {
    }

    public static Specification<GameGroup> hasGameSystem(Long gameSystemId) {
        return (root, query, cb) -> gameSystemId == null
                ? cb.conjunction()
                : cb.equal(root.get("gameSystem").get("id"), gameSystemId);
    }

    public static Specification<GameGroup> hasMode(SessionMode mode) {
        return (root, query, cb) -> mode == null
                ? cb.conjunction()
                : cb.equal(root.get("mode"), mode);
    }

    public static Specification<GameGroup> hasFreeSlot(Boolean hasFreeSlot) {
        return (root, query, cb) -> !Boolean.TRUE.equals(hasFreeSlot)
                ? cb.conjunction()
                : cb.lessThan(
                cb.size(root.<Set<GroupMember>>get("members")),
                root.<Integer>get("groupMemberLimit"));
    }

    public static Specification<GameGroup> needsGm(Boolean needsGm) {
        return (root, query, cb) -> {
            if (!Boolean.TRUE.equals(needsGm)) {
                return cb.conjunction();
            }

            Subquery<Long> gm = query.subquery(Long.class);
            Root<GroupMember> member = gm.from(GroupMember.class);
            gm.select(member.get("id"))
                    .where(
                            cb.equal(member.get("gameGroup"), root),
                            cb.equal(member.get("groupRole"), GroupRole.GM));

            return cb.and(
                    cb.not(cb.exists(gm)),
                    cb.lessThan(
                            cb.size(root.<Set<GroupMember>>get("members")),
                            root.<Integer>get("groupMemberLimit")));
        };
    }
}
