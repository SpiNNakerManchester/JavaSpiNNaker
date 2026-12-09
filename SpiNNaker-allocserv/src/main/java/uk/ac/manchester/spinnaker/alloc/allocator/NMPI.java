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

import uk.ac.manchester.spinnaker.alloc.SpallocProperties;
import uk.ac.manchester.spinnaker.alloc.nmpi.Job;
import uk.ac.manchester.spinnaker.alloc.nmpi.JobResourceUpdate;
import uk.ac.manchester.spinnaker.alloc.nmpi.NMPIv3API;
import uk.ac.manchester.spinnaker.alloc.nmpi.Project;
import uk.ac.manchester.spinnaker.alloc.nmpi.ResourceUsage;
import uk.ac.manchester.spinnaker.alloc.nmpi.SessionRequest;
import uk.ac.manchester.spinnaker.alloc.nmpi.SessionResponse;
import uk.ac.manchester.spinnaker.alloc.nmpi.SessionResourceUpdate;

import java.util.List;

/**
 * Wrapper round the proxy and its API key. Does a bit of wrapping and
 * unwrapping of arguments and results.
 */
final class NMPI {
    private final NMPIv3API proxy;

    private final String apiKey;

    private final String platform;

    NMPI(SpallocProperties.QuotaProperties quotaProps) {
        proxy = NMPIv3API.createClient(quotaProps.getNMPIUrl());
        apiKey = quotaProps.getNMPIApiKey();
        platform = quotaProps.getNMPIPlaform();
    }

    Job getJob(int jobId) {
        return proxy.getJob(apiKey, jobId);
    }

    void setJobResources(int jobId, ResourceUsage resources) {
        var wrapper = new JobResourceUpdate();
        wrapper.setResourceUsage(resources);
        proxy.setJobResources(apiKey, jobId, wrapper);
    }

    List<Project> getProjects(String status, String collab) {
        return proxy.getProjects(apiKey, status, collab);
    }

    SessionResponse createSession(String collab, String user) {
        var request = new SessionRequest();
        request.setCollab(collab);
        request.setHardwarePlatform(platform);
        request.setUserId(user);
        return proxy.createSession(apiKey, request);
    }

    void setSessionStatusAndResources(int sessionId, String status,
                                      ResourceUsage resources) {
        var wrapper = new SessionResourceUpdate();
        wrapper.setStatus(status);
        wrapper.setResourceUsage(resources);
        proxy.setSessionStatusAndResources(apiKey, sessionId, wrapper);
    }
}
