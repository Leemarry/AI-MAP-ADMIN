export const truncate = (str, length = 20) => {
  if (!str) return ''
  return str.length > length ? str.substring(0, length) + '...' : str
}

export const capitalize = (str) => {
  if (!str) return ''
  return str.charAt(0).toUpperCase() + str.slice(1)
}
