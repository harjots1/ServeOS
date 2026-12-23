const dollars = new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' });

// 1185 becomes "$1,185.00"
export function formatMoney(amount) {
  return dollars.format(amount);
}

// Turns what someone typed, such as "$1,250.50", into a number. Returns null if it isn't money.
export function parseMoney(text) {
  const cleaned = text.replace(/[$,\s]/g, '');
  return /^\d{1,10}(\.\d{1,2})?$/.test(cleaned) ? Number(cleaned) : null;
}

// Today's date where the restaurant is, such as "2026-12-22".
// toISOString() would use London time and switch to tomorrow during dinner service.
export function toDateText(date) {
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${date.getFullYear()}-${month}-${day}`;
}

// "2026-12-22" becomes "Dec 22"
export function shortDate(dateText) {
  const [year, month, day] = dateText.split('-').map(Number);
  return new Date(year, month - 1, day).toLocaleDateString('en-US', { month: 'short', day: 'numeric' });
}

export function profitMessage(profit) {
  if (profit > 0) {
    return 'You made money.';
  }
  if (profit < 0) {
    return 'You lost money.';
  }
  return 'You broke even.';
}
