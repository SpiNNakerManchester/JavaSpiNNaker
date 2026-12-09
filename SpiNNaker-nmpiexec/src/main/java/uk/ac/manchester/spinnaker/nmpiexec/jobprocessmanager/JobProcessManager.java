/*
 * Copyright (c) 2014 The University of Manchester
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
package uk.ac.manchester.spinnaker.nmpiexec.jobprocessmanager;

import static java.lang.System.exit;
import java.io.IOException;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Manages a running job process. This is run as a separate process from the
 * command line, and it assumes input is passed via {@link System#in}.
 */
@SpringBootApplication
public class JobProcessManager implements CommandLineRunner {
    /**
     * The main method.
     *
     * @param args
     *            Program arguments.
     */
    public static void main(String[] args) {
        SpringApplication.run(JobProcessManager.class, args);
    }

    /**
     * How to run a Job Process Manager. This is the execution entry point for
     * this Maven module.
     *
     * @param args
     *            The command line arguments.
     * @throws IOException
     *            If an authentication token can't be read.
     * @throws IllegalArgumentException
     *            If an unrecognized argument is found.
     */
    public void run(String... args) throws IOException {
        String serverUrl = null;
        boolean deleteOnExit = false;
        boolean isLocal = false;
        String executerId = null;
        boolean liveUploadOutput = false;
        boolean requestMachine = false;

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--serverUrl" :
                    serverUrl = args[++i];
                    break;
                case "--executerId" :
                    executerId = args[++i];
                    break;
                case "--deleteOnExit" :
                    deleteOnExit = true;
                    break;
                case "--local" :
                    isLocal = true;
                    break;
                case "--liveUploadOutput" :
                    liveUploadOutput = true;
                    break;
                case "--requestMachine" :
                    requestMachine = true;
                    break;
                default :
                    throw new IllegalArgumentException(
                            "unknown option: " + args[i]);
            }
        }

        new JobProcessRunner(serverUrl, deleteOnExit, isLocal, executerId,
                liveUploadOutput, requestMachine).runJob();
        exit(0);
    }
}





