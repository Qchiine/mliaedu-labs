import { useState } from 'react';
import { useMutation, useQuery } from '@apollo/client';
import { VIREMENT } from '../graphql/mutations';
import {
  GET_ALL_COMPTES,
  GET_ALL_TRANSACTIONS,
  GET_TOTAL_SOLDE,
  GET_TRANSACTION_STATS,
} from '../graphql/queries';
import { messageErreur } from '../utils/format';

const ETAT_INITIAL = { sourceId: '', destinationId: '', montant: '', libelle: '' };

export default function VirementForm() {
  const [ouvert, setOuvert] = useState(false);
  const [formulaire, setFormulaire] = useState(ETAT_INITIAL);
  const [erreur, setErreur] = useState('');
  const [resultat, setResultat] = useState(null);

  const { data } = useQuery(GET_ALL_COMPTES);
  const comptes = data?.allComptes ?? [];

  const [virement, { loading }] = useMutation(VIREMENT, {
    refetchQueries: [
      { query: GET_ALL_COMPTES },
      { query: GET_ALL_TRANSACTIONS },
      { query: GET_TOTAL_SOLDE },
      { query: GET_TRANSACTION_STATS },
    ],
    awaitRefetchQueries: true,
  });

  const champModifie = (evenement) => {
    const { name, value } = evenement.target;
    setFormulaire((precedent) => ({ ...precedent, [name]: value }));
    setErreur('');
    setResultat(null);
  };

  const soumettre = async (evenement) => {
    evenement.preventDefault();
    const montant = Number.parseFloat(formulaire.montant);
    if (!formulaire.sourceId || !formulaire.destinationId) {
      setErreur('Sélectionnez les deux comptes.');
      return;
    }
    if (formulaire.sourceId === formulaire.destinationId) {
      setErreur('Le compte source et le compte destinataire doivent différer.');
      return;
    }
    if (Number.isNaN(montant) || montant <= 0) {
      setErreur('Le montant doit être strictement positif.');
      return;
    }

    try {
      const { data: reponse } = await virement({
        variables: {
          virement: {
            sourceId: formulaire.sourceId,
            destinationId: formulaire.destinationId,
            montant,
            libelle: formulaire.libelle.trim() || undefined,
          },
        },
      });
      setResultat(reponse.virement);
      setFormulaire(ETAT_INITIAL);
    } catch (mutationError) {
      setErreur(messageErreur(mutationError));
    }
  };

  const possible = comptes.length >= 2;

  if (!ouvert) {
    return (
      <button
        type="button"
        onClick={() => setOuvert(true)}
        disabled={!possible}
        className="w-full rounded-2xl border border-dashed border-rule-strong bg-surface/70 px-5 py-3 text-left text-sm font-semibold text-ink-soft transition hover:border-accent hover:text-accent disabled:cursor-not-allowed disabled:opacity-60"
      >
        Virement entre comptes
        <span className="ml-2 text-xs font-normal text-ink-faint">
          {possible ? 'mutation virement' : 'au moins deux comptes requis'}
        </span>
      </button>
    );
  }

  return (
    <section className="rounded-2xl border border-rule bg-surface p-5 shadow-[0_1px_2px_rgba(22,25,29,0.04)]">
      <div className="flex items-start justify-between gap-4 border-b border-rule pb-3">
        <div>
          <p className="text-[11px] font-semibold uppercase tracking-[0.14em] text-ink-faint">
            Mutation virement
          </p>
          <h2 className="mt-1 text-lg font-semibold text-ink">Transférer des fonds</h2>
        </div>
        <button
          type="button"
          onClick={() => setOuvert(false)}
          className="rounded-lg border border-rule px-2.5 py-1 text-xs font-semibold text-ink-faint transition hover:border-rule-strong hover:text-ink"
        >
          Fermer
        </button>
      </div>

      <form onSubmit={soumettre} className="mt-4 space-y-4">
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
          <div>
            <label htmlFor="sourceId" className="block text-xs font-semibold text-ink-soft">
              Compte source
            </label>
            <select
              id="sourceId"
              name="sourceId"
              value={formulaire.sourceId}
              onChange={champModifie}
              className="mt-1.5 w-full rounded-lg border border-rule bg-paper/60 px-3 py-2 text-sm text-ink outline-none focus:border-accent"
            >
              <option value="">Sélectionner</option>
              {comptes.map((compte) => (
                <option key={compte.id} value={compte.id}>
                  Compte {compte.id}
                </option>
              ))}
            </select>
          </div>
          <div>
            <label htmlFor="destinationId" className="block text-xs font-semibold text-ink-soft">
              Compte destinataire
            </label>
            <select
              id="destinationId"
              name="destinationId"
              value={formulaire.destinationId}
              onChange={champModifie}
              className="mt-1.5 w-full rounded-lg border border-rule bg-paper/60 px-3 py-2 text-sm text-ink outline-none focus:border-accent"
            >
              <option value="">Sélectionner</option>
              {comptes.map((compte) => (
                <option key={compte.id} value={compte.id}>
                  Compte {compte.id}
                </option>
              ))}
            </select>
          </div>
        </div>

        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
          <div>
            <label htmlFor="montantVirement" className="block text-xs font-semibold text-ink-soft">
              Montant
            </label>
            <div className="mt-1.5 flex items-center rounded-lg border border-rule bg-paper/60 focus-within:border-accent">
              <input
                id="montantVirement"
                name="montant"
                type="number"
                min="0.01"
                step="0.01"
                value={formulaire.montant}
                onChange={champModifie}
                placeholder="0,00"
                required
                className="w-full bg-transparent px-3 py-2 text-sm text-ink outline-none placeholder:text-ink-faint/70"
              />
              <span className="pr-3 text-xs font-semibold text-ink-faint">DH</span>
            </div>
          </div>
          <div>
            <label htmlFor="libelleVirement" className="block text-xs font-semibold text-ink-soft">
              Libellé <span className="font-normal text-ink-faint">(facultatif)</span>
            </label>
            <input
              id="libelleVirement"
              name="libelle"
              type="text"
              value={formulaire.libelle}
              onChange={champModifie}
              placeholder="Loyer, épargne..."
              className="mt-1.5 w-full rounded-lg border border-rule bg-paper/60 px-3 py-2 text-sm text-ink outline-none placeholder:text-ink-faint/70 focus:border-accent"
            />
          </div>
        </div>

        {erreur && (
          <p role="alert" className="rounded-lg bg-danger-soft px-3 py-2 text-xs font-medium text-danger">
            {erreur}
          </p>
        )}
        {resultat && (
          <p role="status" className="rounded-lg bg-accent-soft px-3 py-2 text-xs font-medium text-accent-dark">
            Virement effectué : compte {resultat.sourceId} → {resultat.destinationId}. Soldes après
            opération : {resultat.soldeSource} DH / {resultat.soldeDestination} DH.
          </p>
        )}

        <button
          type="submit"
          disabled={loading}
          className="w-full rounded-lg bg-accent px-4 py-2.5 text-sm font-semibold text-white transition hover:bg-accent-dark disabled:cursor-not-allowed disabled:opacity-60"
        >
          {loading ? 'Virement en cours...' : 'Effectuer le virement'}
        </button>
      </form>
    </section>
  );
}
