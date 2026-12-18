import { gql } from '@apollo/client';

export const GET_ALL_COMPTES = gql`
  query GetAllComptes {
    allComptes {
      id
      solde
      dateCreation
      type
      soldeCalcule
      nombreTransactions
    }
  }
`;

export const GET_COMPTE_BY_ID = gql`
  query GetCompteById($id: ID) {
    compteById(id: $id) {
      id
      solde
      dateCreation
      type
      soldeCalcule
      nombreTransactions
    }
  }
`;

export const GET_TOTAL_SOLDE = gql`
  query GetTotalSolde {
    totalSolde {
      count
      sum
      average
    }
  }
`;

export const GET_COMPTE_TRANSACTIONS = gql`
  query GetCompteTransactions($id: ID) {
    compteTransactions(id: $id) {
      id
      type
      montant
      date
      libelle
      compte {
        id
        solde
        type
      }
    }
  }
`;

export const GET_ALL_TRANSACTIONS = gql`
  query GetAllTransactions {
    allTransactions {
      id
      type
      montant
      date
      libelle
      compte {
        id
        solde
        type
      }
    }
  }
`;

export const GET_TRANSACTION_STATS = gql`
  query GetTransactionStats {
    transactionStats {
      count
      sumDepots
      sumRetraits
      balance
    }
  }
`;

export const GET_RELEVE = gql`
  query GetReleve($compteId: ID) {
    releve(compteId: $compteId) {
      compteId
      soldeInitial
      soldeCalcule
      transactions {
        id
        type
        montant
        date
        libelle
      }
    }
  }
`;
