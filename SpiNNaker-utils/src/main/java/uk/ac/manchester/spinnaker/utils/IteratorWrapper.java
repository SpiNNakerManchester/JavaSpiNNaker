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
import java.util.function.Function;

/**
 * Wraps an Iterable with a Function.
 */
public abstract class IteratorWrapper {
    IteratorWrapper() {
    }

    /**
     * Wraps an Iterable with a Function.
     *
     * @param mapiter Iterable to wrap
     * @param mapper Function to wrap with
     * @return Iterable after function is applied
     * @param <T> The type of the elements of the source iterable.
     * @param <U> The type of the elements of the created iterable.
     */
    public static <T, U> MappableIterable<U> wrap(MappableIterable<T> mapiter,
                                           Function<Iterator<T>, Iterator<U>> mapper) {
        return () -> {
            var srcit = mapiter.iterator();
            return mapper.apply(srcit);
        };
    }
}
