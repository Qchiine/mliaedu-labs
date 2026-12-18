'use strict';

const UNITES = ['octets', 'Ko', 'Mo'];

function humanSize(bytes) {
  let value = bytes;
  let unit = 0;
  while (value >= 1024 && unit < UNITES.length - 1) {
    value /= 1024;
    unit += 1;
  }
  const formatted = unit === 0 ? String(value) : value.toFixed(2).replace('.', ',');
  return `${formatted} ${UNITES[unit]}`;
}

function pad(value, width) {
  return String(value).padEnd(width, ' ');
}

function padStart(value, width) {
  return String(value).padStart(width, ' ');
}

function percent(value) {
  if (value === 0) {
    return 'reference';
  }
  const sign = value > 0 ? '+' : '';
  return `${sign}${value.toFixed(1).replace('.', ',')} %`;
}

function renderTable(rows) {
  const header = [
    pad('Format', 10),
    padStart('Taille', 12),
    padStart('Ecart taille', 14),
    padStart('Encodage', 14),
    padStart('Decodage', 14),
  ].join('  ');

  const separator = '-'.repeat(header.length);

  const body = rows.map((row) =>
    [
      pad(row.label, 10),
      padStart(humanSize(row.bytes), 12),
      padStart(percent(row.sizeDeltaPercent), 14),
      padStart(`${row.encodeMedianMs.toFixed(3)} ms`, 14),
      padStart(`${row.decodeMedianMs.toFixed(3)} ms`, 14),
    ].join('  ')
  );

  return [header, separator, ...body].join('\n');
}

/**
 * Genere le compte rendu texte : fichier produit, tailles, temps mesures et
 * lecture des resultats. Retourne aussi les lignes pour les tests.
 */
function buildReport({ artifacts, results, dataset, iterations, directory }) {
  const rows = results.map((result) => {
    const artifact = artifacts.find((item) => item.id === result.id);
    return {
      ...result,
      bytes: artifact ? artifact.bytes : result.bytes,
      file: artifact ? artifact.path : null,
    };
  });

  const reference = rows.find((row) => row.id === 'json') ?? rows[0];
  const smallest = rows.reduce((best, row) => (row.bytes < best.bytes ? row : best), rows[0]);
  const fastestEncode = rows.reduce(
    (best, row) => (row.encodeMedianMs < best.encodeMedianMs ? row : best),
    rows[0]
  );

  const lignes = [
    'Comparaison des formats de serialisation',
    '=======================================',
    '',
    `Employes serialises : ${dataset.employee.length}`,
    `Iterations mesurees : ${iterations} (hors premiere iteration de chauffe)`,
    `Dossier de sortie   : ${directory}`,
    '',
    renderTable(rows),
    '',
    'Fichiers ecrits',
    '---------------',
    ...rows.map((row) => `  ${row.label.padEnd(10)} ${row.file} (${row.bytes} octets)`),
    '',
    'Lecture',
    '-------',
    `${reference.label} sert de reference pour les ecarts relatifs.`,
    `${smallest.label} produit la plus petite charge : ${smallest.bytes} octets, soit ${percent(
      smallest.sizeDeltaPercent
    )} par rapport a ${reference.label}.`,
    `Le rapport de taille entre ${reference.label} et ${smallest.label} vaut ${(
      reference.bytes / smallest.bytes
    )
      .toFixed(2)
      .replace('.', ',')}x.`,
    `${fastestEncode.label} obtient le meilleur temps d encodage median.`,
    '',
    'A retenir',
    '---------',
    'XML repete chaque nom de champ dans une balise ouvrante et une balise fermante.',
    'JSON supprime les balises mais conserve chaque nom de champ en clair.',
    'Protobuf ne transmet que les numeros de champ du schema : aucun nom, aucune balise.',
  ];

  return { text: lignes.join('\n'), rows };
}

module.exports = { buildReport, renderTable, humanSize, percent };