package ru.lukesv.shared.ids;

import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class IdTest {

    @Test
    @DisplayName("Методы equals(Object) и hashCode() соблюдают контракт")
    void equalsAndHashCode_contractFulfilled() {

        EqualsVerifier
            .forClass(Id.class)
            .withRedefinedSubclass(UserId.class)
            .verify();
    }
}
