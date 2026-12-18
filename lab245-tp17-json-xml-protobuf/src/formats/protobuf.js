'use strict';

const path = require('node:path');
const protobuf = require('protobufjs');

/**
 * Format Protobuf.
 *
 * Le type est resolu une seule fois puis mis en cache : le chargement du
 * schema coute bien plus cher que l encodage d un petit message et fausserait
 * les mesures de temps si on le repetait.
 */
const PROTO_PATH = path.join(__dirname, '..', '..', 'employee.proto');
let cachedType = null;

function employeesType() {
  if (!cachedType) {
    const root = protobuf.loadSync(PROTO_PATH);
    cachedType = root.lookupType('Employees');
  }
  return cachedType;
}

function encode(dataset) {
  const type = employeesType();
  const invalid = type.verify(dataset);
  if (invalid) {
    throw new Error(`Donnees non conformes au schema Protobuf : ${invalid}`);
  }
  return Buffer.from(type.encode(type.create(dataset)).finish());
}

function decode(buffer) {
  const type = employeesType();
  return type.toObject(type.decode(buffer), {
    longs: Number,
    defaults: true,
  });
}

module.exports = { encode, decode, employeesType };