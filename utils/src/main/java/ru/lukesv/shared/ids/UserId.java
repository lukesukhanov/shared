package ru.lukesv.shared.ids;

import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

/**
 * ID пользователя.
 */
@SuperBuilder
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
@ToString(onlyExplicitlyIncluded = true)
public class UserId extends Id {
    //region Constructors

    private UserId(UUID value) {

        super(value);
    }

    //endregion
    //region Factories

    public static UserId of(UUID value) {

        return UserId.builder()
            .value(value)
            .build();
    }

    public static UserId of(WithUserId modelWithId) {

        return UserId.builder()
            .value(modelWithId.getUserId())
            .build();
    }

    //endregion
}
