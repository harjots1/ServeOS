import { useState } from 'react';

import { addExpense, getExpenses } from './api.js';
import { CATEGORIES, isSameExpense } from './expenses.js';
import { formatMoney, parseMoney, toDateText } from './format.js';
import MoneyInput from './MoneyInput.jsx';

export default function AddExpense({ onSaved, onCancel }) {
  const [date, setDate] = useState(toDateText(new Date()));
  const [amountText, setAmountText] = useState('');
  const [category, setCategory] = useState('FOOD');
  const [spread, setSpread] = useState(false);
  const [note, setNote] = useState('');
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [duplicate, setDuplicate] = useState(false);

  const amount = parseMoney(amountText);

  // Changing anything means the earlier "already added" warning may no longer be true.
  function change(setter) {
    return (value) => {
      setter(value);
      setDuplicate(false);
    };
  }

  function chooseCategory(value) {
    change(setCategory)(value);
    setSpread(value === 'RENT');
  }

  async function save(event) {
    event.preventDefault();
    if (!amount) {
      setError('Enter an amount above zero, such as 180 or 180.50.');
      return;
    }

    const expense = { date, amount, category, note: note.trim() || null, spreadOverMonth: spread };
    setSaving(true);
    setError('');
    try {
      if (!duplicate) {
        const saved = await getExpenses();
        if (saved.some((other) => isSameExpense(expense, other))) {
          setDuplicate(true);
          setSaving(false);
          return;
        }
      }
      await addExpense(expense);
      onSaved('Expense saved.');
    } catch {
      setError('We couldn’t save this expense. Your details are still here, so try again.');
      setSaving(false);
    }
  }

  return (
    <form className="card" onSubmit={save}>
      <h2 className="title">Add expense</h2>

      <MoneyInput label="Amount" value={amountText} onChange={change(setAmountText)} />
      <label className="field">
        What was it for?
        <select value={category} onChange={(event) => chooseCategory(event.target.value)}>
          {CATEGORIES.map(({ value, label }) => (
            <option key={value} value={value}>{label}</option>
          ))}
        </select>
      </label>
      <label className="field">
        Date
        <input type="date" required value={date} onChange={(event) => change(setDate)(event.target.value)} />
      </label>

      <fieldset>
        <legend>How should it count?</legend>
        <label className="choice">
          <input type="radio" name="spread" checked={!spread} onChange={() => setSpread(false)} />
          <span>
            All on this day
            <small>For everyday costs</small>
          </span>
        </label>
        <label className="choice">
          <input type="radio" name="spread" checked={spread} onChange={() => setSpread(true)} />
          <span>
            Split evenly across the month
            <small>For rent, or groceries you buy once a month</small>
          </span>
        </label>
      </fieldset>

      <label className="field">
        Note (optional)
        <input type="text" maxLength={255} value={note} onChange={(event) => setNote(event.target.value)} />
      </label>

      {error && <p role="alert" className="error">{error}</p>}
      {duplicate && (
        <p role="alert" className="warning">
          You already added {formatMoney(amount)} for this category on this day. Add it again?
        </p>
      )}
      <div className="actions">
        <button type="submit" className="primary" disabled={saving}>
          {saving ? 'Saving…' : duplicate ? 'Add it again' : 'Save expense'}
        </button>
        <button type="button" onClick={onCancel}>Cancel</button>
      </div>
    </form>
  );
}
