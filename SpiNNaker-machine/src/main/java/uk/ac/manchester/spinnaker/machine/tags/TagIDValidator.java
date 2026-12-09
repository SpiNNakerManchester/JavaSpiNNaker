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
package uk.ac.manchester.spinnaker.machine.tags;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import static java.util.Objects.isNull;

/**
 * Applies a constraint on a TagID.
 */
class TagIDValidator implements ConstraintValidator<TagID, Integer> {
    private static final int MAX_TAG = 7;

    private static final int MAX_EPHEMERAL = 15;

    private int min;

    private int max;

    @Override
    public void initialize(TagID annotation) {
        min = annotation.scamp() ? 0 : 1;
        max = annotation.ephemeral() ? MAX_EPHEMERAL : MAX_TAG;
    }

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        if (isNull(value)) {
            return true;
        }
        return (value >= min) && (value <= max);
    }
}

