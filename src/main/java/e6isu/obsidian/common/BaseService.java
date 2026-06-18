package e6isu.obsidian.common;

import java.util.List;

public interface BaseService<T extends BaseEntity> {

    T get(Long id);

    T saveOrUpdate(T entity);

    List<T> saveOrUpdate(List<T> entities);
}