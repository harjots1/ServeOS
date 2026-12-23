import { useState } from 'react';

import { deleteExpense } from './api.js';
import { categoryLabel } from './expenses.js';
import { formatMoney, shortDate } from './format.js';

export default function ExpenseList({ lines, onRemoved }) {
  // Which expense is asking "are you sure?"
  const [confirmingId, setConfirmingId] = useState(null);
  const [removing, setRemoving] = useState(false);
  const [error, setError] = useState('');

  function ask(id) {
    setError('');
    setConfirmingId(id);
  }

  async function remove(id) {
    setRemoving(true);
    setError('');
    try {
      await deleteExpense(id);
      onRemoved();
    } catch (problem) {
      // 404 means it was already removed, perhaps on another phone.
      if (problem.status === 404) {
        onRemoved();
        return;
      }
      setError('We couldn’t remove this expense. Try again.');
      setRemoving(false);
    }
  }

  return (
    <section className="card">
      <h2 className="title">Your expenses</h2>
      <ul className="lines">
        {lines.map((line) => {
          const label = categoryLabel(line.category);
          return (
            <li key={line.id}>
              <div className="line">
                <div>
                  <strong>{label}</strong>
                  <small>
                    {line.note ? `${line.note}, ` : ''}
                    {shortDate(line.date)}
                  </small>
                  {line.spreadOverMonth && <small>{formatMoney(line.amount)} split across the month</small>}
                </div>
                <strong className="number">{formatMoney(line.countedAmount)}</strong>
                {confirmingId !== line.id && (
                  <button
                    type="button"
                    className="quiet"
                    disabled={removing}
                    aria-label={`Remove ${label}, ${formatMoney(line.amount)}`}
                    onClick={() => ask(line.id)}
                  >
                    Remove
                  </button>
                )}
              </div>

              {confirmingId === line.id && (
                <div className="confirm">
                  <p>
                    Remove {formatMoney(line.amount)} for {label}? You can’t undo this.
                  </p>
                  {error && <p role="alert" className="error">{error}</p>}
                  <div className="actions">
                    <button type="button" className="danger" disabled={removing} onClick={() => remove(line.id)}>
                      {removing ? 'Removing…' : 'Yes, remove it'}
                    </button>
                    <button type="button" autoFocus disabled={removing} onClick={() => setConfirmingId(null)}>
                      Keep it
                    </button>
                  </div>
                </div>
              )}
            </li>
          );
        })}
      </ul>
    </section>
  );
}
