package storage;

import java.util.List;
import model.Identifiable;

/**
 *
 * @author Mostafa
 */
public interface DataStore<T extends Identifiable>{
    void save(T entity);
    void delete(String id);
    List<T> findAll();
    T findById(String id);
}
