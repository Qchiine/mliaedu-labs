'use strict';

const { measure, median } = require('./timer');

/**
 * Execute encode puis decode pour un format et retourne les statistiques.
 *
 * Le decodage travaille toujours sur la charge produite par l encodage mesure,
 * ce qui garantit que les deux temps portent sur les memes octets.
 */
function compareFormat(format, dataset, iterations) {
  const encodeSamples = measure(() => format.encode(dataset), iterations);
  const payload = format.encode(dataset);
  const decodeSamples = measure(() => format.decode(payload), iterations);

  return {
    id: format.id,
    label: format.label,
    bytes: payload.length,
    encodeMedianMs: median(encodeSamples),
    decodeMedianMs: median(decodeSamples),
    encodeSamples,
    decodeSamples,
  };
}

function compareAll(formats, dataset, iterations) {
  return formats.map((format) => compareFormat(format, dataset, iterations));
}

/**
 * Ecart relatif en pourcentage par rapport a la reference (JSON par defaut).
 * Une valeur negative signifie que le format est plus petit ou plus rapide.
 */
function relativeTo(referenceValue, value) {
  if (!referenceValue) {
    return 0;
  }
  return ((value - referenceValue) / referenceValue) * 100;
}

function withRelativeMetrics(results, referenceId = 'json') {
  const reference = results.find((result) => result.id === referenceId) ?? results[0];
  return results.map((result) => ({
    ...result,
    sizeDeltaPercent: relativeTo(reference.bytes, result.bytes),
    encodeDeltaPercent: relativeTo(reference.encodeMedianMs, result.encodeMedianMs),
    decodeDeltaPercent: relativeTo(reference.decodeMedianMs, result.decodeMedianMs),
  }));
}

module.exports = { compareFormat, compareAll, relativeTo, withRelativeMetrics };