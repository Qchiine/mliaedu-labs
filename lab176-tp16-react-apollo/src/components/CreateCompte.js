import { useState } from 'react';
import { useMutation } from '@apollo/client';
import { SAVE_COMPTE } from '../graphql/mutations';
import { GET_ALL_COMPTES, GET_TOTAL_SOLDE } from '../graphql/queries';
import { TypeCompte } from '../graphql/types';
import { messageErreur } from '../utils/format';
import SectionHeading from './SectionHeading';

const ETAT_INITIAL = { solde: '', type: TypeCompte.COURANT };

export default function CreateCompte() {
  const [formulaire, setFormulaire] = useState(ETAT_INITIAL);
  const [erreur, setErreur] = useState('');
  const [confirmation, setConfirmation] = useState('');

  const [saveCompte, { loading }] = useMutation(SAVE_COMPTE, {
    refetchQueries: [{ query: GET_ALL_COMPTES }, { query: GET_TOTAL_SOLDE }],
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
    const solde = Number.parseFloat(formulaire.solde);
    if (Number.isNaN(solde) || solde < 0) {
      setErreur('Le solde doit être un nombre positif ou nul.');
      return;
    }

    try {
      const { data } = await saveCompte({
        variables: { compte: { solde, type: formulaire.type } },
      });
      setFormulaire(ETAT_INITIAL);
      setConfirmation(`Compte ${data.saveCompte.id} créé avec ${solde} DH.`);
    } catch (mutationError) {
      setErreur(messageErreur(mutationError));
    }
  };

  return (
    <section className="rounded-2xl border border-rule bg-surface p-5 shadow-[0_1px_2px_rgba(22,25,29,0.04)]">
      <SectionHeading
        eyebrow="Mutation saveCompte"
        title="Ouvrir un compte"
        description="Le solde saisi devient le solde d'ouverture du compte."
      />

      <form onSubmit={soumettre} className="mt-4 space-y-4">
        <div>
          <label htmlFor="solde" className="block text-xs font-semibold text-ink-soft">
            Solde initial
          </label>
          <div className="mt-1.5 flex items-center rounded-lg border border-rule bg-paper/60 focus-within:border-accent">
            <input
              id="solde"
              name="solde"
              type="number"
              min="0"
              step="0.01"
              value={formulaire.solde}
              onChange={champModifie}
              placeholder="0,00"
              required
              className="w-full bg-transparent px-3 py-2 text-sm text-ink outline-none placeholder:text-ink-faint/70"
            />
            <span className="pr-3 text-xs font-semibold text-ink-faint">DH</span>
          </div>
        </div>

        <div>
          <span className="block text-xs font-semibold text-ink-soft">Type de compte</span>
          <div className="mt-1.5 grid grid-cols-2 gap-2">
            {Object.values(TypeCompte).map((valeur) => {
              const actif = formulaire.type === valeur;
              return (
                <button
                  key={valeur}
                  type="button"
                  onClick={() => setFormulaire((p) => ({ ...p, type: valeur }))}
                  aria-pressed={actif}
                  className={`rounded-lg border px-3 py-2 text-xs font-semibold transition ${
                    actif
                      ? 'border-accent bg-accent-soft text-accent-dark'
                      : 'border-rule bg-surface text-ink-faint hover:border-rule-strong'
                  }`}
                >
                  {valeur === 'EPARGNE' ? 'Épargne' : 'Courant'}
                </button>
              );
            })}
          </div>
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
          disabled={loading}
          className="w-full rounded-lg bg-accent px-4 py-2.5 text-sm font-semibold text-white transition hover:bg-accent-dark disabled:cursor-not-allowed disabled:opacity-60"
        >
          {loading ? 'Création en cours...' : 'Créer le compte'}
        </button>
      </form>
    </section>
  );
}
