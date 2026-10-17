package ru.lukesv.shared.ids;

import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Test;

/**
 * Тесты для класса {@link UserId}.
 */
class UserIdTest {

    /**
     * Проверяет корректность методов {@link UserId#equals(Object)} и {@link UserId#hashCode()}.
     */
    @Test
    void equalsAndHasCodeContract() {

        EqualsVerifier
            .forClass(UserId.class)
            .withRedefinedSuperclass()
            .verify();
    }
}
