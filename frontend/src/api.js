const base = import.meta.env.VITE_API_BASE ?? ''

async function handle(res) {
  if (!res.ok) {
    const text = await res.text()
    let msg = text
    try {
      const j = JSON.parse(text)
      msg = j.message || j.error || text
    } catch {
      /* use text */
    }
    throw new Error(msg || res.statusText)
  }
  if (res.status === 204) return null
  return res.json()
}

export function listSessions(course) {
  const q = course ? `?course=${encodeURIComponent(course)}` : ''
  return fetch(`${base}/api/sessions${q}`).then(handle)
}

export function createSession(body) {
  return fetch(`${base}/api/sessions`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body)
  }).then(handle)
}

export function getMatches(sessionId) {
  return fetch(`${base}/api/sessions/${sessionId}/matches`).then(handle)
}

export function pairSessions(sessionId, otherSessionId) {
  return fetch(`${base}/api/sessions/${sessionId}/pair`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ otherSessionId })
  }).then(handle)
}
