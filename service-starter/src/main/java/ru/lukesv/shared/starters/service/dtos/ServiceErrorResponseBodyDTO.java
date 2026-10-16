package ru.lukesv.shared.starters.service.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import ru.lukesv.shared.starters.service.exceptions.ServiceException;

import java.util.Map;

/**
 * Тело ответа с сервисной ошибкой.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(access = AccessLevel.PRIVATE)
@Getter
public class ServiceErrorResponseBodyDTO {
    //region Fields

    /**
     * Код ошибки.
     */
    @Nonnull
    private final String errorCode;

    /**
     * Текст ошибки.
     */
    @Nonnull
    private final String errorMessage;

    /**
     * Данные ошибки.
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Nullable
    private final Map<String, Object> errorData;

    //endregion
    //region Factories

    public static ServiceErrorResponseBodyDTO of(ServiceException serviceException, String errorMessage) {

        return ServiceErrorResponseBodyDTO.builder()
            .errorCode(serviceException.getServiceError().getCode())
            .errorMessage(errorMessage)
            .errorData(serviceException.getErrorData())
            .build();
    }

    public static ServiceErrorResponseBodyDTO of(String errorCode, String errorMessage) {

        return ServiceErrorResponseBodyDTO.of(errorCode, errorMessage, null);
    }

    public static ServiceErrorResponseBodyDTO of(
        String errorCode,
        String errorMessage,
        Map<String, Object> errorData
    ) {
        return ServiceErrorResponseBodyDTO.builder()
            .errorCode(errorCode)
            .errorMessage(errorMessage)
            .errorData(errorData)
            .build();
    }

    //endregion
}
