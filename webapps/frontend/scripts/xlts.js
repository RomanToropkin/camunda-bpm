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

const scope = 'neverendingsupport';

const {execFileSync} = require('child_process');

const runNpm = (args, successMsg) => {
  const npmExecPath = process.env.npm_execpath;
  const isWindows = process.platform === 'win32';
  const output = npmExecPath
    ? execFileSync(process.execPath, [npmExecPath, ...args], {
        encoding: 'utf8'
      })
    : execFileSync(isWindows ? 'npm.cmd' : 'npm', args, {
        encoding: 'utf8',
        shell: isWindows
      });
  if (successMsg) {
    console.log(successMsg); // eslint-disable-line no-console
  } else if (output.trim()) {
    console.log(output.trim()); // eslint-disable-line no-console
  }
  return output;
};

const validateEnvValue = (name, value) => {
  if (!value || !/^[A-Za-z0-9._~:/@=+-]+$/.test(value)) {
    throw new Error(`Invalid ${name} value`);
  }
  return value;
};

const lastOpenSourceVersions = {
  'angular-translate': '2.19.1',
  'angular-moment': '1.3.0',
  'angular-ui-bootstrap': '2.5.6'
};

const getVersionPostFix = angularPackage =>
  angularPackage === 'angular' ? '' : '-' + angularPackage.split('-')[1];

const getDependencyVersion = (nameSpace, npmPackage, xltsVersion) => {
  switch (nameSpace) {
    case 'angularjs-essentials':
      return `${npmPackage}@npm:@${scope}/${nameSpace}@${lastOpenSourceVersions[npmPackage]}-${npmPackage}-${xltsVersion}`;
    case 'angular':
      return `${npmPackage}@npm:@${scope}/angularjs@${xltsVersion}${getVersionPostFix(
        npmPackage
      )}`;
    default:
      return `${npmPackage}@npm:@${scope}/${npmPackage}@${xltsVersion}`;
  }
};

const registryConfigured =
  runNpm(['get', `@${scope}:registry`]) !== 'undefined\n';

const {HERODEVS_REGISTRY, HERODEVS_AUTH_TOKEN} = process.env;

if (!registryConfigured && HERODEVS_REGISTRY && HERODEVS_AUTH_TOKEN) {
  const registry = validateEnvValue('HERODEVS_REGISTRY', HERODEVS_REGISTRY);
  const authToken = validateEnvValue(
    'HERODEVS_AUTH_TOKEN',
    HERODEVS_AUTH_TOKEN
  );

  runNpm(
    ['set', `@${scope}:registry`, `https://${registry}/`],
    'XLTS registry configured.'
  );

  runNpm(
    ['set', `//${registry}/:_authToken`, authToken],
    'XLTS auth token configured.'
  );
}

if (
  (registryConfigured || (HERODEVS_REGISTRY && HERODEVS_AUTH_TOKEN)) &&
  process.argv[2] === 'install'
) {
  const xlts = require('../package.json').xlts;

  const npmPackages = Object.entries(xlts).flatMap(([nameSpace, settings]) =>
    Object.entries(settings).map(([npmPackage, version]) =>
      getDependencyVersion(nameSpace, npmPackage, version)
    )
  );

  runNpm(['install', '--save-exact', ...npmPackages]);
} else {
  console.log('XLTS installation skipped.'); // eslint-disable-line
}
