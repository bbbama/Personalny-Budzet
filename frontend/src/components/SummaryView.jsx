import { useState, useEffect } from 'react';
import { apiService } from '../api/apiService';

const CATEGORY_LABELS = {
  JEDZENIE: 'Jedzenie', TRANSPORT: 'Transport',
  WYNAGRODZENIE: 'Wynagrodzenie', ROZRYWKA: 'Rozrywka',
  OPLATY: 'Opłaty', INNE: 'Inne'
};

export default function SummaryView() {
  const [summary, setSummary] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    apiService.getSummary()
      .then(setSummary)
      .catch(err => setError(err.message))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <p>Ładowanie podsumowania...</p>;
  if (error) return <div className="form-error"><strong>Błąd:</strong> {error}</div>;
  if (!summary) return <p>Brak danych.</p>;

  return (
    <div>
      <h2>Podsumowanie</h2>

      <div className="balance-display" style={{ marginBottom: 20 }}>
        <p style={{ margin: '5px 0' }}>
          <strong>Przychody ogółem:</strong> {summary.totalIncome} PLN
        </p>
        <p style={{ margin: '5px 0' }}>
          <strong>Wydatki ogółem:</strong> {summary.totalExpense} PLN
        </p>
        <p style={{ margin: '5px 0', fontSize: '1.1em' }}>
          <strong>Saldo:</strong> {summary.totalIncome - summary.totalExpense} PLN
        </p>
      </div>

      <h3>Wydatki według kategorii</h3>
      <table className="campaign-table">
        <thead>
          <tr>
            <th>Kategoria</th>
            <th>Kwota</th>
          </tr>
        </thead>
        <tbody>
          {Object.entries(summary.expensesByCategory).map(([cat, amount]) => (
            <tr key={cat}>
              <td>{CATEGORY_LABELS[cat] || cat}</td>
              <td>{amount} PLN</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
