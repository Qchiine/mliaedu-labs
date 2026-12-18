import {
  formatDate,
  formatMontant,
  libelleTypeCompte,
  libelleTypeTransaction,
  messageErreur,
} from '../utils/format';

describe('formatMontant', () => {
  test('affiche deux decimales suivies de DH', () => {
    expect(formatMontant(1500).replace(/\u202f|\u00a0/g, ' ')).toBe('1 500,00 DH');
  });

  test('traite une valeur absente comme zero', () => {
    expect(formatMontant(undefined)).toBe('0,00 DH');
  });
});

describe('formatDate', () => {
  test('rend une date ISO au format francais', () => {
    expect(formatDate('2024-11-18')).toBe('18/11/2024');
  });

  test('renvoie un tiret pour une valeur absente ou invalide', () => {
    expect(formatDate(null)).toBe('-');
    expect(formatDate('invalide')).toBe('-');
  });
});

describe('libelles', () => {
  test('traduit les types de compte', () => {
    expect(libelleTypeCompte('EPARGNE')).toBe('Épargne');
    expect(libelleTypeCompte('COURANT')).toBe('Courant');
  });

  test('traduit les types de transaction', () => {
    expect(libelleTypeTransaction('RETRAIT')).toBe('Retrait');
    expect(libelleTypeTransaction('DEPOT')).toBe('Dépôt');
  });
});

describe('messageErreur', () => {
  test('priorise le message GraphQL metier', () => {
    const erreur = { graphQLErrors: [{ message: 'Solde insuffisant sur le compte 1' }] };
    expect(messageErreur(erreur)).toBe('Solde insuffisant sur le compte 1');
  });

  test('signale un backend injoignable', () => {
    expect(messageErreur({ networkError: new Error('connection refused') })).toContain(
      'injoignable'
    );
  });

  test('renvoie une chaine vide sans erreur', () => {
    expect(messageErreur(null)).toBe('');
  });
});
