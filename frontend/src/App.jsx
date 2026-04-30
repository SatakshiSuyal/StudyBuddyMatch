import { useCallback, useEffect, useState } from 'react'
import {
  createSession,
  getMatches,
  listSessions,
  pairSessions
} from './api.js'
import './App.css'

function formatRange(startIso, endIso) {
  try {
    const a = new Date(startIso)
    const b = new Date(endIso)
    const opts = { month: 'short', day: 'numeric', hour: 'numeric', minute: '2-digit' }
    return `${a.toLocaleString(undefined, opts)} → ${b.toLocaleString(undefined, opts)}`
  } catch {
    return `${startIso} → ${endIso}`
  }
}

export default function App() {
  const [sessions, setSessions] = useState([])
  const [filterCourse, setFilterCourse] = useState('')
  const [loadingList, setLoadingList] = useState(false)
  const [listErr, setListErr] = useState(null)

  const [form, setForm] = useState({
    ownerLabel: '',
    courseCode: '',
    topic: '',
    windowStart: '',
    windowEnd: '',
    tags: '',
    location: ''
  })
  const [createBusy, setCreateBusy] = useState(false)
  const [createErr, setCreateErr] = useState(null)

  const [selectedId, setSelectedId] = useState(null)
  const [matches, setMatches] = useState([])
  const [matchBusy, setMatchBusy] = useState(false)
  const [matchErr, setMatchErr] = useState(null)
  const [pairBusy, setPairBusy] = useState(null)

  const refresh = useCallback(async () => {
    setLoadingList(true)
    setListErr(null)
    try {
      const data = await listSessions(filterCourse || undefined)
      setSessions(data)
    } catch (e) {
      setListErr(e.message)
    } finally {
      setLoadingList(false)
    }
  }, [filterCourse])

  useEffect(() => {
    refresh()
  }, [refresh])

  async function onCreate(e) {
    e.preventDefault()
    setCreateBusy(true)
    setCreateErr(null)
    try {
      const tags = form.tags
        .split(',')
        .map((t) => t.trim())
        .filter(Boolean)
      const body = {
        ownerLabel: form.ownerLabel || undefined,
        courseCode: form.courseCode.trim(),
        topic: form.topic.trim(),
        windowStart: new Date(form.windowStart).toISOString(),
        windowEnd: new Date(form.windowEnd).toISOString(),
        tags,
        location: form.location.trim() || undefined,
        notes: [],
        meta: { source: 'web-demo' }
      }
      await createSession(body)
      setForm((f) => ({
        ...f,
        courseCode: '',
        topic: '',
        tags: ''
      }))
      await refresh()
    } catch (e) {
      setCreateErr(e.message)
    } finally {
      setCreateBusy(false)
    }
  }

  async function loadMatches(id) {
    setSelectedId(id)
    setMatchBusy(true)
    setMatchErr(null)
    setMatches([])
    try {
      const m = await getMatches(id)
      setMatches(m)
    } catch (e) {
      setMatchErr(e.message)
    } finally {
      setMatchBusy(false)
    }
  }

  async function onPair(otherId) {
    if (!selectedId) return
    setPairBusy(otherId)
    setMatchErr(null)
    try {
      await pairSessions(selectedId, otherId)
      await refresh()
      await loadMatches(selectedId)
    } catch (e) {
      setMatchErr(e.message)
    } finally {
      setPairBusy(null)
    }
  }

  const selected = sessions.find((s) => s.id === selectedId)

  return (
    <div className="app">
      <header className="hero">
        <span className="pill">Lab pair roulette</span>
        <h1>Study Buddy Match</h1>
        <p>
          Post a course, topic, and time window. The API finds others with the same course and
          overlapping hours — MongoDB holds flexible session docs; Java applies the match rules.
        </p>
      </header>

      <div className="grid">
        <section className="panel">
          <h2>Post a session</h2>
          <form onSubmit={onCreate}>
            <div className="field">
              <label htmlFor="owner">Your name (optional)</label>
              <input
                id="owner"
                value={form.ownerLabel}
                onChange={(e) => setForm({ ...form, ownerLabel: e.target.value })}
                placeholder="Alex"
              />
            </div>
            <div className="field">
              <label htmlFor="course">Course code</label>
              <input
                id="course"
                required
                value={form.courseCode}
                onChange={(e) => setForm({ ...form, courseCode: e.target.value })}
                placeholder="CS 101"
                className="mono"
              />
            </div>
            <div className="field">
              <label htmlFor="topic">Topic</label>
              <input
                id="topic"
                required
                value={form.topic}
                onChange={(e) => setForm({ ...form, topic: e.target.value })}
                placeholder="Graph algorithms — midterm prep"
              />
            </div>
            <div className="row two">
              <div className="field">
                <label htmlFor="ws">Window start</label>
                <input
                  id="ws"
                  type="datetime-local"
                  required
                  value={form.windowStart}
                  onChange={(e) => setForm({ ...form, windowStart: e.target.value })}
                />
              </div>
              <div className="field">
                <label htmlFor="we">Window end</label>
                <input
                  id="we"
                  type="datetime-local"
                  required
                  value={form.windowEnd}
                  onChange={(e) => setForm({ ...form, windowEnd: e.target.value })}
                />
              </div>
            </div>
            <div className="field">
              <label htmlFor="tags">Tags (comma-separated)</label>
              <input
                id="tags"
                value={form.tags}
                onChange={(e) => setForm({ ...form, tags: e.target.value })}
                placeholder="library, focus, exam-week"
              />
            </div>
            <div className="field">
              <label htmlFor="loc">Location (optional)</label>
              <input
                id="loc"
                value={form.location}
                onChange={(e) => setForm({ ...form, location: e.target.value })}
                placeholder="Main library — 3rd floor"
              />
            </div>
            {createErr && <p className="error">{createErr}</p>}
            <button type="submit" className="btn btn-primary" disabled={createBusy}>
              {createBusy ? 'Saving…' : 'Publish session'}
            </button>
          </form>
        </section>

        <section className="panel">
          <h2>Open sessions</h2>
          <div className="field">
            <label htmlFor="filt">Filter by course</label>
            <input
              id="filt"
              value={filterCourse}
              onChange={(e) => setFilterCourse(e.target.value)}
              placeholder="Leave empty for all"
              className="mono"
            />
          </div>
          <button type="button" className="btn btn-ghost" onClick={refresh} disabled={loadingList}>
            {loadingList ? 'Loading…' : 'Refresh'}
          </button>
          {listErr && <p className="error">{listErr}</p>}
          <ul className="session-list">
            {sessions.map((s) => (
              <li
                key={s.id}
                className={selectedId === s.id ? 'selected' : ''}
                onClick={() => loadMatches(s.id)}
              >
                <div className="mono" style={{ fontSize: '0.75rem', opacity: 0.75 }}>
                  {s.id.slice(0, 8)}…
                </div>
                <strong>
                  {s.courseCode}
                  {s.ownerLabel ? ` · ${s.ownerLabel}` : ''}
                </strong>
                <div>{s.topic}</div>
                <div className="meta">{formatRange(s.windowStart, s.windowEnd)}</div>
                {s.pairedWithSessionId && (
                  <div className="meta" style={{ marginTop: '0.25rem' }}>
                    Paired with session {s.pairedWithSessionId.slice(0, 8)}…
                  </div>
                )}
              </li>
            ))}
          </ul>
        </section>

        <section className="panel full-width">
          <h2>Matches for selected session</h2>
          {!selectedId && (
            <p style={{ color: 'var(--muted)', margin: 0 }}>
              Click a session in the list to run the overlap matcher.
            </p>
          )}
          {selected && (
            <p style={{ marginTop: 0 }}>
              <strong>{selected.courseCode}</strong> — {selected.topic}
              <br />
              <span className="meta">{formatRange(selected.windowStart, selected.windowEnd)}</span>
            </p>
          )}
          {matchBusy && <p style={{ color: 'var(--muted)' }}>Finding overlaps…</p>}
          {matchErr && <p className="error">{matchErr}</p>}
          {!matchBusy && matches.length === 0 && selectedId && !matchErr && (
            <p style={{ color: 'var(--muted)' }}>No unpaired overlaps right now. Try another window or course.</p>
          )}
          {matches.map((m) => (
            <div key={m.id} className="match-card">
              <div>
                <span className="badge">Overlap</span>{' '}
                <strong>{m.courseCode}</strong> — {m.topic}
                <div className="meta">{formatRange(m.windowStart, m.windowEnd)}</div>
                {m.location && <div className="meta">{m.location}</div>}
              </div>
              <button
                type="button"
                className="btn btn-primary"
                disabled={!!pairBusy || !!selected?.pairedWithSessionId}
                onClick={() => onPair(m.id)}
              >
                {pairBusy === m.id ? 'Pairing…' : 'Confirm pair'}
              </button>
            </div>
          ))}
        </section>
      </div>

      <div className="sketch">
        <strong>One-sentence pitch:</strong> Tinder-style matching for study partners — same course,
        overlapping time windows, with MongoDB for flexible session shapes and Spring Boot for the
        rules.
      </div>
    </div>
  )
}
