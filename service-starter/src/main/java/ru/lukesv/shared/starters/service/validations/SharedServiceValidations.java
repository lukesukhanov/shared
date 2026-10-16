package ru.lukesv.shared.starters.service.validations;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import ru.lukesv.shared.starters.service.codes.SharedServiceErrors;
import ru.lukesv.shared.starters.service.constants.SharedServiceErrorDataKeys;
import ru.lukesv.shared.starters.service.exceptions.ServiceException;

import java.util.Map;

/**
 * Общие сервисные валидации.
 */
@Service
public class SharedServiceValidations {
    //region Request params

    /**
     * Проверяет, что переданная версия данных не устарела.
     *
     * @param actualVersion Актуальная версия данных.
     * @param specifiedVersion Переданная версия данных.
     *
     * @throws ServiceException В случае ошибки валидации.
     */
    public void requireNotOutdatedVersion(long actualVersion, long specifiedVersion) {

        if (specifiedVersion != actualVersion) {

            throw new ServiceException(
                HttpStatus.BAD_REQUEST.value(),
                SharedServiceErrors.OUTDATED_DATA_VERSION
            );
        }
    }

    /**
     * Проверяет, что значение указанного параметра не является строкой из одних пробельных символов.
     *
     * @param paramName Название параметра.
     * @param paramValue Значение параметра.
     *
     * @throws ServiceException В случае ошибки валидации.
     */
    public void requireNotBlankRequestParam(String paramName, String paramValue) {

        if (paramValue == null || paramValue.isBlank()) {

            throw new ServiceException(
                HttpStatus.BAD_REQUEST.value(),
                SharedServiceErrors.BLANK_STRING_PARAMETER,
                Map.of(SharedServiceErrorDataKeys.REQUEST_PARAMETER_NAME, paramName)
            );
        }
    }

    //endregion
}
