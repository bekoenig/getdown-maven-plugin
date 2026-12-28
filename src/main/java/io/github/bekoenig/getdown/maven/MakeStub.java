/*
 * Copyright 2018-2019 rockfireredmoon
 * Copyright 2026 bekoenig
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.bekoenig.getdown.maven;

import org.apache.maven.artifact.Artifact;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;

/**
 * Make deployable Java apps.
 */
@Mojo(name = "stub")
public class MakeStub extends AbstractGetdownMojo {
    /**
     * The URL from which the client is downloaded.
     */
    @Parameter(required = true)
    private String appbase;

    /**
     * The directory in which files will be stored prior to processing.
     */
    @Parameter(defaultValue = "${project.build.directory}/getdown-stub", required = true)
    private File stubWorkDirectory;

    public void execute() throws MojoExecutionException {
        validateConfiguration();
        getLog().debug("using work directory " + stubWorkDirectory);
        Util.makeDirectoryIfNecessary(stubWorkDirectory);
        try {
            copyUIResources();
            makeConfigFile();
            copyGetdownClient();
        } catch (MojoExecutionException e) {
            throw e;
        } catch (Exception e) {
            throw new MojoExecutionException("Failure to run the plugin: ", e);
        }
    }

    protected File getWorkDirectory() {
        return stubWorkDirectory;
    }

    protected void copyGetdownClient() throws MojoExecutionException {
        getLog().info("Copying client jar");
        Artifact getdown = plugin.getArtifactMap().get("io.github.bekoenig.getdown:getdown-launcher");
        Util.copyFile(getdown.getFile(), new File(stubWorkDirectory, "getdown.jar"));
    }

    protected void makeConfigFile() throws FileNotFoundException {
        getLog().info("Making stub getdown.txt");
        try (PrintWriter writer = new PrintWriter(new File(stubWorkDirectory, "getdown.txt"))) {
            writer.println("# The URL from which the client is downloaded");
            writer.println(String.format("appbase = %s", appbase));
            writeRevalidatePolicy(writer);
            writer.println();
            writeUIConfiguration(writer);
            writer.println();
            writer.println("# Resources");
            writeUIResources(writer);
            writer.println();
            writeJavaConfiguration(writer);
            writeTrackingConfiguration(writer);
            writeMaxConcurrentDownloads(writer);
        }
    }
}
