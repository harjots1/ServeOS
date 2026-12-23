import { useState } from 'react';

import { addExpense, getExpenses } from './api.js';
import { CATEGORIES, findCategory, isSameExpense } from './expenses.js';
import { formatMoney, parseMoney, toDateText } from './format.js';
import MoneyInput from './MoneyInput.jsx';

// The choice that lets people type their own name
const CUSTOM = 'custom';

export default function AddExpense({ onSaved, onCancel }) {
  const [date, setDate] = useState(toDateText(new Date()));
  const [amountText, setAmountText] = useState('');
  const [category, setCategory] = useState('FOOD');
  const [choice, setChoice] = useState('');
  const [customItem, setCustomItem] = useState('');
  const [spread, setSpread] = useState(false);
  const [note, setNote] = useState('');
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [duplicate, setDuplicate] = useState(false);

  const amount = parseMoney(amountText);
  const { label: categoryName, items, blankLabel } = findCategory(category);
  const typesOwnName = category === 'OTHER' || choice === CUSTOM;
  const item = (typesOwnName ? customItem.trim() : choice) || null;

  // Changing anything means the earlier "already added" warning may no longer be true.
  function change(setter) {
    return (value) => {
      setter(value);
      setDuplicate(false);
    };
  }

  function chooseCategory(value) {
    change(setCategory)(value);
    setChoice('');
    setCustomItem('');
    setSpread(Boolean(findCategory(value).monthly));
  }

  async function save(event) {
    event.preventDefault();
    if (!amount) {
      setError('Enter an amount above zero, such as 180 or 180.50.');
      return;
    }

    if (typesOwnName && !item) {
      setError('Type a name for this expense.');
      return;
    }

    const expense = { date, amount, category, item, note: note.trim() || null, spreadOverMonth: spread };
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
      {items.length > 0 && (
        <label className="field">
          Which one?
          <select required={!blankLabel} value={choice} onChange={(event) => change(setChoice)(event.target.value)}>
            <option value="">{blankLabel ?? 'Choose one'}</option>
            {items.map((name) => (
              <option key={name}>{name}</option>
            ))}
            <option value={CUSTOM}>Other (type your own)</option>
          </select>
        </label>
      )}
      {typesOwnName && (
        <label className="field">
          Name
          <input
            type="text"
            required
            maxLength={60}
            value={customItem}
            onChange={(event) => change(setCustomItem)(event.target.value)}
          />
        </label>
      )}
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
            <small>For rent, monthly bills or monthly groceries</small>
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
          You already added {formatMoney(amount)} for {item ?? categoryName} on this day. Add it again?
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
