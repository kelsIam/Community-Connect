//keeps HTTP requests in one place so we don't have to repeat fetch and error-handling logic in every component

export async function apiRequest(endpoint, options = {}) {
  const response = await fetch(endpoint, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...options.headers,
    },
  })

  const contentType = response.headers.get('content-type')
  const data = contentType?.includes('application/json')
    ? await response.json()
    : await response.text()

  if (!response.ok) {
    const message =
      typeof data === 'string'
        ? data
        : data.message || data.error || data.detail || 'Something went wrong.'

    throw new Error(message)
  }

  return data
}
