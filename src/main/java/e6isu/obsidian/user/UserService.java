package e6isu.obsidian.user;

import e6isu.obsidian.common.BaseService;

public interface UserService extends BaseService<User> {

    User getByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}