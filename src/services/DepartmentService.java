package services;

import java.util.List;
import util.Validator;
import exceptions.EntityNotFoundException;
import exceptions.PersistenceException;
import exceptions.ValidationException;
import model.Department;
import storage.DataStorage;
import util.IdGenerator;

/**
 *
 * @author Mostafa
 */
public class DepartmentService {
    private DataStorage<Department> departmentStorage;
    private IdGenerator idGenerator;

    public DepartmentService(DataStorage<Department> departmentStorage, IdGenerator idGenerator) {
        this.departmentStorage = departmentStorage;
        this.idGenerator = idGenerator;
    }

    public Department addDepartment(String name) throws ValidationException, PersistenceException{
        checkFields(name);
        if (nameExists(name, null)) {
            throw new ValidationException("Department already exists: " + name);
        }
        Department department = new Department(name, idGenerator.next("Dept"));
        departmentStorage.save(department);
        return department;
    }

    public synchronized void editDepartment(Department department)
            throws EntityNotFoundException, ValidationException, PersistenceException {
        getDepartment(department.getId());
        checkFields(department.getName());
        if (nameExists(department.getName(), department.getId())) {
            throw new ValidationException("Department already exists: " + department.getName());
        }
        departmentStorage.save(department);
    }

    public Department getDepartment(String departmentId) throws EntityNotFoundException {
        Department department = departmentStorage.findById(departmentId);
        if (department == null) {
            throw new EntityNotFoundException("Department not found: " + departmentId);
        }
        return department;
    }

    public List<Department> getAllDepartments() {
        return departmentStorage.findAll();
    }

    public IdGenerator getIdGenerator() {
        return idGenerator;
    }

    private void checkFields(String name) throws ValidationException {
        if (!Validator.isNotBlank(name)) {
            throw new ValidationException("Department name cannot be empty");
        }
    }

    private boolean nameExists(String name, String ignoreId) {
        for (Department d : departmentStorage.findAll()) {
            if (d.getName().equalsIgnoreCase(name.trim()) && !d.getId().equals(ignoreId)) {
                return true;
            }
        }
        return false;
    }
}
