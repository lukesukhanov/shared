package ru.lukesv.shared.ids;

import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class UserIdTest {

    @Test
    @DisplayName("Методы equals(Object) и hashCode() соблюдают контракт")
    void equalsAndHashCode_contractFulfilled() {

        EqualsVerifier
            .forClass(UserId.class)
            .withRedefinedSuperclass()
            .verify();
    }
}
