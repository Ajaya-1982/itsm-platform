package com.itsm.common.model;

import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * A sealed monad that represents either a successful outcome or a failure.
 * <p>
 * This is the common-kernel's lightweight alternative to checked exceptions
 * and {@link Optional} — it carries error details so callers can choose
 * between throwing, mapping, or handling gracefully.
 * </p>
 *
 * <pre>{@code
 *   Result<User> user = userService.findById(id);
 *   String display = user.map(User::fullName).getOrElse("Unknown");
 * }</pre>
 *
 * @param <T> the payload type on success
 */
public sealed interface Result<T> permits Result.Success, Result.Failure {

    // -------------------------------------------------------------------
    // Concrete implementations
    // -------------------------------------------------------------------

    /**
     * Successful outcome carrying a payload.
     */
    record Success<T>(T data) implements Result<T> {

        public Success {
            Objects.requireNonNull(data, "success data must not be null");
        }

        @Override
        public boolean isSuccess() { return true; }

        @Override
        public boolean isFailure() { return false; }

        @Override
        public T getOrNull() { return data; }

        @Override
        public T getOrElse(T defaultValue) { return data; }

        @Override
        public <U> Result<U> map(Function<? super T, ? extends U> mapper) {
            return Result.success(mapper.apply(data));
        }

        @Override
        public <U> Result<U> flatMap(Function<? super T, Result<U>> mapper) {
            return mapper.apply(data);
        }

        @Override
        public Result<T> ifSuccess(Consumer<? super T> consumer) {
            consumer.accept(data);
            return this;
        }

        @Override
        public Result<T> ifFailure(Consumer<Result.Failure<T>> consumer) {
            return this;
        }
    }

    /**
     * Failed outcome with an error message and optional detail list.
     */
    record Failure<T>(String error, List<String> errors) implements Result<T> {

        public Failure {
            Objects.requireNonNull(error, "error message must not be null");
            errors = errors == null
                    ? Collections.emptyList()
                    : List.copyOf(errors);
        }

        public Failure(String error) {
            this(error, Collections.emptyList());
        }

        @Override
        public boolean isSuccess() { return false; }

        @Override
        public boolean isFailure() { return true; }

        @Override
        public T getOrNull() { return null; }

        @Override
        public T getOrElse(T defaultValue) { return defaultValue; }

        @Override
        @SuppressWarnings("unchecked")
        public <U> Result<U> map(Function<? super T, ? extends U> mapper) {
            return (Result<U>) this;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <U> Result<U> flatMap(Function<? super T, Result<U>> mapper) {
            return (Result<U>) this;
        }

        @Override
        public Result<T> ifSuccess(Consumer<? super T> consumer) {
            return this;
        }

        @Override
        public Result<T> ifFailure(Consumer<Result.Failure<T>> consumer) {
            consumer.accept(this);
            return this;
        }
    }

    // -------------------------------------------------------------------
    // Static factories
    // -------------------------------------------------------------------

    static <T> Result<T> success(T data) {
        return new Success<>(data);
    }

    static <T> Result<T> failure(String error) {
        return new Failure<>(error);
    }

    static <T> Result<T> failure(String error, List<String> errors) {
        return new Failure<>(error, errors);
    }

    // -------------------------------------------------------------------
    // Instance methods (default implementations dispatch via records)
    // -------------------------------------------------------------------

    boolean isSuccess();

    boolean isFailure();

    /**
     * Returns the success payload or {@code null} on failure.
     */
    T getOrNull();

    /**
     * Returns the success payload or the given fallback on failure.
     */
    T getOrElse(T defaultValue);

    /**
     * Returns the success payload or throws.
     *
     * @throws NoSuchElementException if this result is a failure
     */
    default T getOrThrow() {
        if (isFailure()) {
            Failure<T> f = (Failure<T>) this;
            throw new NoSuchElementException(
                    "Result is failure: " + f.error());
        }
        return getOrNull();
    }

    /**
     * Transforms the payload when successful; short-circuits on failure.
     */
    <U> Result<U> map(Function<? super T, ? extends U> mapper);

    /**
     * Chains another Result-bearing operation when successful.
     */
    <U> Result<U> flatMap(Function<? super T, Result<U>> mapper);

    /**
     * Invokes the consumer when successful and returns {@code this}.
     */
    Result<T> ifSuccess(Consumer<? super T> consumer);

    /**
     * Invokes the consumer when a failure and returns {@code this}.
     */
    Result<T> ifFailure(Consumer<Result.Failure<T>> consumer);

    /**
     * Convenience: converts to an {@link Optional} wrapping the success payload.
     */
    default Optional<T> toOptional() {
        return isSuccess() ? Optional.ofNullable(getOrNull()) : Optional.empty();
    }
}
