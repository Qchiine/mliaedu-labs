const formateurMontant = new Intl.NumberFormat('fr-FR', {
  minimumFractionDigits: 2,
  maximumFractionDigits: 2,
});

const formateurDate = new Intl.DateTimeFormat('fr-FR', {
  day: '2-digit',
  month: '2-digit',
  year: 'numeric',
});

export function formatMontant(valeur) {
  return `${formateurMontant.format(valeur ?? 0)} DH`;
}

export function formatDate(valeur) {
  if (!valeur) {
    return '-';
  }
  const date = new Date(valeur);
  return Number.isNaN(date.getTime()) ? '-' : formateurDate.format(date);
}

export function libelleTypeCompte(type) {
  return type === 'EPARGNE' ? 'Épargne' : 'Courant';
}

export function libelleTypeTransaction(type) {
  return type === 'RETRAIT' ? 'Retrait' : 'Dépôt';
}

export function messageErreur(error) {
  if (!error) {
    return '';
  }
  const graphQLError = error.graphQLErrors?.[0];
  if (graphQLError?.message) {
    return graphQLError.message;
  }
  if (error.networkError) {
    return 'Service GraphQL injoignable. Vérifiez que le backend écoute sur le port 8082.';
  }
  return error.message || 'Erreur inattendue.';
}
