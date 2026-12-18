'use strict';

const fs = require('node:fs');
const path = require('node:path');

/**
 * Ecrit un fichier et retourne sa taille reelle sur disque.
 *
 * La taille vient de statSync et non de buffer.length : c est la mesure qui
 * compte pour la comparaison demandee par l enonce.
 */
function writeArtifact(directory, format, payload) {
  fs.mkdirSync(directory, { recursive: true });
  const target = path.join(directory, `data${format.extension}`);
  fs.writeFileSync(target, payload);
  return { path: target, bytes: fs.statSync(target).size };
}

function writeAll(directory, formats, dataset) {
  return formats.map((format) => {
    const payload = format.encode(dataset);
    return {
      id: format.id,
      label: format.label,
      ...writeArtifact(directory, format, payload),
    };
  });
}

function readArtifact(filePath) {
  return fs.readFileSync(filePath);
}

module.exports = { writeArtifact, writeAll, readArtifact };