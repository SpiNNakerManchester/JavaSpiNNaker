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
package uk.ac.manchester.spinnaker.alloc.allocator;

import com.google.errorprone.annotations.concurrent.GuardedBy;
import uk.ac.manchester.spinnaker.utils.UsedInJavadocOnly;

import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.BiConsumer;


import static java.util.Objects.nonNull;

/**
 * A weak mapping from an ID to the epoch handles that care about it. Handles
 * will be removed when they get garbage collected.
 */
class EpochMap {
    /** The value in {@link #map} leaves. Shared. Unimportant. */
    private static final Object OBJ = new Object();

    /** A map from integers to weak sets of epochs. */
    @GuardedBy("this")
    private final Map<Integer, Map<Epochs.Epoch, Object>> map = new HashMap<>();

    synchronized boolean checkEmptyValues() {
        return map.entrySet().removeIf(entry -> entry.getValue().isEmpty());
    }

    void changed(int id) {
        var items = getSet(id);
        if (nonNull(items)) {
            synchronized (items) {
                for (var item : items) {
                    item.updateChanged(id);
                }
            }
        }
    }

    /**
     * Take the set of epochs for a particular ID.
     *
     * @param id
     *            The key into the map.
     * @return The removed set of epochs. Empty if the key is absent.
     */
    @UsedInJavadocOnly({
            BiConsumer.class, ConcurrentModificationException.class
    })
    private synchronized Set<Epochs.Epoch> getSet(Integer id) {
        var weakmap = map.get(id);
        if (weakmap == null) {
            return null;
        }
        // Copy the set here while still synchronized to avoid
        // ConcurrentModificationException when updated elsewhere.
        return Set.copyOf(weakmap.keySet());
    }

    synchronized void addAll(Epochs.Epoch epoch, List<Integer> ids) {
        for (var id : ids) {
            map.computeIfAbsent(id, key -> new WeakHashMap<>()).put(epoch, OBJ);
        }
    }

    @SuppressWarnings("GuardedBy")
    synchronized boolean containsAnyKey(Collection<Integer> ids) {
        return ids.stream().allMatch(map::containsKey);
    }

    synchronized Collection<Integer> getIds() {
        return map.keySet();
    }
}
