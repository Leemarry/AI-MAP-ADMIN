import { RULE_DEFINITIONS } from '../data/mockData.js'

export const matchRule = (text) => {
  if (!text) return null

  let bestMatch = null
  let bestMatchLength = 0

  for (const rule of RULE_DEFINITIONS) {
    for (const pattern of rule.patterns) {
      if (text.includes(pattern)) {
        if (pattern.length > bestMatchLength) {
          bestMatch = rule
          bestMatchLength = pattern.length
        }
      }
    }
  }

  return bestMatch
}
