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
package org.camunda.bpm.qa;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;

@SpringBootTest(
    classes = Application.class,
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class WebappRuntimeIT {

  @LocalServerPort
  private int port;

  private RestClient restClient() {
    return RestClient.create("http://localhost:" + port);
  }

  @Test
  public void shouldServeWebappResourcesOnTomcat11() {
    RestTemplate restTemplate = new RestTemplate();

    ResponseEntity<String> admin = restTemplate
        .getForEntity("http://localhost:" + port + "/camunda/app/admin/", String.class);
    assertThat(admin.getStatusCode()).isEqualTo(HttpStatus.OK);

    ResponseEntity<String> cockpit = restTemplate
        .getForEntity("http://localhost:" + port + "/camunda/app/cockpit/", String.class);
    assertThat(cockpit.getStatusCode()).isEqualTo(HttpStatus.OK);
  }

  @Test
  public void shouldServeRestApi() {
    ResponseEntity<String> response = restClient()
        .get()
        .uri("/engine-rest/engine/")
        .retrieve()
        .toEntity(String.class);
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(response.getBody()).isEqualTo("[{\"name\":\"default\"}]");
  }
}
