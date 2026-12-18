'use strict';

const assert = require('node:assert/strict');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');
const test = require('node:test');

const { measure, median } = require('../src/bench/timer');
const { relativeTo, withRelativeMetrics } = require('../src/bench/comparison');
const { humanSize, percent } = require('../src/report');
const { run } = require('../src/lab');

test('median : valeur centrale sur un nombre impair', () => {
  assert.equal(median([5, 1, 3]), 3);
});

test('median : moyenne des deux valeurs centrales sur un nombre pair', () => {
  assert.equal(median([4, 1, 3, 2]), 2.5);
  assert.equal(median([]), 0);
});

test('measure : ignore la premiere iteration de chauffe', () => {
  let appels = 0;

  const samples = measure(() => {
    appels += 1;
  }, 3);

  assert.equal(appels, 4);
  assert.equal(samples.length, 3);
});

test('relativeTo : exprime un ecart par rapport a la reference', () => {
  assert.equal(relativeTo(100, 50), -50);
  assert.equal(relativeTo(100, 150), 50);
  assert.equal(relativeTo(0, 150), 0);
});

test('withRelativeMetrics : marque la reference a zero', () => {
  const results = withRelativeMetrics(
    [
      { id: 'json', bytes: 100, encodeMedianMs: 2, decodeMedianMs: 2 },
      { id: 'protobuf', bytes: 40, encodeMedianMs: 1, decodeMedianMs: 1 },
    ],
    'json'
  );

  assert.equal(results[0].sizeDeltaPercent, 0);
  assert.equal(results[1].sizeDeltaPercent, -60);
});

test('humanSize : choisit l unite lisible', () => {
  assert.equal(humanSize(41), '41 octets');
    assert.equal(humanSize(2048), '2,00 Ko');
});

test('percent : affiche reference pour un ecart nul', () => {
  assert.equal(percent(0), 'reference');
  assert.equal(percent(-67.67), '-67,7 %');
});

test('run : produit les trois fichiers et un rapport complet', () => {
  const directory = fs.mkdtempSync(path.join(os.tmpdir(), 'lab17-'));

  const output = run({ iterations: 5, directory });

  assert.ok(fs.existsSync(path.join(directory, 'data.json')));
  assert.ok(fs.existsSync(path.join(directory, 'data.xml')));
  assert.ok(fs.existsSync(path.join(directory, 'data.proto')));
  assert.match(output, /JSON/);
  assert.match(output, /Protobuf produit la plus petite charge/);

  fs.rmSync(directory, { recursive: true, force: true });
});

test('run : le mode JSON expose des resultats exploitables', () => {
  const directory = fs.mkdtempSync(path.join(os.tmpdir(), 'lab17-'));

  const output = run({ iterations: 5, directory, json: true });

  assert.equal(output.results.length, 3);
  assert.equal(output.results[0].id, 'json');
  assert.equal(output.results.some((result) => result.id === 'protobuf'), true);

  fs.rmSync(directory, { recursive: true, force: true });
});