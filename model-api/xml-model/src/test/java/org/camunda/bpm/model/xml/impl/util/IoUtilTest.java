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
package org.camunda.bpm.model.xml.impl.util;

import static org.assertj.core.api.Assertions.assertThat;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.ErrorListener;
import javax.xml.transform.Source;
import javax.xml.transform.Templates;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.URIResolver;

import org.camunda.bpm.model.xml.impl.instance.DomDocumentImpl;
import org.camunda.bpm.model.xml.instance.DomDocument;
import org.junit.After;
import org.junit.Test;
import org.w3c.dom.Document;

public class IoUtilTest {

  private static final String TRANSFORMER_FACTORY_PROPERTY = "javax.xml.transform.TransformerFactory";

  @After
  public void clearSystemProperty() {
    System.clearProperty(TRANSFORMER_FACTORY_PROPERTY);
    RecordingTransformerFactory.reset();
  }

  @Test
  public void shouldConfigureTransformerFactorySecurely() throws Exception {
    // given
    Document domDocument = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
    domDocument.appendChild(domDocument.createElement("root"));
    DomDocument document = new DomDocumentImpl(domDocument);
    System.setProperty(TRANSFORMER_FACTORY_PROPERTY, RecordingTransformerFactory.class.getName());

    // when
    String xml = IoUtil.convertXmlDocumentToString(document);

    // then
    assertThat(xml).contains("<root/>");
    assertThat(RecordingTransformerFactory.secureProcessingEnabled).isTrue();
    assertThat(RecordingTransformerFactory.externalDtdAccess).isEqualTo("");
    assertThat(RecordingTransformerFactory.externalStylesheetAccess).isEqualTo("");
  }

  public static class RecordingTransformerFactory extends TransformerFactory {

    static boolean secureProcessingEnabled;
    static Object externalDtdAccess;
    static Object externalStylesheetAccess;

    private final TransformerFactory delegate = TransformerFactory.newDefaultInstance();

    static void reset() {
      secureProcessingEnabled = false;
      externalDtdAccess = null;
      externalStylesheetAccess = null;
    }

    @Override
    public void setFeature(String name, boolean value) throws TransformerConfigurationException {
      if (XMLConstants.FEATURE_SECURE_PROCESSING.equals(name)) {
        secureProcessingEnabled = value;
      }
      delegate.setFeature(name, value);
    }

    @Override
    public boolean getFeature(String name) {
      return delegate.getFeature(name);
    }

    @Override
    public void setAttribute(String name, Object value) {
      if (XMLConstants.ACCESS_EXTERNAL_DTD.equals(name)) {
        externalDtdAccess = value;
      } else if (XMLConstants.ACCESS_EXTERNAL_STYLESHEET.equals(name)) {
        externalStylesheetAccess = value;
      }
      delegate.setAttribute(name, value);
    }

    @Override
    public Object getAttribute(String name) {
      return delegate.getAttribute(name);
    }

    @Override
    public Transformer newTransformer(Source source) throws TransformerConfigurationException {
      return delegate.newTransformer(source);
    }

    @Override
    public Transformer newTransformer() throws TransformerConfigurationException {
      return delegate.newTransformer();
    }

    @Override
    public Templates newTemplates(Source source) throws TransformerConfigurationException {
      return delegate.newTemplates(source);
    }

    @Override
    public Source getAssociatedStylesheet(Source source, String media, String title, String charset)
        throws TransformerConfigurationException {
      return delegate.getAssociatedStylesheet(source, media, title, charset);
    }

    @Override
    public void setURIResolver(URIResolver resolver) {
      delegate.setURIResolver(resolver);
    }

    @Override
    public URIResolver getURIResolver() {
      return delegate.getURIResolver();
    }

    @Override
    public void setErrorListener(ErrorListener listener) {
      delegate.setErrorListener(listener);
    }

    @Override
    public ErrorListener getErrorListener() {
      return delegate.getErrorListener();
    }
  }
}
