package org.arlanto.retry;

@FunctionalInterface
public interface RetryableTask<T> {
    T execute() throws Exception;
}
