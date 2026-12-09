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
package uk.ac.manchester.spinnaker.alloc.bmp;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import static java.lang.Integer.parseUnsignedInt;
import static java.util.Arrays.stream;
import static java.util.stream.Collectors.toList;
import static org.slf4j.LoggerFactory.getLogger;

@Component
class FirmwareDefinition {
    private static final Logger log = getLogger(FirmwareDefinition.class);

    @Value("classpath:bitfiles/manifest.properties")
    private Resource manifestLocation;

    /** The <em>ordered</em> list of firmware filenames from the manifest. */
    List<String> bitfileNames;

    /** Where to load each of the bitfiles from. */
    private final Map<String, Resource> bitFiles = new HashMap<>();

    /**
     * What the intended modification time of each of the bitfiles is. From the
     * manifest, because actual file modification times are broken.
     */
    private final Map<String, Integer> modTimes = new HashMap<>();

    @PostConstruct
    private void loadManifest() throws IOException {
        var props = new Properties();
        try (var is = manifestLocation.getInputStream()) {
            props.load(is);
        }
        bitfileNames = stream(props.getProperty("bitfiles").split(","))
                .map(String::strip).collect(toList());
        for (var f : bitfileNames) {
            modTimes.put(f, parseUnsignedInt(props.getProperty(f)));
            var r = manifestLocation.createRelative(f);
            try (var dummy = r.getInputStream()) {
                // We do this to check that the bit file is readable at all
                bitFiles.put(f, r);
                log.info("loaded firmware definition: {}", f);
            } catch (IOException e) {
                var fnf = new FileNotFoundException(
                        "failed to open bitfile resource: " + r);
                fnf.initCause(e);
                throw fnf;
            }
        }
    }

    Resource resource(String handle) {
        return bitFiles.get(handle);
    }

    int mtime(String handle) {
        return modTimes.get(handle);
    }

    void setManifestLocation(Resource manifestLocation) throws IOException {
        this.manifestLocation = manifestLocation;
        loadManifest();
    }
}
