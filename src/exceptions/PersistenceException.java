package exceptions;

/**
 *
 * @author Mostafa
 */
public class PersistenceException extends HospitalException {

    public PersistenceException(String message){
        super(message);
    } 

    public PersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
