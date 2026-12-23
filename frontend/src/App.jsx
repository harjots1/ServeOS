import { useState } from 'react';

import AddExpense from './AddExpense.jsx';
import AddSales from './AddSales.jsx';
import Home from './Home.jsx';

export default function App() {
  const [screen, setScreen] = useState('home');
  const [message, setMessage] = useState('');

  function open(name) {
    setMessage('');
    setScreen(name);
  }

  function goHome(text = '') {
    setMessage(text);
    setScreen('home');
  }

  return (
    <main className="page">
      <h1 className="brand">ServeOS</h1>
      <p role="status" className="saved">{message}</p>

      {screen === 'home' && (
        <Home onAddSales={() => open('sales')} onAddExpense={() => open('expense')} onMessage={setMessage} />
      )}
      {screen === 'sales' && <AddSales onSaved={goHome} onCancel={() => goHome()} />}
      {screen === 'expense' && <AddExpense onSaved={goHome} onCancel={() => goHome()} />}
    </main>
  );
}
