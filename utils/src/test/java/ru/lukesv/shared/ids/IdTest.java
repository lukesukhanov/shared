package ru.lukesv.shared.ids;

import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Test;

class IdTest {

    @Test
    void equalsContract() {
        EqualsVerifier
            .forClass(Id.class)
            .withRedefinedSubclass(UserId.class)
            .verify();
    }
}
