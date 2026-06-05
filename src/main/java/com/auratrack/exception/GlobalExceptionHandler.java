package com.auratrack.exception;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
@ControllerAdvice @Slf4j
public class GlobalExceptionHandler {
    @ExceptionHandler(NotFoundException.class)
    public String notFound(NotFoundException ex, Model m) {
        m.addAttribute("errorTitle","Not Found"); m.addAttribute("errorMsg", ex.getMessage()); return "error/error";
    }
    @ExceptionHandler(BusinessException.class)
    public String business(BusinessException ex, Model m) {
        m.addAttribute("errorTitle","Request Failed"); m.addAttribute("errorMsg", ex.getMessage()); return "error/error";
    }
    @ExceptionHandler(Exception.class)
    public String general(Exception ex, Model m) {
        log.error("Unhandled exception", ex);
        m.addAttribute("errorTitle","Internal Error"); m.addAttribute("errorMsg","An unexpected error occurred. Please try again."); return "error/error";
    }
}
