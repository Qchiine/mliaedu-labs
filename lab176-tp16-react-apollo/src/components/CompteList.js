import { useQuery } from '@apollo/client';
import { GET_ALL_COMPTES } from '../graphql/queries';
import { formatDate, formatMontant, libelleTypeCompte, messageErreur } from '../utils/format';
import SectionHeading from './SectionHeading';
import StateBlock from './StateBlock';
import Tag from './Tag';

export default function CompteList({ compteSelectionne, onSelection }) {
  const { loading, error, data, refetch } = useQuery(GET_ALL_COMPTES);

  const comptes = data?.allComptes ?? [];

  return (
    <section className="rounded-2xl border border-rule bg-surface p-5 shadow-[0_1px_2px_rgba(22,25,29,0.04)]">
      <SectionHeading
        eyebrow="Query allComptes"
        title="Comptes existants"
        description="Sélectionnez un compte pour filtrer l'historique."
        action={
          <span className="rounded-full border border-rule px-2.5 py-0.5 text-[11px] font-semibold text-ink-faint">
            {comptes.length}
          </span>
        }
      />

      <div className="mt-4">
        {loading && <StateBlock title="Chargement des comptes..." message="Requête GraphQL en cours." />}

        {error && (
          <StateBlock
            tone="error"
            title="Lecture impossible"
            message={messageErreur(error)}
            onRetry={() => refetch()}
          />
        )}

        {!loading && !error && comptes.length === 0 && (
          <StateBlock title="Aucun compte" message="Créez un compte avec le formulaire ci-dessus." />
        )}

        {!loading && !error && comptes.length > 0 && (
          <ul className="divide-y divide-rule">
            {comptes.map((compte) => {
              const actif = compteSelectionne === compte.id;
              return (
                <li key={compte.id}>
                  <button
                    type="button"
                    onClick={() => onSelection(actif ? null : compte.id)}
                    className={`flex w-full items-center gap-3 py-3 text-left transition ${
                      actif ? 'bg-accent-soft/40' : 'hover:bg-paper/70'
                    }`}
                  >
                    <span
                      className={`flex h-9 w-9 shrink-0 items-center justify-center rounded-lg text-xs font-bold ${
                        compte.type === 'EPARGNE'
                          ? 'bg-warning-soft text-warning'
                          : 'bg-accent-soft text-accent-dark'
                      }`}
                    >
                      {compte.type === 'EPARGNE' ? 'EP' : 'CO'}
                    </span>
                    <span className="min-w-0 flex-1">
                      <span className="flex items-center gap-2">
                        <span className="truncate text-sm font-semibold text-ink">
                          Compte {compte.id}
                        </span>
                        <Tag tone={compte.type === 'EPARGNE' ? 'epargne' : 'courant'}>
                          {libelleTypeCompte(compte.type)}
                        </Tag>
                      </span>
                      <span className="mt-0.5 block text-xs text-ink-faint">
                        Créé le {formatDate(compte.dateCreation)} · {compte.nombreTransactions ?? 0}{' '}
                        mouvement(s)
                      </span>
                    </span>
                    <span className="text-right">
                      <span className="block text-sm font-bold text-ink">
                        {formatMontant(compte.soldeCalcule ?? compte.solde)}
                      </span>
                      <span className="block text-[11px] text-ink-faint">
                        ouverture {formatMontant(compte.solde)}
                      </span>
                    </span>
                  </button>
                </li>
              );
            })}
          </ul>
        )}
      </div>
    </section>
  );
}
