package storage;

import exceptions.PersistenceException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import model.Identifiable;

/**
 *
 * @author Mostafa
 */
public class FileDataStore<T extends Identifiable & Serializable> implements DataStorage<T> {
    private final String filePath;
    private final Map<String, T> items = new LinkedHashMap<>();
    private String loadError = null;

    public FileDataStore(String filePath) {
        this.filePath = filePath;
        load();
    }

    @SuppressWarnings("unchecked")
    private void load() {
        File file = new File(filePath);
        if (!file.exists()) {
            return;
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            items.putAll((Map<String, T>) in.readObject());
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            items.clear();
            loadError = "Failed to load data from file: " + e.getMessage();

            File backup = new File(filePath + ".corrupted");
            file.renameTo(backup);
            System.err.println("Data file is corrupted. Renamed to: " + backup.getName());
        } 
    }

    public String getLoadError() {
        return loadError;
    }

        @Override
    public synchronized void save(T entity) throws PersistenceException {
        T existing = items.get(entity.getId());
        items.put(entity.getId(), entity);
        try {
            writeToFile();
        } catch (PersistenceException e) {
            if (existing == null) {
                items.remove(entity.getId());
            } else {
                items.put(entity.getId(), existing);
            }
            throw e;
        }
    }

    @Override
    public synchronized void delete(String id) throws PersistenceException {
        T existing = items.remove(id);
        if (existing == null) {
            return;
        }
        try {
            writeToFile();
        } catch (PersistenceException e) {
            items.put(id, existing);
            throw e;
        }
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(items.values());
    }

    @Override
    public T findById(String id) {
        return items.get(id);
    }

    private void writeToFile() throws PersistenceException {
        File file = new File(filePath);
        File temp = new File(filePath + ".tmp");
        try {
            if (file.getParentFile() != null) {
                file.getParentFile().mkdirs();
            }
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(temp))) {
                out.writeObject(items);
            }
            Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            temp.delete();
            throw new PersistenceException("Could not save the data to " + filePath, e);
        }
    }
}
