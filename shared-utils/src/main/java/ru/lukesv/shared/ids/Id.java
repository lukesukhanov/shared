package ru.lukesv.shared.ids;

import java.util.UUID;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

/** ID. */
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@SuperBuilder
@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(onlyExplicitlyIncluded = true)
public abstract class Id {
  // region Fields

  /** Значение ID. */
  @EqualsAndHashCode.Include @ToString.Include @NonNull private final UUID value;

  // endregion
}
