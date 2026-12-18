import { gql } from '@apollo/client';

export const SAVE_COMPTE = gql`
  mutation SaveCompte($compte: CompteRequest) {
    saveCompte(compte: $compte) {
      id
      solde
      dateCreation
      type
    }
  }
`;

export const DELETE_COMPTE = gql`
  mutation DeleteCompte($id: ID) {
    deleteCompte(id: $id)
  }
`;

export const ADD_TRANSACTION = gql`
  mutation AddTransaction($transaction: TransactionRequest) {
    addTransaction(transaction: $transaction) {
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

export const VIREMENT = gql`
  mutation Virement($virement: VirementRequest) {
    virement(virement: $virement) {
      sourceId
      destinationId
      montant
      soldeSource
      soldeDestination
    }
  }
`;
