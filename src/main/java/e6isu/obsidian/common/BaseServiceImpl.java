package e6isu.obsidian.common;

import jakarta.persistence.EntityNotFoundException;
import java.util.List;

public abstract class BaseServiceImpl<T extends BaseEntity> implements BaseService<T> {

    private final BaseRepository<T> repository;
    private final Class<T> entityClass;

    protected BaseServiceImpl(BaseRepository<T> repository, Class<T> entityClass) {
        this.repository = repository;
        this.entityClass = entityClass;
    }

    @Override
    public T get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "%s with id %d not found".formatted(entityClass.getSimpleName(), id)));
    }

    @Override
    public T saveOrUpdate(T entity) {
        return repository.save(entity);
    }

    @Override
    public List<T> saveOrUpdate(List<T> entities) {
        return repository.saveAll(entities);
    }
}