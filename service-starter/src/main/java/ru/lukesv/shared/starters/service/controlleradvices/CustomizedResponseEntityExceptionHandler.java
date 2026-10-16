package ru.lukesv.shared.starters.service.controlleradvices;

import jakarta.validation.ConstraintViolationException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import ru.lukesv.shared.exceptions.OutdatedDataVersionException;
import ru.lukesv.shared.starters.service.codes.SharedServiceErrors;
import ru.lukesv.shared.starters.service.constants.SharedServiceErrorDataKeys;
import ru.lukesv.shared.starters.service.dtos.ServiceErrorResponseBodyDTO;
import ru.lukesv.shared.starters.service.exceptions.ServiceException;

import java.util.List;
import java.util.Map;

/**
 * Перехватчик исключений, вылетающих в методах контроллеров.
 */
@RestControllerAdvice
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
class CustomizedResponseEntityExceptionHandler extends ResponseEntityExceptionHandler {
    //region Dependencies

    private final MessageSource messageSource;

    //endregion
    //region Protected

    @Override
    protected ResponseEntity<Object> handleMissingServletRequestParameter(
        MissingServletRequestParameterException e,
        HttpHeaders headers,
        HttpStatusCode status,
        WebRequest request
    ) {
        String errorCode = SharedServiceErrors.REQUIRED_REQUEST_PARAMETER_NOT_SPECIFIED.getCode();
        String errorMessageKey = SharedServiceErrors.REQUIRED_REQUEST_PARAMETER_NOT_SPECIFIED.getMessageKey();
        String errorMessage = this.messageSource.getMessage(errorMessageKey, null, LocaleContextHolder.getLocale());

        ServiceErrorResponseBodyDTO responseBody =
            ServiceErrorResponseBodyDTO.of(
                errorCode,
                errorMessage,
                Map.of(SharedServiceErrorDataKeys.REQUEST_PARAMETER_NAME, e.getParameterName())
            );

        return handleExceptionInternal(e, responseBody, headers, HttpStatus.BAD_REQUEST, request);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
        MethodArgumentNotValidException e,
        HttpHeaders headers,
        HttpStatusCode status,
        WebRequest request
    ) {
        String errorCode = SharedServiceErrors.INCORRECT_REQUEST_PARAMETERS.getCode();
        String errorMessageKey = SharedServiceErrors.INCORRECT_REQUEST_PARAMETERS.getMessageKey();
        String errorMessage = this.messageSource.getMessage(errorMessageKey, null, LocaleContextHolder.getLocale());

        List<String> incorrectFields =
            e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getField)
                .toList();

        ServiceErrorResponseBodyDTO responseBody =
            ServiceErrorResponseBodyDTO.of(
                errorCode,
                errorMessage,
                Map.of(SharedServiceErrorDataKeys.REQUEST_PARAMETER_NAMES, StringUtils.join(incorrectFields))
            );

        return handleExceptionInternal(e, responseBody, headers, HttpStatus.BAD_REQUEST, request);
    }

    //endregion
    //region Exception handlers

    /**
     * Перехватывает исключения, связанные с некорректным форматом данных запроса.
     *
     * @param e Перехваченное исключение.
     * @param request Запрос.
     *
     * @return Тело ответа.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    ResponseEntity<Object> handleConstraintViolationException(ConstraintViolationException e, WebRequest request) {

        String errorCode = SharedServiceErrors.INCORRECT_REQUEST_FORMAT.getCode();
        String errorMessageKey = SharedServiceErrors.INCORRECT_REQUEST_FORMAT.getMessageKey();
        String errorMessage = this.messageSource.getMessage(errorMessageKey, null, LocaleContextHolder.getLocale());

        ServiceErrorResponseBodyDTO responseBody =
            ServiceErrorResponseBodyDTO.of(
                errorCode,
                errorMessage,
                Map.of(SharedServiceErrorDataKeys.ERROR_MESSAGE, e.getMessage())
            );

        return handleExceptionInternal(e, responseBody, null, HttpStatus.BAD_REQUEST, request);
    }

    /**
     * Перехватывает исключения, связанные с устаревшей версией данных.
     *
     * @param e Перехваченное исключение.
     * @param request Запрос.
     *
     * @return Тело ответа.
     */
    @ExceptionHandler(OutdatedDataVersionException.class)
    ResponseEntity<Object> handleOutdatedDataException(OutdatedDataVersionException e, WebRequest request) {

        String errorCode = SharedServiceErrors.OUTDATED_DATA_VERSION.getCode();
        String errorMessageKey = SharedServiceErrors.OUTDATED_DATA_VERSION.getMessageKey();
        String errorMessage = this.messageSource.getMessage(errorMessageKey, null, LocaleContextHolder.getLocale());

        ServiceErrorResponseBodyDTO responseBody = ServiceErrorResponseBodyDTO.of(errorCode, errorMessage);

        return handleExceptionInternal(e, responseBody, null, HttpStatus.BAD_REQUEST, request);
    }

    /**
     * Перехватывает исключения, связанные с бизнес логикой.
     *
     * @param e Перехваченное исключение.
     * @param request Запрос.
     *
     * @return Тело ответа.
     */
    @ExceptionHandler(ServiceException.class)
    ResponseEntity<Object> handleBusinessLogicException(ServiceException e, WebRequest request) {

        String errorMessageKey = e.getServiceError().getMessageKey();
        String errorMessage = this.messageSource.getMessage(errorMessageKey, null, LocaleContextHolder.getLocale());

        ServiceErrorResponseBodyDTO responseBody = ServiceErrorResponseBodyDTO.of(e, errorMessage);

        return handleExceptionInternal(e, responseBody, null, HttpStatus.valueOf(e.getHttpStatus()), request);
    }

    //endregion
}
