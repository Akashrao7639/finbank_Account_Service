package com.finbank.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

@ControllerAdvice
public class GlobalExceptionHandler {



    @ExceptionHandler(CustomerNotFoundException.class)
    @ResponseBody
    public ResponseEntity<String> handleCustomerNotFound(CustomerNotFoundException ex){

        return   ResponseEntity
                 .status(HttpStatus.NOT_FOUND)
                 .body(ex.getMessage());
    }

    @ExceptionHandler(ServiceUnavailableException.class)
    @ResponseBody
    public ResponseEntity<String> handleServiceUnavailable(ServiceUnavailableException ex){

         return   ResponseEntity
                  .status(HttpStatus.SERVICE_UNAVAILABLE)
                  .body(ex.getMessage());

    }


    @ExceptionHandler(RuntimeException.class)
    @ResponseBody
    public String runtimeException(RuntimeException ex){

        return ex.getMessage();
    }



    /// Transactions Handling....


    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<String> handleAccountNotFound(AccountNotFoundException ex) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ex.getMessage());
    }

    @ExceptionHandler(InsufficientBalanceException.class)
    public ResponseEntity<String> handleInsufficientBalance(InsufficientBalanceException ex) {

        return ResponseEntity.badRequest()
                .body(ex.getMessage());
    }

    @ExceptionHandler(AccountInactiveException.class)
    public ResponseEntity<String> handleInactiveAccount(AccountInactiveException ex) {

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ex.getMessage());
    }


}
