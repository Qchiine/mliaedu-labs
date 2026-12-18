import { useEffect, useState } from 'react';
import { useMutation, useQuery } from '@apollo/client';
import { ADD_TRANSACTION } from '../graphql/mutations';
import { GET_ALL_COMPTES, GET_ALL_TRANSACTIONS, GET_TRANSACTION_STATS } from '../graphql/queries';
import { TypeTransaction } from '../graphql/types';
import { messageErreur } from '../utils/format';
import SectionHeading from './SectionHeading';

const ETAT_INITIAL = { compteId: '', montant: '', type: TypeTransaction.DEPOT, libelle: '' };

export default function TransactionForm({ compteSelectionne }) {
  const [formulaire, setFormulaire] = useState(ETAT_INITIAL);
  const [erreur, setErreur] = useState('');
  const [confirmation, setConfirmation] = useState('');

  const { data } = useQuery(GET_ALL_COMPTES);
  const comptes = data?.allComptes ?? [];

  useEffect(() => {
    if (compteSelectionne) {
      setFormulaire((precedent) => ({ ...precedent, compteId: compteSelectionne }));
    }
  }, [compteSelectionne]);

  const [addTransaction, { loading }] = useMutation(ADD_TRANSACTION, {
    refetchQueries: [
      { query: GET_ALL_TRANSACTIONS },
      { query: GET_ALL_COMPTES },
      { query: GET_TRANSACTION_STATS },
    ],
    awaitRefetchQueries: true,
  });

  const champModifie = (evenement) => {
    const { name, value } = evenement.target;
    setFormulaire((precedent) => ({ ...precedent, [name]: value }));
    setErreur('');
    setConfirmation('');
  };

  const soumettre = async (evenement) => {
    evenement.preventDefault();
    const montant = Number.parseFloat(formulaire.montant);
    if (!formulaire.compteId) {
      setErreur('Sélectionnez un compte.');
      return;
    }
    if (Number.isNaN(montant) || montant <= 0) {
      setErreur('Le montant doit être strictement positif.');
      return;
    }

    try {
      const { data: resultat } = await addTransaction({
        variables: {
          transaction: {
            compteId: formulaire.compteId,
            montant,
            type: formulaire.type,
            libelle: formulaire.libelle.trim() || undefined,
          },
        },
      });
      setFormulaire((precedent) => ({ ...ETAT_INITIAL, compteId: precedent.compteId }));
      setConfirmation(
        `${formulaire.type === 'RETRAIT' ? 'Retrait' : 'Dépôt'} ${resultat.addTransaction.id} enregistré.`
      );
    } catch (mutationError) {
      setErreur(messageErreur(mutationError));
    }
  };

  const aucunCompte = comptes.length === 0;

  return (
    <section className="rounded-2xl border border-rule bg-surface p-5 shadow-[0_1px_2px_rgba(22,25,29,0.04)]">
      <SectionHeading
        eyebrow="Mutation addTransaction"
        title="Enregistrer un mouvement"
        description="Un retrait supérieur au solde disponible est refusé par le service."
      />

      <form onSubmit={soumettre} className="mt-4 space-y-4">
        <div>
          <label htmlFor="compteId" className="block text-xs font-semibold text-ink-soft">
            Compte
          </label>
          <select
            id="compteId"
            name="compteId"
            value={formulaire.compteId}
            onChange={champModifie}
            disabled={aucunCompte}
            className="mt-1.5 w-full rounded-lg border border-rule bg-paper/60 px-3 py-2 text-sm text-ink outline-none focus:border-accent disabled:opacity-60"
          >
            <option value="">{aucunCompte ? 'Aucun compte disponible' : 'Sélectionner un compte'}</option>
            {comptes.map((compte) => (
              <option key={compte.id} value={compte.id}>
                Compte {compte.id} · {compte.type === 'EPARGNE' ? 'Épargne' : 'Courant'}
              </option>
            ))}
          </select>
        </div>

        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
          <div>
            <span className="block text-xs font-semibold text-ink-soft">Sens</span>
            <div className="mt-1.5 grid grid-cols-2 gap-2">
              {Object.values(TypeTransaction).map((valeur) => {
                const actif = formulaire.type === valeur;
                return (
                  <button
                    key={valeur}
                    type="button"
                    onClick={() => setFormulaire((p) => ({ ...p, type: valeur }))}
                    aria-pressed={actif}
                    className={`rounded-lg border px-3 py-2 text-xs font-semibold transition ${
                      actif
                        ? valeur === 'RETRAIT'
                          ? 'border-danger bg-danger-soft text-danger'
                          : 'border-accent bg-accent-soft text-accent-dark'
                        : 'border-rule bg-surface text-ink-faint hover:border-rule-strong'
                    }`}
                  >
                    {valeur === 'RETRAIT' ? 'Retrait' : 'Dépôt'}
                  </button>
                );
              })}
            </div>
          </div>

          <div>
            <label htmlFor="montant" className="block text-xs font-semibold text-ink-soft">
              Montant
            </label>
            <div className="mt-1.5 flex items-center rounded-lg border border-rule bg-paper/60 focus-within:border-accent">
              <input
                id="montant"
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
        </div>

        <div>
          <label htmlFor="libelle" className="block text-xs font-semibold text-ink-soft">
            Libellé <span className="font-normal text-ink-faint">(facultatif)</span>
          </label>
          <input
            id="libelle"
            name="libelle"
            type="text"
            value={formulaire.libelle}
            onChange={champModifie}
            placeholder="Salaire, loyer, courses..."
            className="mt-1.5 w-full rounded-lg border border-rule bg-paper/60 px-3 py-2 text-sm text-ink outline-none placeholder:text-ink-faint/70 focus:border-accent"
          />
        </div>

        {erreur && (
          <p role="alert" className="rounded-lg bg-danger-soft px-3 py-2 text-xs font-medium text-danger">
            {erreur}
          </p>
        )}
        {confirmation && (
          <p role="status" className="rounded-lg bg-accent-soft px-3 py-2 text-xs font-medium text-accent-dark">
            {confirmation}
          </p>
        )}

        <button
          type="submit"
          disabled={loading || aucunCompte}
          className="w-full rounded-lg bg-ink px-4 py-2.5 text-sm font-semibold text-white transition hover:bg-ink-soft disabled:cursor-not-allowed disabled:opacity-60"
        >
          {loading ? 'Enregistrement...' : 'Enregistrer le mouvement'}
        </button>
      </form>
    </section>
  );
}
