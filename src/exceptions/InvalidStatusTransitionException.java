package exceptions;

/**
 *
 * @author Mostafa
 */
public class InvalidStatusTransitionException extends HospitalException{
    
    public InvalidStatusTransitionException(String message){
        super(message);
    } 
}
