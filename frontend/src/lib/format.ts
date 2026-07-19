const numberFmt = new Intl.NumberFormat('en-IN', { maximumFractionDigits: 2 });
const currencyFmt = new Intl.NumberFormat('en-IN', {
  style: 'currency',
  currency: 'INR',
  maximumFractionDigits: 2,
});

const DASH = '—';

export function formatNumber(value: number | null | undefined): string {
  if (value == null) return DASH;
  return numberFmt.format(value);
}

export function formatKg(value: number | null | undefined): string {
  if (value == null) return DASH;
  return `${numberFmt.format(value)} kg`;
}

export function formatCurrency(value: number | null | undefined): string {
  if (value == null) return DASH;
  return currencyFmt.format(value);
}

/** Format a backend `LocalDate` ("YYYY-MM-DD") without timezone drift. */
export function formatDate(value: string | null | undefined): string {
  if (!value) return DASH;
  const match = /^(\d{4})-(\d{2})-(\d{2})/.exec(value);
  if (match) {
    const date = new Date(Number(match[1]), Number(match[2]) - 1, Number(match[3]));
    return date.toLocaleDateString('en-IN', { year: 'numeric', month: 'short', day: 'numeric' });
  }
  return value;
}

/** Format a backend `LocalDateTime` ("YYYY-MM-DDTHH:mm:ss") as a readable date + time. */
export function formatDateTime(value: string | null | undefined): string {
  if (!value) return DASH;
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return value;
  return date.toLocaleString('en-IN', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
    hour: 'numeric',
    minute: '2-digit',
  });
}

/** Today's date as "YYYY-MM-DD" for date-input defaults. */
export function todayIso(): string {
  const now = new Date();
  const year = now.getFullYear();
  const month = String(now.getMonth() + 1).padStart(2, '0');
  const day = String(now.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
}
