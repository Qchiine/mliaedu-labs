'use strict';

const json = require('./json');
const xml = require('./xml');
const protobuf = require('./protobuf');

/**
 * Trois formats comparables : chaque entree sait encoder, decoder et produire
 * un rapport. L ordre du tableau fixe l ordre d affichage.
 */
const FORMATS = [
  {
    id: 'json',
    label: 'JSON',
    extension: '.json',
    encode: json.encode,
    decode: json.decode,
  },
  {
    id: 'xml',
    label: 'XML',
    extension: '.xml',
    encode: xml.encode,
    decode: xml.decode,
  },
  {
    id: 'protobuf',
    label: 'Protobuf',
    extension: '.proto',
    encode: protobuf.encode,
    decode: protobuf.decode,
  },
];

function getFormat(id) {
  const format = FORMATS.find((candidate) => candidate.id === id);
  if (!format) {
    throw new Error(`Format inconnu : ${id}`);
  }
  return format;
}

module.exports = { FORMATS, getFormat };