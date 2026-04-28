const MILEAGE_KEYS = ['mileage', 'milage', 'miltal']

const toNumberOrNull = (value) => {
  if (typeof value === 'number' && Number.isFinite(value)) {
    return value
  }

  if (typeof value === 'string' && value.trim() !== '') {
    const parsed = Number(value)
    if (Number.isFinite(parsed)) {
      return parsed
    }
  }

  return null
}

const findMileageRecursively = (input, seen) => {
  if (!input || typeof input !== 'object') {
    return null
  }

  if (seen.has(input)) {
    return null
  }

  seen.add(input)

  for (const [key, value] of Object.entries(input)) {
    const normalizedKey = key.toLowerCase()

    if (MILEAGE_KEYS.some((knownKey) => normalizedKey.includes(knownKey))) {
      const numeric = toNumberOrNull(value)
      if (numeric !== null) {
        return numeric
      }
    }

    if (value && typeof value === 'object') {
      const nested = findMileageRecursively(value, seen)
      if (nested !== null) {
        return nested
      }
    }
  }

  return null
}

export const extractMileage = (listing) => findMileageRecursively(listing, new WeakSet())
