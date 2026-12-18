import { useQuery } from '@apollo/client';
import { GET_ALL_TRANSACTIONS, GET_COMPTE_TRANSACTIONS } from '../graphql/queries';
import { formatDate, formatMontant, messageErreur } from '../utils/format';
import SectionHeading from './SectionHeading';
import StateBlock from './StateBlock';
import Tag from './Tag';

export default function TransactionList({ compteSelectionne }) {
  const variables = compteSelectionne ? { id: compteSelectionne } : undefined;
  const requete = compteSelectionne ? GET_COMPTE_TRANSACTIONS : GET_ALL_TRANSACTIONS;

  const { loading, error, data, refetch } = useQuery(requete, {
    variables,
    fetchPolicy: 'network-only',
  });

  const transactions = compteSelectionne
    ? data?.compteTransactions ?? []
    : data?.allTransactions ?? [];

  return (
    <section className="rounded-2xl border border-rule bg-surface p-5 shadow-[0_1px_2px_rgba(22,25,29,0.04)]">
      <SectionHeading
        eyebrow={compteSelectionne ? 'Query compteTransactions' : 'Query allTransactions'}
        title={compteSelectionne ? `Historique du compte ${compteSelectionne}` : 'Tous les mouvements'}
        description={
          compteSelectionne
            ? "Filtré sur le compte sélectionné dans la liste."
            : "Cliquez sur un compte pour restreindre l'affichage."
        }
        action={
          <span className="rounded-full border border-rule px-2.5 py-0.5 text-[11px] font-semibold text-ink-faint">
            {transactions.length}
          </span>
        }
      />

      <div className="mt-4">
        {loading && <StateBlock title="Chargement des mouvements..." message="Requête GraphQL en cours." />}

        {error && (
          <StateBlock
            tone="error"
            title="Lecture impossible"
            message={messageErreur(error)}
            onRetry={() => refetch()}
          />
        )}

        {!loading && !error && transactions.length === 0 && (
          <StateBlock
            title="Aucun mouvement"
            message={
              compteSelectionne
                ? 'Ce compte ne porte encore aucune transaction.'
                : 'Ajoutez un dépôt ou un retrait pour alimenter l historique.'
            }
          />
        )}

        {!loading && !error && transactions.length > 0 && (
          <ul className="divide-y divide-rule">
            {transactions.map((transaction) => {
              const retrait = transaction.type === 'RETRAIT';
              return (
                <li key={transaction.id} className="flex items-center gap-3 py-3">
                  <span
                    className={`flex h-8 w-8 shrink-0 items-center justify-center rounded-lg text-xs font-bold ${
                      retrait ? 'bg-danger-soft text-danger' : 'bg-accent-soft text-accent-dark'
                    }`}
                  >
                    {retrait ? '−' : '+'}
                  </span>
                  <div className="min-w-0 flex-1">
                    <p className="truncate text-sm font-medium text-ink">
                      {transaction.libelle || (retrait ? 'Retrait' : 'Dépôt')}
                    </p>
                    <p className="mt-0.5 text-xs text-ink-faint">
                      {formatDate(transaction.date)}
                      {!compteSelectionne && transaction.compte && (
                        <> · compte {transaction.compte.id}</>
                      )}
                    </p>
                  </div>
                  <div className="text-right">
                    <p
                      className={`text-sm font-bold ${
                        retrait ? 'text-danger' : 'text-success'
                      }`}
                    >
                      {retrait ? '−' : '+'}
                      {formatMontant(transaction.montant)}
                    </p>
                    <Tag tone={retrait ? 'retrait' : 'depot'}>
                      {retrait ? 'Retrait' : 'Dépôt'}
                    </Tag>
                  </div>
                </li>
              );
            })}
          </ul>
        )}
      </div>
    </section>
  );
}
