import { render, screen } from '@testing-library/react';
import App from './App';

test('affiche le titre et les sections principales', () => {
  render(<App />);

  expect(screen.getByRole('heading', { level: 1 })).toHaveTextContent(
    /Gestion des comptes et transactions/i
  );
  expect(screen.getByText(/Ouvrir un compte/i)).toBeInTheDocument();
  expect(screen.getByText(/Comptes existants/i)).toBeInTheDocument();
  expect(screen.getByText(/Enregistrer un mouvement/i)).toBeInTheDocument();
});