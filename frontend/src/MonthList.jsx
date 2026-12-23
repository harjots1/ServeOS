import { formatMoney } from './format.js';
import { monthName } from './periods.js';

export default function MonthList({ months, onOpen }) {
  return (
    <section className="card">
      <h2 className="title">Month by month</h2>
      <ul className="lines">
        {months.map(({ month, sales, expenses, profit }) => {
          const empty = sales === 0 && expenses === 0;
          return (
            <li key={month}>
              <button type="button" className="month" onClick={() => onOpen(month)}>
                <span>
                  <strong>{monthName(month)}</strong>
                  <small>
                    {empty ? 'Nothing entered' : `${formatMoney(sales)} sales, ${formatMoney(expenses)} expenses`}
                  </small>
                </span>
                {!empty && <strong className={profit < 0 ? 'number loss' : 'number'}>{formatMoney(profit)}</strong>}
              </button>
            </li>
          );
        })}
      </ul>
    </section>
  );
}
