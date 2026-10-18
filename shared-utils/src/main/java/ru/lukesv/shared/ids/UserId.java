package ru.lukesv.shared.ids;

import java.util.Objects;
import java.util.UUID;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.jspecify.annotations.Nullable;

/** ID пользователя. */
@SuperBuilder
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
@ToString(onlyExplicitlyIncluded = true, callSuper = true)
public final class UserId extends Id {
  // region Factories

  public static UserId of(@Nullable UUID value) {
    Objects.requireNonNull(value, "value");
    return UserId.builder().value(value).build();
  }

  public static UserId of(@Nullable WithUserId modelWithId) {
    Objects.requireNonNull(modelWithId, "modelWithId");
    return UserId.builder().value(modelWithId.getUserId()).build();
  }

  // endregion
}
