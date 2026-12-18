'use strict';

const fs = require('node:fs');
const path = require('node:path');
const { run } = require('./src/lab');

function parseArguments(argv) {
  const options = { iterations: 200, directory: 'out', reference: 'json', json: false };

  for (const argument of argv) {
    if (argument === '--json') {
      options.json = true;
      continue;
    }
    const [flag, rawValue] = argument.split('=');
    if (!rawValue) {
      continue;
    }
    if (flag === '--iterations') {
      const parsed = Number.parseInt(rawValue, 10);
      if (!Number.isInteger(parsed) || parsed < 1) {
        throw new Error(`Nombre d iterations invalide : ${rawValue}`);
      }
      options.iterations = parsed;
    } else if (flag === '--out') {
      options.directory = rawValue;
    } else if (flag === '--reference') {
      options.reference = rawValue;
    }
  }

  return options;
}

function main() {
  const options = parseArguments(process.argv.slice(2));
  const output = run(options);

  if (options.json) {
    const target = path.join(options.directory, 'comparison.json');
    fs.mkdirSync(options.directory, { recursive: true });
    fs.writeFileSync(target, `${JSON.stringify(output, null, 2)}\n`, 'utf8');
    console.log(`Rapport JSON ecrit dans ${target}`);
    return;
  }

  console.log(output);
}

main();