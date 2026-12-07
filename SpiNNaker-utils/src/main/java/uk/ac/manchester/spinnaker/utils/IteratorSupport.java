/*
 * Copyright (c) 2026 The University of Manchester
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package uk.ac.manchester.spinnaker.utils;

import java.util.Iterator;
import java.util.NoSuchElementException;

import static java.util.Objects.nonNull;

/**
 * An interlocked generator that handles feeding values out of itself.
 *
 * @param <T>
 *            The type of values in the iterator.
 */
abstract class IteratorSupport<T> implements Iterator<T> {
    /**
     * The current value.
     */
    private T value;

    @Override
    public boolean hasNext() {
        if (nonNull(value)) {
            return true;
        }
        value = generateNext();
        return nonNull(value);
    }

    /**
     * Generate the next value in the sequence, if there is one.
     *
     * @return The generated value, or {@code null} if there is no such value.
     */
    abstract T generateNext();

    @Override
    public T next() {
        var val = value;
        value = null;
        if (nonNull(val)) {
            return val;
        }
        throw new NoSuchElementException("no such element");
    }
}
