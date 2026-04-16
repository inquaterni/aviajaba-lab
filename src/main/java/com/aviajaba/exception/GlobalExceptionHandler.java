package com.aviajaba.exception;

import org.springframework.dao.DataAccessException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({Exception.class, DataAccessException.class, IllegalArgumentException.class})
    public String handleException(Exception ex, Model model) {
        // Suppress raw string passing of the stack trace or full error messages if needed.
        // Return a friendly message in UI.
        model.addAttribute("errorMessage", "Помилка в опрацюванні запиту");
        model.addAttribute("errorDetail", "Виникла помилка під час виконання вашого запиту.");
        
        return "custom-error";
    }
}
