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
package org.camunda.bpm.application.impl;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.lang.reflect.Proxy;

import jakarta.ejb.EJBException;
import jakarta.servlet.ServletContainerInitializer;
import jakarta.servlet.ServletContextListener;

import org.camunda.bpm.application.ProcessApplicationInterface;
import org.camunda.bpm.application.ProcessApplicationUnavailableException;
import org.camunda.bpm.engine.impl.util.JakartaClassLoaderUtil;
import org.junit.Test;

public class JakartaProcessApplicationContractTest {

  @Test
  public void shouldImplementJakartaServletContracts() {
    assertTrue(ServletContextListener.class.isAssignableFrom(ServletProcessApplication.class));
    assertTrue(ServletContainerInitializer.class.isAssignableFrom(ServletProcessApplicationDeployer.class));
    assertTrue(ServletProcessApplication.class.isAssignableFrom(JakartaServletProcessApplication.class));
    assertTrue(ServletProcessApplicationDeployer.class.isAssignableFrom(JakartaServletProcessApplicationDeployer.class));
    assertNotNull(JakartaServletProcessApplication.class.getAnnotation(Deprecated.class));
    assertNotNull(JakartaServletProcessApplicationDeployer.class.getAnnotation(Deprecated.class));
    assertNotNull(JakartaClassLoaderUtil.class.getAnnotation(Deprecated.class));
  }

  @Test
  public void shouldUseJakartaEjbApiForEjbProcessApplications() throws Exception {
    assertTrue(EjbProcessApplication.class.isAssignableFrom(JakartaEjbProcessApplication.class));
    assertTrue(EjbProcessApplicationReference.class.isAssignableFrom(JakartaEjbProcessApplicationReference.class));
    assertNotNull(JakartaEjbProcessApplication.class.getAnnotation(Deprecated.class));
    assertNotNull(JakartaEjbProcessApplicationReference.class.getAnnotation(Deprecated.class));

    ProcessApplicationInterface selfReference = (ProcessApplicationInterface) Proxy.newProxyInstance(
        getClass().getClassLoader(),
        new Class<?>[] { ProcessApplicationInterface.class },
        (proxy, method, args) -> {
          if ("getName".equals(method.getName())) {
            throw new EJBException("process application is gone");
          }
          return null;
        });

    EjbProcessApplicationReference reference = new EjbProcessApplicationReference(selfReference, "test-pa");
    try {
      reference.getProcessApplication();
      fail("Expected ProcessApplicationUnavailableException");
    } catch (ProcessApplicationUnavailableException e) {
      assertTrue(e.getCause() instanceof EJBException);
    }
  }
}
