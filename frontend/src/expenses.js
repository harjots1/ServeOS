// The values must match ExpenseCategory.java
export const CATEGORIES = [
  { value: 'FOOD', label: 'Food and groceries' },
  { value: 'STAFF', label: 'Staff' },
  { value: 'RENT', label: 'Rent' },
  { value: 'UTILITIES', label: 'Utilities' },
  { value: 'OTHER', label: 'Other' },
];

export function isSameExpense(first, second) {
  return first.date === second.date && first.amount === second.amount && first.category === second.category;
}
