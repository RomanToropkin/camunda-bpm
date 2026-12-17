/*
 * Copyright Camunda Services GmbH and/or licensed to Camunda Services GmbH
 * under one or more contributor license agreements. See the NOTICE file
 * distributed with this work for additional information regarding copyright
 * ownership. Camunda licenses this file to you under the Apache License,
 * Version 2.0; you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.camunda.bpm.quarkus.engine.test;

import io.quarkus.bootstrap.app.AdditionalDependency;
import io.quarkus.bootstrap.app.QuarkusBootstrap;
import io.quarkus.test.QuarkusExtensionTest;
import java.net.URISyntaxException;
import java.nio.file.Path;
import org.camunda.bpm.engine.ProcessEngine;
import org.camunda.bpm.impl.juel.jakarta.el.ExpressionFactory;
import org.camunda.bpm.quarkus.engine.extension.QuarkusProcessEngineConfiguration;
import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;

import static org.assertj.core.api.Assertions.assertThat;

public class ConfigurableProcessEngineTest {

  @RegisterExtension
  static final QuarkusExtensionTest unitTest = new QuarkusExtensionTest()
      .addBootstrapCustomizer(ConfigurableProcessEngineTest::addShadedJuelJar)
      .setArchiveProducer(() -> ShrinkWrap.create(JavaArchive.class)
                                    .addClass(MyConfig.class))
      .withConfigurationResource("application.properties");

  /**
   * Quarkus test bootstrap resolves workspace modules from their unshaded {@code target/classes}
   * directory. The {@code camunda-juel} artifact is shaded and relocates the Jakarta EL API, so the
   * shaded archive has to take precedence over the workspace classes.
   */
  public static void addShadedJuelJar(QuarkusBootstrap.Builder builder) {
    try {
      Path juelJar = Path.of(ExpressionFactory.class.getProtectionDomain().getCodeSource().getLocation().toURI());
      builder.addAdditionalApplicationArchive(new AdditionalDependency(juelJar, false, false));
    } catch (URISyntaxException e) {
      throw new IllegalStateException("Failed to locate shaded camunda-juel archive", e);
    }
  }

  @ApplicationScoped
  static class MyConfig {

    @Produces
    public QuarkusProcessEngineConfiguration customEngineConfig() {

      QuarkusProcessEngineConfiguration engineConfig = new QuarkusProcessEngineConfiguration();
      engineConfig.setProcessEngineName("customEngine");
      engineConfig.setJobExecutorActivate(false);

      return engineConfig;
    }

  }

  @Inject
  public ProcessEngine processEngine;

  @Test
  public void shouldProvideCustomEmbeddedProcessEngine() {
    // given a custom process engine configuration

    // then
    // an embedded process engine is available
    assertThat(processEngine).isNotNull();
    // with a custom name
    assertThat(processEngine.getName()).isEqualTo("customEngine");
  }

}
