import { useQuery } from '@apollo/client';
import { GET_TOTAL_SOLDE, GET_TRANSACTION_STATS } from '../graphql/queries';
import { formatMontant, messageErreur } from '../utils/format';

function Indicateur({ libelle, valeur, note, tone = 'ink' }) {
  const couleur = tone === 'success' ? 'text-success' : tone === 'danger' ? 'text-danger' : 'text-ink';
  return (
    <div className="min-w-0">
      <p className="text-[11px] font-semibold uppercase tracking-[0.12em] text-ink-faint">{libelle}</p>
      <p className={`mt-1 truncate text-xl font-bold ${couleur}`}>{valeur}</p>
      {note && <p className="mt-0.5 text-[11px] text-ink-faint">{note}</p>}
    </div>
  );
}

export default function SoldeStats() {
  const soldes = useQuery(GET_TOTAL_SOLDE);
  const mouvements = useQuery(GET_TRANSACTION_STATS);

  if (soldes.error || mouvements.error) {
    return (
      <div className="rounded-2xl border border-danger/30 bg-danger-soft px-5 py-4 text-xs font-medium text-danger">
        {messageErreur(soldes.error || mouvements.error)}
      </div>
    );
  }

  const solde = soldes.data?.totalSolde;
  const stats = mouvements.data?.transactionStats;
  const enChargement = soldes.loading || mouvements.loading;

  return (
    <div className="rounded-2xl border border-rule bg-surface px-5 py-4 shadow-[0_1px_2px_rgba(22,25,29,0.04)]">
      {enChargement ? (
        <p className="text-xs font-medium text-ink-faint">Calcul des statistiques...</p>
      ) : (
        <div className="grid grid-cols-2 gap-x-6 gap-y-4 md:grid-cols-4">
          <Indicateur
            libelle="Comptes"
            valeur={solde?.count ?? 0}
            note="query totalSolde"
          />
          <Indicateur
            libelle="Solde cumulé"
            valeur={formatMontant(solde?.sum ?? 0)}
            note={`moyenne ${formatMontant(solde?.average ?? 0)}`}
          />
          <Indicateur
            libelle="Dépôts"
            valeur={formatMontant(stats?.sumDepots ?? 0)}
            note={`${stats?.count ?? 0} mouvement(s)`}
            tone="success"
          />
          <Indicateur
            libelle="Retraits"
            valeur={formatMontant(stats?.sumRetraits ?? 0)}
            note={`balance ${formatMontant(stats?.balance ?? 0)}`}
            tone="danger"
          />
        </div>
      )}
    </div>
  );
}
