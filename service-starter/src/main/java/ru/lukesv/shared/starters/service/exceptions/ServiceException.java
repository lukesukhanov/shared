package ru.lukesv.shared.starters.service.exceptions;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import lombok.Getter;
import ru.lukesv.shared.starters.service.codes.ServiceError;

import java.util.Map;

/**
 * Исключение, связанное с сервисной ошибкой.
 */
@Getter
public final class ServiceException extends RuntimeException {
    //region Fields

    /**
     * Код http запроса.
     */
    private final int httpStatus;

    /**
     * Сервисная ошибка.
     */
    @Nonnull
    private final ServiceError serviceError;

    /**
     * Данные ошибки.
     */
    @Nullable
    private final Map<String, Object> errorData;

    //endregion
    //region Constructors

    public ServiceException(int httpStatus, ServiceError serviceError) {

        this(httpStatus, serviceError, null);
    }

    public ServiceException(
        int httpStatus,
        ServiceError serviceError,
        @Nullable Map<String, Object> errorData
    ) {
        super(serviceError.getMessageKey());

        this.httpStatus = httpStatus;
        this.serviceError = serviceError;
        this.errorData = errorData;
    }

    //endregion
}
