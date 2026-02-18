package com.company.varnaa;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ModelAndView handleGenericException(Exception ex, HttpServletRequest request, Model model) {
        ModelAndView mav = new ModelAndView();
        mav.addObject("errorMessage", "An unexpected error occurred: " + ex.getMessage());
        mav.addObject("errorDetails", ex.toString());
        mav.addObject("requestURL", request.getRequestURL());
        mav.addObject("timestamp", System.currentTimeMillis());
        mav.setViewName("error");
        return mav;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ModelAndView handleIllegalArgumentException(IllegalArgumentException ex, HttpServletRequest request) {
        ModelAndView mav = new ModelAndView();
        mav.addObject("errorMessage", "Invalid request: " + ex.getMessage());
        mav.addObject("requestURL", request.getRequestURL());
        mav.setViewName("error");
        return mav;
    }

    @ExceptionHandler(NumberFormatException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ModelAndView handleNumberFormatException(NumberFormatException ex, HttpServletRequest request) {
        ModelAndView mav = new ModelAndView();
        mav.addObject("errorMessage", "Invalid number format: " + ex.getMessage());
        mav.addObject("requestURL", request.getRequestURL());
        mav.setViewName("error");
        return mav;
    }
}
