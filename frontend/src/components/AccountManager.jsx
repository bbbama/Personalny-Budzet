import { useState, useEffect } from 'react';
import { apiService } from '../api/apiService';

export default function AccountManager({ onAccountsChanged }) {
  const [accounts, setAccounts] = useState([]);
  const [name, setName] = useState('');

  const fetchAccounts = async () => {
    try {
      const data = await apiService.getAccounts();
      setAccounts(data);
    } catch (err) {
      console.error(err);
    }
  };

  useEffect(() => { fetchAccounts(); }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      await apiService.createAccount({ name });
      setName('');
      fetchAccounts();
      onAccountsChanged();
    } catch (err) {
      alert('Błąd: ' + err.message);
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Usunąć konto? Można usunąć tylko puste konta (bez transakcji).')) return;
    try {
      await apiService.deleteAccount(id);
      fetchAccounts();
      onAccountsChanged();
    } catch (err) {
      alert('Błąd: ' + err.message);
    }
  };

  return (
    <div className="seller-manager">
      <h2>Zarządzanie kontami</h2>

      <form onSubmit={handleSubmit} className="campaign-form">
        <h3>Dodaj nowe konto</h3>
        <div className="form-group">
          <label>Nazwa konta:</label>
          <input value={name} onChange={e => setName(e.target.value)} required />
        </div>
        <button type="submit" className="btn-primary">Dodaj konto</button>
      </form>

      <table className="campaign-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>Nazwa</th>
            <th>Saldo</th>
            <th>Utworzono</th>
            <th>Akcje</th>
          </tr>
        </thead>
        <tbody>
          {accounts.map(a => (
            <tr key={a.id}>
              <td>{a.id}</td>
              <td>{a.name}</td>
              <td>{a.balance} PLN</td>
              <td>{new Date(a.createdAt).toLocaleString('pl-PL')}</td>
              <td>
                <button onClick={() => handleDelete(a.id)} className="btn-delete">Usuń</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
