import { apiService } from '../api/apiService';

export default function TransactionList({ transactions, onRefresh }) {

  const handleDelete = async (id) => {
    if (!window.confirm('Usunąć tę transakcję?')) return;
    try {
      await apiService.deleteTransaction(id);
      onRefresh();
    } catch (err) {
      alert('Błąd usuwania: ' + err.message);
    }
  };

  const formatDate = (dateStr) => {
    if (!dateStr) return '-';
    return new Date(dateStr + 'T00:00:00').toLocaleDateString('pl-PL');
  };

  const formatDateTime = (dateStr) => {
    if (!dateStr) return '-';
    return new Date(dateStr).toLocaleString('pl-PL');
  };

  const typeLabels = { INCOME: 'Przychód', EXPENSE: 'Wydatek' };
  const categoryLabels = {
    JEDZENIE: 'Jedzenie', TRANSPORT: 'Transport',
    WYNAGRODZENIE: 'Wynagrodzenie', ROZRYWKA: 'Rozrywka',
    OPLATY: 'Opłaty', INNE: 'Inne'
  };

  if (!transactions || transactions.length === 0) {
    return <p>Brak transakcji.</p>;
  }

  return (
    <div className="campaign-list-container">
      <h3>Historia transakcji</h3>
      <table className="campaign-table">
        <thead>
          <tr>
            <th>Kwota</th>
            <th>Typ</th>
            <th>Kategoria</th>
            <th>Opis</th>
            <th>Data</th>
            <th>Konto</th>
            <th>Utworzono</th>
            <th>Akcje</th>
          </tr>
        </thead>
        <tbody>
          {transactions.map(t => (
            <tr key={t.id}>
              <td>
                <strong className={t.type === 'INCOME' ? 'status-on' : 'status-off'}>
                  {t.type === 'INCOME' ? '+' : '-'}{t.amount} PLN
                </strong>
              </td>
              <td>{typeLabels[t.type] || t.type}</td>
              <td>{categoryLabels[t.category] || t.category}</td>
              <td>{t.description || '-'}</td>
              <td>{formatDate(t.date)}</td>
              <td>{t.accountName}</td>
              <td>{formatDateTime(t.createdAt)}</td>
              <td>
                <button className="btn-delete" onClick={() => handleDelete(t.id)}>
                  Usuń
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
