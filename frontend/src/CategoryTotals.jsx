import { categoryLabel } from './expenses.js';
import { formatMoney } from './format.js';

export default function CategoryTotals({ totals }) {
  return (
    <section className="card">
      <h2 className="title">Where your money went</h2>
      <ul className="shares">
        {totals.map(({ category, total, percent }) => (
          <li key={category}>
            <div className="share">
              <strong>{categoryLabel(category)}</strong>
              <span className="number">
                {percent === 0 ? 'Under 1%' : `${percent}%`}
                <strong>{formatMoney(total)}</strong>
              </span>
            </div>
            {/* The numbers above already say this, so screen readers can skip the bar. */}
            <div className="bar" aria-hidden="true">
              <div style={{ width: `${percent}%` }} />
            </div>
          </li>
        ))}
      </ul>
    </section>
  );
}
