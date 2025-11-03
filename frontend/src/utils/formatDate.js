export function formatDateISO(d) {
  if (!d) return ''
  return new Date(d).toLocaleDateString()
}

export function formatCurrency(v, locale = 'en-US', currency = 'USD') {
  return new Intl.NumberFormat(locale, { style: 'currency', currency }).format(Number(v || 0))
}
