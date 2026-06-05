import { useState, useEffect } from 'react';
import { apiService } from './api/apiService';
import TransactionForm from './components/TransactionForm';
import TransactionList from './components/TransactionList';
import BalanceDisplay from './components/BalanceDisplay';
import AccountManager from './components/AccountManager';
import SummaryView from './components/SummaryView';

function App() {
  const [view, setView] = useState('transactions');
  const [accounts, setAccounts] = useState([]);
  const [accountId, setAccountId] = useState(null);
  const [balance, setBalance] = useState(0);
  const [transactions, setTransactions] = useState([]);
  const [loading, setLoading] = useState(true);

  const fetchAccounts = async () => {
    try {
      const data = await apiService.getAccounts();
      setAccounts(data);
      if (data.length > 0) {
        if (!accountId || !data.find(a => a.id === accountId)) {
          setAccountId(data[0].id);
        }
      } else {
        setAccountId(null);
      }
    } catch (err) {
      console.error('Błąd ładowania kont:', err);
    }
  };

  const fetchTransactions = async () => {
    try {
      const data = await apiService.getTransactions();
      setTransactions(data);
    } catch (err) {
      console.error('Błąd ładowania transakcji:', err);
    }
  };

  const fetchBalance = async () => {
    if (!accountId) return;
    try {
      const account = await apiService.getAccount(accountId);
      setBalance(account.balance);
    } catch (err) {
      console.error('Błąd ładowania salda:', err);
    }
  };

  useEffect(() => {
    fetchAccounts().finally(() => setLoading(false));
  }, []);

  useEffect(() => {
    if (accountId) {
      fetchBalance();
      fetchTransactions();
    }
  }, [accountId]);

  const refreshAll = () => {
    fetchBalance();
    fetchTransactions();
  };

  if (loading) return <p>Ładowanie aplikacji...</p>;

  return (
    <div className="container">
      <nav className="app-nav">
        <button
          onClick={() => setView('transactions')}
          className={`nav-btn ${view === 'transactions' ? 'nav-btn-active' : ''}`}
        >
          Transakcje
        </button>
        <button
          onClick={() => setView('summary')}
          className={`nav-btn ${view === 'summary' ? 'nav-btn-active' : ''}`}
        >
          Podsumowanie
        </button>
        <button
          onClick={() => setView('accounts')}
          className={`nav-btn ${view === 'accounts' ? 'nav-btn-active' : ''}`}
        >
          Konta
        </button>
      </nav>

      {view === 'transactions' ? (
        <>
          <header>
            <div>
              <h1>Budżet osobisty</h1>
              {accounts.length > 0 && (
                <div className="seller-selector">
                  <label>Konto: </label>
                  <select
                    value={accountId || ''}
                    onChange={e => setAccountId(parseInt(e.target.value))}
                  >
                    {accounts.map(a => (
                      <option key={a.id} value={a.id}>{a.name}</option>
                    ))}
                  </select>
                </div>
              )}
            </div>
            <BalanceDisplay balance={balance} />
          </header>

          <main>
            {accounts.length > 0 ? (
              <>
                <TransactionForm accounts={accounts} onSave={refreshAll} />
                <TransactionList transactions={transactions} onRefresh={refreshAll} />
              </>
            ) : (
              <p>Najpierw dodaj konto w zakładce "Konta".</p>
            )}
          </main>
        </>
      ) : view === 'summary' ? (
        <SummaryView />
      ) : (
        <AccountManager onAccountsChanged={fetchAccounts} />
      )}
    </div>
  );
}

export default App;
