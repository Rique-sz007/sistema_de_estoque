package exceptions;

public class ProductHasMovementsException extends RuntimeException {
    public ProductHasMovementsException(String message) {
        super(message);
    }
}
