export function isValidUsername(str: string): boolean {
  return /^[a-zA-Z0-9_]{3,20}$/.test(str)
}

export function isValidPassword(str: string): boolean {
  return str.length >= 6
}

export function isExternal(path: string): boolean {
  return /^(https?:|mailto:|tel:)/.test(path)
}

export function isValidPhone(str: string): boolean {
  return /^1[3-9]\d{9}$/.test(str)
}

export function isValidEmail(str: string): boolean {
  return /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(str)
}
