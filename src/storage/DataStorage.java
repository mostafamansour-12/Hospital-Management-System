package storage;

import java.util.List;
import exceptions.PersistenceException;
import model.Identifiable;

/**
 *
 * @author Mostafa
 */
public interface DataStorage<T extends Identifiable>{
    void save(T entity) throws PersistenceException;
    void delete(String id) throws PersistenceException;
    List<T> findAll();
    T findById(String id);
}
