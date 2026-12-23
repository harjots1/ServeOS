import { useEffect, useState } from 'react';

import { getProfit } from './api.js';
import ExpenseList from './ExpenseList.jsx';
import { formatMoney, profitMessage, toDateText } from './format.js';

const PERIODS = [
  { value: 'DAY', label: 'Today' },
  { value: 'WEEK', label: 'This week' },
  { value: 'MONTH', label: 'This month' },
];

export default function Home({ onAddSales, onAddExpense, onMessage }) {
  // State is what the screen remembers. Changing it makes React redraw the screen.
  const [period, setPeriod] = useState('DAY');
  const [summary, setSummary] = useState(null);
  const [failed, setFailed] = useState(false);
  const [attempt, setAttempt] = useState(0);

  // Ask the backend for profit when the screen opens, the period changes or someone tries again.
  useEffect(() => {
    let outdated = false;
    setSummary(null);
    setFailed(false);

    getProfit(period, toDateText(new Date()))
      .then((result) => {
        if (!outdated) setSummary(result);
      })
      .catch(() => {
        if (!outdated) setFailed(true);
      });

    // Ignore a slow answer if the person has already picked another period.
    return () => {
      outdated = true;
    };
  }, [period, attempt]);

  return (
    <>
      <div className="periods" role="group" aria-label="Choose a period">
        {PERIODS.map(({ value, label }) => (
          <button key={value} type="button" aria-pressed={period === value} onClick={() => setPeriod(value)}>
            {label}
          </button>
        ))}
      </div>

      <section className="card result" aria-live="polite">
        {failed && (
          <>
            <p>We couldn’t load your profit. Check that ServeOS is running, then try again.</p>
            <button type="button" className="retry" onClick={() => setAttempt(attempt + 1)}>
              Try again
            </button>
          </>
        )}
        {!failed && !summary && <p>Loading…</p>}
        {summary && <Profit summary={summary} />}
      </section>

      <div className="actions">
        <button type="button" className="primary" onClick={onAddSales}>Add sales</button>
        <button type="button" onClick={onAddExpense}>Add expense</button>
      </div>

      {summary?.expenseLines.length > 0 && (
        <ExpenseList
          key={period}
          lines={summary.expenseLines}
          onRemoved={() => {
            onMessage('Expense removed.');
            setAttempt(attempt + 1);
          }}
        />
      )}
    </>
  );
}

function Profit({ summary }) {
  const { sales, expenses, profit, from, to, daysWithoutSales } = summary;

  if (sales === 0 && expenses === 0) {
    return <p>No sales or expenses have been added for this period yet.</p>;
  }

  return (
    <>
      <h2>Profit</h2>
      <p className={profit < 0 ? 'profit loss' : 'profit'}>{formatMoney(profit)}</p>
      <p className="message">{profitMessage(profit)}</p>
      {daysWithoutSales > 0 && (
        <p className="warning">
          {from === to
            ? 'You haven’t entered sales for this day yet.'
            : `Sales are missing for ${daysWithoutSales} ${daysWithoutSales === 1 ? 'day' : 'days'}. If you were open, your real profit is higher than this.`}
        </p>
      )}

      <dl>
        <div>
          <dt>Sales</dt>
          <dd>{formatMoney(sales)}</dd>
        </div>
        <div>
          <dt>Expenses</dt>
          <dd>{formatMoney(expenses)}</dd>
        </div>
      </dl>

      <p className="note">This is an estimate, not tax accounting. Some costs, such as rent, are split across the month.</p>
    </>
  );
}
