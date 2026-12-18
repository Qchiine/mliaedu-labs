'use strict';

const { FORMATS } = require('./formats');
const { compareAll, withRelativeMetrics } = require('./bench/comparison');
const { writeAll } = require('./artifact');
const { buildReport } = require('./report');
const { buildDataset } = require('./dataset');

/**
 * Mode JSON : meme pipeline, mais sortie machine pour alimenter un tableau de
 * bord ou un test automatise.
 */
function run({ iterations = 200, directory = 'out', reference = 'json', json = false } = {}) {
  const dataset = buildDataset();
  const artifacts = writeAll(directory, FORMATS, dataset);
  const compared = compareAll(FORMATS, dataset, iterations);
  const results = withRelativeMetrics(compared, reference);
  const report = buildReport({ artifacts, results, dataset, iterations, directory });

  return json
    ? {
        dataset,
        iterations,
        directory,
        results: results.map(({ encodeSamples, decodeSamples, ...rest }) => rest),
      }
    : report.text;
}

module.exports = { run };