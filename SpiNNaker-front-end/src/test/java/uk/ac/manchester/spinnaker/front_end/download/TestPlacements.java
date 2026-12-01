/*
 * Copyright (c) 2018 The University of Manchester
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
package uk.ac.manchester.spinnaker.front_end.download;

import java.io.IOException;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static uk.ac.manchester.spinnaker.machine.bean.MapperFactory.createMapper;

import org.junit.jupiter.api.Test;

import uk.ac.manchester.spinnaker.front_end.download.request.Placement;
import uk.ac.manchester.spinnaker.front_end.download.request.Vertex;

public class TestPlacements {

    @Test
    public void testVertexJson() throws IOException {
        var data = TestPlacements.class.getResourceAsStream("/vertex.json");
        var fromJson = createMapper().readValue(data, Vertex.class);
        assertEquals(1612972372, fromJson.getBaseAddress());
    }

    @Test
    public void testPlacementJson() throws IOException {
        var data = TestPlacements.class.getResourceAsStream("/placement.json");
        var fromJson = createMapper().readValue(data, Placement.class);
        assertEquals(2, fromJson.getY());
    }

    @Test
    public void testSimpleJson() throws IOException {
        var data = TestPlacements.class.getResourceAsStream("/simple.json");
        var fromJson = createMapper().readValue(data, Placement.LIST);
        assertEquals(2, fromJson.size());
    }

}
