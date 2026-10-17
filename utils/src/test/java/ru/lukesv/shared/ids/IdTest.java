package ru.lukesv.shared.ids;

import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Test;

/**
 * Тесты для класса {@link Id}.
 */
class IdTest {

    /**
     * Проверяет корректность методов {@link Id#equals(Object)} и {@link Id#hashCode()}.
     */
    @Test
    void equalsAndHasCodeContract() {

        EqualsVerifier
            .forClass(Id.class)
            .withRedefinedSubclass(UserId.class)
            .verify();
    }
}
