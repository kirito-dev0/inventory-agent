async function request(url, options = {}) {
  const response = await fetch(url, {
    headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
    ...options
  })
  const body = await response.json()
  if (body.code && body.code !== 'OK') {
    throw new Error(body.message || body.code)
  }
  return body.data
}

export const bizApi = {
  skus: (params = {}) => {
    const query = new URLSearchParams(params).toString()
    return request(`/biz/api/skus${query ? `?${query}` : ''}`)
  },
  suggestions: () => request('/biz/api/suggestions'),
  suggestion: (no) => request(`/biz/api/suggestions/${no}`),
  createSuggestion: () => request('/biz/api/suggestions', { method: 'POST', body: JSON.stringify({ salesWindowDays: 7, topN: 10, coverDays: 7 }) }),
  confirm: (no) => request(`/biz/api/suggestions/${no}/confirm`, { method: 'POST', body: JSON.stringify({ source: 'BUTTON' }) }),
  cancel: (no) => request(`/biz/api/suggestions/${no}/cancel`, { method: 'POST', body: '{}' }),
  ledgers: (params = {}) => {
    const query = new URLSearchParams(params).toString()
    return request(`/biz/api/ledgers${query ? `?${query}` : ''}`)
  },
  reset: () => request('/biz/api/demo/reset', { method: 'POST', body: JSON.stringify({ confirm: true }) })
}

export const inspectApi = {
  snapshot: (conversationId = 'c_10001_demo') => request(`/inspect/api/snapshot?conversationId=${encodeURIComponent(conversationId)}`)
}

export const agentApi = {
  createSession: () => request('/agent/api/chat/sessions', { method: 'POST', body: '{}' }),
  send: (conversationId, query) => request('/agent/api/chat/messages', { method: 'POST', body: JSON.stringify({ conversationId, query }) }),
  events: (conversationId, cursor) => request(`/agent/api/chat/sessions/${conversationId}/events${cursor ? `?cursor=${encodeURIComponent(cursor)}` : ''}`),
  runtime: (conversationId) => request(`/agent/api/chat/sessions/${conversationId}/runtime`),
  history: (conversationId) => request(`/agent/api/history?conversationId=${conversationId}`),
  reset: () => request('/agent/api/demo/reset', { method: 'POST', body: '{}' })
}
