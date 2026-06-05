import { useState } from 'react';
import { apiService } from '../api/apiService';

const CATEGORIES = [
  'JEDZENIE', 'TRANSPORT', 'WYNAGRODZENIE',
  'ROZRYWKA', 'OPLATY', 'INNE'
];

const CATEGORY_LABELS = {
  JEDZENIE: 'Jedzenie',
  TRANSPORT: 'Transport',
  WYNAGRODZENIE: 'Wynagrodzenie',
  ROZRYWKA: 'Rozrywka',
  OPLATY: 'Opłaty',
  INNE: 'Inne'
};

const TYPE_LABELS = {
  INCOME: 'Przychód',
  EXPENSE: 'Wydatek'
};

export default function TransactionForm({ accounts, onSave }) {
  const [formData, setFormData] = useState({
    amount: '',
    type: 'EXPENSE',
    category: 'JEDZENIE',
    description: '',
    date: new Date().toISOString().split('T')[0],
    accountId: accounts.length > 0 ? accounts[0].id : ''
  });
  const [error, setError] = useState(null);

  const resetForm = () => {
    setFormData({
      amount: '',
      type: 'EXPENSE',
      category: 'JEDZENIE',
      description: '',
      date: new Date().toISOString().split('T')[0],
      accountId: accounts.length > 0 ? accounts[0].id : ''
    });
    setError(null);
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);

    try {
      const dataToSend = {
        amount: parseFloat(formData.amount),
        type: formData.type,
        category: formData.category,
        description: formData.description || null,
        date: formData.date,
        accountId: parseInt(formData.accountId)
      };

      await apiService.createTransaction(dataToSend);
      onSave();
      resetForm();
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <form className="campaign-form" onSubmit={handleSubmit}>
      <h3>Nowa transakcja</h3>

      {error && <div className="form-error"><strong>Błąd:</strong> {error}</div>}

      <div className="form-group-row">
        <div className="form-group">
          <label>Kwota:</label>
          <input
            type="number" name="amount" value={formData.amount}
            onChange={handleChange} required min="0.01" step="0.01"
            placeholder="0.00"
          />
        </div>
        <div className="form-group">
          <label>Typ:</label>
          <select name="type" value={formData.type} onChange={handleChange}>
            <option value="INCOME">{TYPE_LABELS.INCOME}</option>
            <option value="EXPENSE">{TYPE_LABELS.EXPENSE}</option>
          </select>
        </div>
      </div>

      <div className="form-group-row">
        <div className="form-group">
          <label>Kategoria:</label>
          <select name="category" value={formData.category} onChange={handleChange}>
            {CATEGORIES.map(cat => (
              <option key={cat} value={cat}>{CATEGORY_LABELS[cat]}</option>
            ))}
          </select>
        </div>
        <div className="form-group">
          <label>Konto:</label>
          <select name="accountId" value={formData.accountId} onChange={handleChange} required>
            {accounts.map(a => (
              <option key={a.id} value={a.id}>{a.name}</option>
            ))}
          </select>
        </div>
      </div>

      <div className="form-group-row">
        <div className="form-group">
          <label>Data:</label>
          <input type="date" name="date" value={formData.date} onChange={handleChange} required />
        </div>
        <div className="form-group">
          <label>Opis (opcjonalnie):</label>
          <input
            name="description" value={formData.description}
            onChange={handleChange} placeholder="np. Obiad w pracy"
          />
        </div>
      </div>

      <button type="submit" className="btn-primary">Dodaj transakcję</button>
    </form>
  );
}
