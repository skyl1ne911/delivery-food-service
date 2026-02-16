package com.project.deliveryfood.conrolleradvice;

import com.project.deliveryfood.dto.MenuDTO;
import com.project.deliveryfood.dto.RestaurantRequest;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdviceAdapter;

import java.lang.reflect.Type;


@RestControllerAdvice
public class RequestBodyHandler extends RequestBodyAdviceAdapter {

    @Override
    public boolean supports(MethodParameter methodParameter, Type targetType, Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public Object afterBodyRead(Object body, HttpInputMessage inputMessage, MethodParameter parameter, Type targetType, Class<? extends HttpMessageConverter<?>> converterType) {

        if (body instanceof RestaurantRequest req) {
            if (req.getPhone().length() > 20 || req.getPhone().length() < 11) {
                throw new IllegalArgumentException("Len of phone number must be between 11 and 20");
            }
        }
        if (body instanceof MenuDTO dto) {
            if (dto.getCookingTime() < 0) {
                throw new IllegalArgumentException("Cooking time can't be less then 0");
            }
        }

        return body;
    }
}
