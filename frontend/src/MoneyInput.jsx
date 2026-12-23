export default function MoneyInput({ label, value, onChange }) {
  return (
    <label className="field">
      {label}
      <span className="money">
        <input
          type="text"
          inputMode="decimal"
          autoComplete="off"
          placeholder="0.00"
          value={value}
          onChange={(event) => onChange(event.target.value)}
        />
      </span>
    </label>
  );
}
