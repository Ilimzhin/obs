package e6isu.obsidian.user;

import e6isu.obsidian.common.BaseRepository;
import java.util.Optional;

public interface UserRepository extends BaseRepository<User> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}