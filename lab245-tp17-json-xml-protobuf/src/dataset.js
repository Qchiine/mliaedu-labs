'use strict';

/**
 * Jeu de donnees commun aux trois formats.
 *
 * Les champs sont volontairement identiques a ceux du schema Protobuf :
 * toute divergence fausserait la comparaison des tailles.
 */

const EMPLOYEES = [
  { id: 1, name: 'Ali', salary: 9000 },
  { id: 2, name: 'Kamal', salary: 22000 },
  { id: 3, name: 'Amal', salary: 23000 },
];

function buildDataset() {
  return { employee: EMPLOYEES.map((employee) => ({ ...employee })) };
}

module.exports = { buildDataset, EMPLOYEES };