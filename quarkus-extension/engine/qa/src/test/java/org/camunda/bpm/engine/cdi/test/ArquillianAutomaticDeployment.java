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
package org.camunda.bpm.engine.cdi.test;

import java.io.File;
import java.net.URISyntaxException;
import org.camunda.bpm.impl.juel.jakarta.el.ExpressionFactory;
import org.jboss.arquillian.container.test.api.DeploymentConfiguration;
import org.jboss.arquillian.container.test.api.DeploymentConfiguration.DeploymentContentBuilder;
import org.jboss.arquillian.container.test.spi.client.deployment.AutomaticDeployment;
import org.jboss.arquillian.test.spi.TestClass;
import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.spec.WebArchive;

public class ArquillianAutomaticDeployment implements AutomaticDeployment {

  @Override
  public DeploymentConfiguration generateDeploymentScenario(TestClass testClass) {
    WebArchive archive = ShrinkWrap.create(WebArchive.class)
        .addPackages(true, this.getClass().getPackage())
        .addAsResource("application.properties");

    // Quarkus ArC does not support CDI Full @Specializes; the corresponding test is excluded in surefire
    archive.delete("WEB-INF/classes/org/camunda/bpm/engine/cdi/test/impl/beans/SpecializedTestBean.class");
    archive.delete("WEB-INF/classes/org/camunda/bpm/engine/cdi/test/impl/util/ProgrammaticBeanLookupTest.class");

    // Quarkus test bootstrap resolves workspace modules from their unshaded target/classes
    // directory. The shaded camunda-juel archive has to take precedence over the workspace classes.
    try {
      File juelJar = new File(ExpressionFactory.class.getProtectionDomain().getCodeSource().getLocation().toURI());
      archive.addAsLibrary(juelJar);
    } catch (URISyntaxException e) {
      throw new IllegalStateException("Failed to locate shaded camunda-juel archive", e);
    }

    return new DeploymentContentBuilder(archive).get();
  }

}
