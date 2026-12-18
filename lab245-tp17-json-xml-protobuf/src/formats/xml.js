'use strict';

const convert = require('xml-js');

/**
 * Format XML.
 *
 * xml-js exige un noeud racine unique : l enveloppe <root> est ajoutee
 * explicitement car { employee: [...] } n en fournit pas.
 */
function encode(dataset, options = {}) {
  const spaces = options.indent ?? 0;
  const body = convert.json2xml(dataset, {
    compact: true,
    ignoreComment: true,
    spaces,
  });
  return Buffer.from(`<root>\n${body}\n</root>`, 'utf8');
}

function decode(buffer) {
  const asJson = convert.xml2json(buffer.toString('utf8'), { compact: true });
  return JSON.parse(asJson);
}

module.exports = { encode, decode };