'use strict';

/**
 * Chronometre de haute resolution.
 *
 * process.hrtime.bigint() est monotone et non sensible aux ajustements
 * d horloge, contrairement a Date.now(). Le resultat est exprime en ms.
 */
function now() {
  return process.hrtime.bigint();
}

function elapsedMs(startedAt) {
  return Number(now() - startedAt) / 1e6;
}

/**
 * Repete une operation afin de lisser le bruit du JIT et du ramasse-miettes.
 *
 * La premiere iteration est ecartee : elle inclut le rechauffement des
 * fonctions, ce qui domine sur des charges aussi petites.
 */
function measure(operation, iterations) {
  const samples = [];
  for (let index = 0; index < iterations + 1; index += 1) {
    const startedAt = now();
    operation();
    const duration = elapsedMs(startedAt);
    if (index > 0) {
      samples.push(duration);
    }
  }
  return samples;
}

function median(values) {
  if (values.length === 0) {
    return 0;
  }
  const ordered = [...values].sort((left, right) => left - right);
  const middle = Math.floor(ordered.length / 2);
  return ordered.length % 2 === 0
    ? (ordered[middle - 1] + ordered[middle]) / 2
    : ordered[middle];
}

module.exports = { measure, median, now, elapsedMs };