package gr.aueb.cf.ttrpgfinder.specification;

import gr.aueb.cf.ttrpgfinder.model.LfgPost;
import gr.aueb.cf.ttrpgfinder.model.enums.LfgRole;
import gr.aueb.cf.ttrpgfinder.model.enums.SessionMode;
import org.springframework.data.jpa.domain.Specification;

import java.util.Set;

public final class LfgPostSpecifications {

    private LfgPostSpecifications() {
    }

    public static Specification<LfgPost> hasGameSystem(Long gameSystemId) {
        return (root, query, cb) -> gameSystemId == null
                ? cb.conjunction()
                : cb.equal(root.join("gameSystems").get("id"), gameSystemId);
    }

    public static Specification<LfgPost> hasMode(SessionMode mode) {
        return (root, query, cb) -> mode == null
                ? cb.conjunction()
                : cb.isMember(mode, root.<Set<SessionMode>>get("modes"));
    }

    public static Specification<LfgPost> hasLfgRole(LfgRole lfgRole) {
        return (root, query, cb) -> lfgRole == null
                ? cb.conjunction()
                : root.get("lfgRole").in(lfgRole, LfgRole.EITHER);
    }
}