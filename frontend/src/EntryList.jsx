import { useState } from 'react';

import { formatMoney } from './format.js';

// Lists saved sales or expenses. Each entry needs an id, label, details, counted amount and full amount.
export default function EntryList({ title, entries, onDelete, onRemoved }) {
  // Which entry is asking "are you sure?"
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
      await onDelete(id);
      onRemoved();
    } catch (problem) {
      // 404 means it was already removed, perhaps on another phone.
      if (problem.status === 404) {
        onRemoved();
        return;
      }
      setError('We couldn’t remove this. Try again.');
      setRemoving(false);
    }
  }

  return (
    <section className="card">
      <h2 className="title">{title}</h2>
      <ul className="lines">
        {entries.map(({ id, label, details, counted, amount }) => (
          <li key={id}>
            <div className="line">
              <div>
                <strong>{label}</strong>
                {details.map((detail) => (
                  <small key={detail}>{detail}</small>
                ))}
              </div>
              <strong className="number">{formatMoney(counted)}</strong>
              {confirmingId !== id && (
                <button
                  type="button"
                  className="quiet"
                  disabled={removing}
                  aria-label={`Remove ${label}, ${formatMoney(amount)}`}
                  onClick={() => ask(id)}
                >
                  Remove
                </button>
              )}
            </div>

            {confirmingId === id && (
              <div className="confirm">
                <p>
                  Remove {formatMoney(amount)} for {label}? You can’t undo this.
                </p>
                {error && <p role="alert" className="error">{error}</p>}
                <div className="actions">
                  <button type="button" className="danger" disabled={removing} onClick={() => remove(id)}>
                    {removing ? 'Removing…' : 'Yes, remove it'}
                  </button>
                  <button type="button" autoFocus disabled={removing} onClick={() => setConfirmingId(null)}>
                    Keep it
                  </button>
                </div>
              </div>
            )}
          </li>
        ))}
      </ul>
    </section>
  );
}
