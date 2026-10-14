package ru.lukesv.shared.ids;

import jakarta.annotation.Nonnull;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

/**
 * ID.
 */
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@SuperBuilder
@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(onlyExplicitlyIncluded = true)
public class Id {
    //region Fields

    /**
     * Значение ID.
     */
    @Nonnull
    @EqualsAndHashCode.Include
    @ToString.Include
    private final UUID value;

    //endregion
}
