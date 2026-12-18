import { useState } from 'react';
import { ApolloProvider } from '@apollo/client';
import { client } from './apollo/client';
import CompteList from './components/CompteList';
import CreateCompte from './components/CreateCompte';
import SoldeStats from './components/SoldeStats';
import TransactionForm from './components/TransactionForm';
import TransactionList from './components/TransactionList';
import VirementForm from './components/VirementForm';

function App() {
  const [compteSelectionne, setCompteSelectionne] = useState(null);

  return (
    <ApolloProvider client={client}>
      <div className="min-h-screen bg-paper">
        <header className="border-b border-rule bg-surface">
          <div className="mx-auto max-w-6xl px-5 py-6">
            <div className="flex flex-wrap items-end justify-between gap-4">
              <div>
                <p className="text-[11px] font-semibold uppercase tracking-[0.16em] text-ink-faint">
                  React · Apollo Client · Spring GraphQL
                </p>
                <h1 className="mt-1 text-2xl font-bold tracking-tight text-ink">
                  Gestion des comptes et transactions
                </h1>
                <p className="mt-1 text-sm text-ink-faint">
                  Lecture et écriture des données via un endpoint GraphQL unique
                </p>
              </div>
              <p className="rounded-lg border border-rule px-3 py-1.5 font-mono text-[11px] text-ink-faint">
                POST /graphql · proxy vers localhost:8082
              </p>
            </div>
          </div>
        </header>

        <main className="mx-auto max-w-6xl space-y-5 px-5 py-6">
          <SoldeStats />

          <div className="grid grid-cols-1 gap-5 lg:grid-cols-2">
            <div className="space-y-5">
              <CreateCompte />
              <CompteList
                compteSelectionne={compteSelectionne}
                onSelection={setCompteSelectionne}
              />
            </div>
            <div className="space-y-5">
              <TransactionForm compteSelectionne={compteSelectionne} />
              <VirementForm />
              <TransactionList compteSelectionne={compteSelectionne} />
            </div>
          </div>
        </main>

        <footer className="border-t border-rule py-5">
          <p className="mx-auto max-w-6xl px-5 text-xs text-ink-faint">
            TP 16 · projet React consommant le service GraphQL du TP 15
          </p>
        </footer>
      </div>
    </ApolloProvider>
  );
}

export default App;