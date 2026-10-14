package ru.lukesv.shared.exceptions;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import lombok.Getter;
import ru.lukesv.shared.codes.error.BusinessError;

import java.util.Map;

/**
 * Исключение, связанное с бизнес-логикой.
 */
@Getter
public final class BusinessException extends RuntimeException {
    //region Fields

    /**
     * Код http запроса.
     */
    private final int httpStatus;

    /**
     * Ошибка бизнес-логики.
     */
    @Nonnull
    private final BusinessError businessError;

    /**
     * Данные ошибки.
     */
    @Nullable
    private final Map<String, Object> errorData;

    //endregion
    //region Constructors

    public BusinessException(int httpStatus, BusinessError businessError) {

        this(httpStatus, businessError, null);
    }

    public BusinessException(
        int httpStatus,
        BusinessError businessError,
        @Nullable Map<String, Object> errorData
    ) {
        super(businessError.getMessageKey());

        this.httpStatus = httpStatus;
        this.businessError = businessError;
        this.errorData = errorData;
    }

    //endregion
}
