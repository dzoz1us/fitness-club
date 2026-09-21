package ru.mirea.fitness.exception;

public class OperationCancelledException  extends RuntimeException{
    public OperationCancelledException(String message) {
        super(message);
    }
    
}
