export const PERIODS = [
  { value: 'DAY', label: 'Day', current: 'Today' },
  { value: 'WEEK', label: 'Week', current: 'This week so far' },
  { value: 'MONTH', label: 'Month', current: 'This month so far' },
  { value: 'YEAR', label: 'Year', current: 'This year so far' },
];

const SHORT = { month: 'short', day: 'numeric' };

function format(date, options) {
  return date.toLocaleDateString('en-US', options);
}

// Move a date by whole days, months or years. JavaScript handles month ends for us:
// day 0 of a month means the last day of the month before it.
function startOf(period, date) {
  const [year, month, day] = [date.getFullYear(), date.getMonth(), date.getDate()];
  if (period === 'YEAR') return new Date(year, 0, 1);
  if (period === 'MONTH') return new Date(year, month, 1);
  // getDay() counts from Sunday, but our weeks start on Monday.
  if (period === 'WEEK') return new Date(year, month, day - ((date.getDay() + 6) % 7));
  return new Date(year, month, day);
}

function move(period, start, steps) {
  const [year, month, day] = [start.getFullYear(), start.getMonth(), start.getDate()];
  if (period === 'YEAR') return new Date(year + steps, 0, 1);
  if (period === 'MONTH') return new Date(year, month + steps, 1);
  return new Date(year, month, day + steps * (period === 'WEEK' ? 7 : 1));
}

// The first and last day to show. The current period stops today, because the rest hasn't happened.
export function getRange(period, date, now) {
  const today = startOf('DAY', now);
  const start = startOf(period, date);
  const next = move(period, start, 1);
  const end = new Date(next.getFullYear(), next.getMonth(), next.getDate() - 1);
  const isCurrent = start <= today && today <= end;
  return { start, end: isCurrent ? today : end, isCurrent };
}

export function shift(period, date, steps, now) {
  const moved = move(period, startOf(period, date), steps);
  return getRange(period, moved, now).isCurrent ? now : moved;
}

export function periodTitle(period, { start, end }) {
  if (period === 'YEAR') return String(start.getFullYear());
  if (period === 'MONTH') return format(start, { month: 'long', year: 'numeric' });
  if (period === 'WEEK') return `${format(start, SHORT)} – ${format(end, SHORT)}, ${end.getFullYear()}`;
  return format(start, { weekday: 'short', ...SHORT, year: 'numeric' });
}

// 1 becomes "January"
export function monthName(month) {
  return format(new Date(2000, month - 1, 1), { month: 'long' });
}
