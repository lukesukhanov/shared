package ru.lukesv.shared.ids;

import java.util.Objects;
import java.util.UUID;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

/** ID пользователя. */
@SuperBuilder
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
@ToString(onlyExplicitlyIncluded = true, callSuper = true)
public final class UserId extends Id {
  // region Factories

  public static UserId of(WithUserId modelWithUserId) {
    Objects.requireNonNull(modelWithUserId, "modelWithUserId");
    return of(modelWithUserId.getUserId());
  }

  public static UserId of(UUID value) {
    Objects.requireNonNull(value, "value");
    return builder().value(value).build();
  }

  // endregion
}
