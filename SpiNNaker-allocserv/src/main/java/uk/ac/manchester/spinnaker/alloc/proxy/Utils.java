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
package uk.ac.manchester.spinnaker.alloc.proxy;

import org.springframework.web.util.UriTemplate;

import java.net.URI;
import java.util.Optional;

import static java.lang.Integer.parseInt;

abstract class Utils {
    private Utils() {
    }

    /**
     * Match the template against the path of the URI and extract a field.
     *
     * @param template
     *            The template
     * @param uri
     *            The URI
     * @param key
     *            The name of the field to extract
     * @return The content of the field, if present. Otherwise
     *         {@link Optional#empty()}.
     */
    static Optional<String> getFieldFromTemplate(UriTemplate template,
                                                 URI uri, String key) {
        var templateResults = template.match(uri.getPath());
        if (templateResults == null) {
            return Optional.empty();
        }
        var val = templateResults.get(key);
        return Optional.ofNullable(val);
    }

    /**
     * Parse a string as a decimal integer.
     *
     * @param val
     *            The string to parse.
     * @return The integer, or {@link Optional#empty()} if the parse fails.
     */
    static Optional<Integer> parseInteger(String val) {
        try {
            return Optional.of(parseInt(val));
        } catch (NumberFormatException ignored) {
            // Do nothing here
        }
        return Optional.empty();
    }

    static boolean positive(int n) {
        return n > 0;
    }
}
