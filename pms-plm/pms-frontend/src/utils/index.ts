export function formatDate(date: string | Date, fmt = 'YYYY-MM-DD HH:mm:ss') {
  if (!date) return ''
  const d = new Date(date)
  const o: Record<string, number> = {
    'Y+': d.getFullYear(),
    'M+': d.getMonth() + 1,
    'D+': d.getDate(),
    'H+': d.getHours(),
    'm+': d.getMinutes(),
    's+': d.getSeconds(),
  }
  for (const k in o) {
    const reg = new RegExp('(' + k + ')')
    if (reg.test(fmt)) {
      fmt = fmt.replace(reg, (match) => String(o[k]).padStart(match.length, '0'))
    }
  }
  return fmt
}

export function downloadFile(url: string, filename: string) {
  const a = document.createElement('a')
  a.href = url
  a.download = filename
  a.click()
  a.remove()
}

export function exportTable(data: any[], columns: { prop: string; label: string }[], filename: string) {
  const header = columns.map((c) => c.label).join(',')
  const rows = data.map((row) => columns.map((c) => row[c.prop] || '').join(','))
  const csv = [header, ...rows].join('\n')
  const blob = new Blob(['\uFEFF' + csv], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  downloadFile(url, filename + '.csv')
  URL.revokeObjectURL(url)
}
