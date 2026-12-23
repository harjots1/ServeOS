const dollars = new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' });

// 1185 becomes "$1,185.00"
export function formatMoney(amount) {
  return dollars.format(amount);
}

// Today's date where the restaurant is, such as "2026-12-22".
// toISOString() would use London time and switch to tomorrow during dinner service.
export function toDateText(date) {
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${date.getFullYear()}-${month}-${day}`;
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
