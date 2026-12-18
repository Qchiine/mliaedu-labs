'use strict';

/**
 * Format JSON.
 *
 * indent vaut 0 par defaut : aucune mise en forme, donc la plus petite charge
 * utile. Une valeur superieure permet de mesurer le cout de la lisibilite.
 */
function encode(dataset, options = {}) {
  const indent = options.indent ?? 0;
  return Buffer.from(JSON.stringify(dataset, null, indent || undefined), 'utf8');
}

function decode(buffer) {
  return JSON.parse(buffer.toString('utf8'));
}

module.exports = { encode, decode };