'use strict';

const assert = require('node:assert/strict');
const test = require('node:test');

const json = require('../src/formats/json');
const xml = require('../src/formats/xml');
const protobuf = require('../src/formats/protobuf');
const { FORMATS } = require('../src/formats');
const { buildDataset } = require('../src/dataset');

test('JSON : un encodage puis un decodage restituent la structure', () => {
  const dataset = buildDataset();

  const restored = json.decode(json.encode(dataset));

  assert.deepEqual(restored, dataset);
});

test('JSON : sans indentation la charge reste compacte', () => {
  const dataset = buildDataset();

  const compact = json.encode(dataset);
  const indented = json.encode(dataset, { indent: 2 });

  assert.ok(indented.length > compact.length);
  assert.equal(compact.toString('utf8').includes('\n'), false);
});

test('XML : un encodage puis un decodage conservent les valeurs', () => {
  const dataset = buildDataset();

  const restored = xml.decode(xml.encode(dataset));
  const employees = restored.root.employee;

  assert.equal(employees.length, 3);
  assert.equal(employees[0].name._text, 'Ali');
  assert.equal(Number(employees[2].salary._text), 23000);
});

test('XML : un noeud racine unique est toujours present', () => {
  const payload = xml.encode(buildDataset()).toString('utf8');

  assert.ok(payload.startsWith('<root>'));
  assert.ok(payload.trimEnd().endsWith('</root>'));
});

test('Protobuf : un encodage puis un decodage restituent les employes', () => {
  const dataset = buildDataset();

  const restored = protobuf.decode(protobuf.encode(dataset));

  assert.equal(restored.employee.length, 3);
  assert.deepEqual(
    restored.employee.map((employee) => employee.name),
    ['Ali', 'Kamal', 'Amal']
  );
  assert.equal(restored.employee[1].salary, 22000);
});

test('Protobuf : un schema non respecte est refuse avant encodage', () => {
  assert.throws(
    () => protobuf.encode({ employee: [{ id: 'pas un entier', name: 'Ali', salary: 1 }] }),
    /schema Protobuf/
  );
});

test('Protobuf est le format le plus compact des trois', () => {
  const dataset = buildDataset();
  const sizes = FORMATS.map((format) => ({
    id: format.id,
    bytes: format.encode(dataset).length,
  }));

  const smallest = sizes.reduce((best, item) => (item.bytes < best.bytes ? item : best), sizes[0]);

  assert.equal(smallest.id, 'protobuf');
  assert.ok(sizes.find((item) => item.id === 'xml').bytes > sizes.find((item) => item.id === 'json').bytes);
});