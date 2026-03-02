import { useEffect, useState } from 'react'

const API = 'http://localhost:8080/api'

export default function App() {
  const [token, setToken] = useState(localStorage.getItem('token') || '')
  const [role, setRole] = useState(localStorage.getItem('role') || '')
  const [username, setUsername] = useState(localStorage.getItem('username') || '')
  const [resources, setResources] = useState([])
  const [bookings, setBookings] = useState([])
  const [form, setForm] = useState({ resourceId: '', date: '', startTime: '', endTime: '', purpose: '', expectedAttendees: '' })
  const [login, setLogin] = useState({ username: 'user', password: 'user123' })
  const [message, setMessage] = useState('')

  const headers = token ? { Authorization: `Bearer ${token}`, 'Content-Type': 'application/json' } : {}

  useEffect(() => { if (token) loadResources() }, [token])
  useEffect(() => { if (token) loadBookings() }, [token, role])

  async function api(path, options = {}) {
    const res = await fetch(`${API}${path}`, options)
    const data = await res.json().catch(() => ({}))
    if (!res.ok) throw new Error(data.error || JSON.stringify(data.errors) || 'Request failed')
    return data
  }

  async function handleLogin(e) {
    e.preventDefault()
    try {
      const data = await api('/auth/login', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(login) })
      setToken(data.token); setRole(data.role); setUsername(data.username)
      localStorage.setItem('token', data.token); localStorage.setItem('role', data.role); localStorage.setItem('username', data.username)
    } catch (e) { setMessage(e.message) }
  }

  async function loadResources() { setResources(await api('/resources', { headers })) }
  async function loadBookings() {
    const endpoint = role === 'ADMIN' ? '/admin/bookings' : '/user/bookings'
    setBookings(await api(endpoint, { headers }))
  }

  async function createBooking(e) {
    e.preventDefault()
    try {
      await api('/user/bookings', { method: 'POST', headers, body: JSON.stringify({ ...form, resourceId: Number(form.resourceId), expectedAttendees: form.expectedAttendees ? Number(form.expectedAttendees) : null }) })
      setMessage('Booking submitted as PENDING')
      setForm({ resourceId: '', date: '', startTime: '', endTime: '', purpose: '', expectedAttendees: '' })
      loadBookings()
    } catch (e) { setMessage(e.message) }
  }

  async function action(id, type) {
    try {
      const options = { method: 'PATCH', headers }
      if (type === 'reject') {
        const reason = prompt('Enter rejection reason')
        options.body = JSON.stringify({ reason })
      }
      await api(`/admin/bookings/${id}/${type}`, options)
      loadBookings()
    } catch (e) { setMessage(e.message) }
  }

  async function cancel(id) { await api(`/user/bookings/${id}/cancel`, { method: 'PATCH', headers }); loadBookings() }

  if (!token) return <div className='container'><h1>Campus Nexus</h1><form onSubmit={handleLogin} className='card'>
    <h2>Login</h2><input placeholder='username' value={login.username} onChange={e => setLogin({ ...login, username: e.target.value })} />
    <input type='password' placeholder='password' value={login.password} onChange={e => setLogin({ ...login, password: e.target.value })} />
    <button>Login</button><p>Demo users: user/user123 or admin/admin123</p>{message && <p>{message}</p>}</form></div>

  return <div className='container'>
    <h1>Campus Nexus Booking Management</h1>
    <p>Logged in as {username} ({role}) <button onClick={() => { localStorage.clear(); location.reload() }}>Logout</button></p>
    {message && <p className='msg'>{message}</p>}
    {role === 'USER' && <form onSubmit={createBooking} className='card'>
      <h2>Create Booking Request</h2>
      <select value={form.resourceId} onChange={e => setForm({ ...form, resourceId: e.target.value })} required><option value=''>Select resource</option>{resources.map(r => <option key={r.id} value={r.id}>{r.name} ({r.category})</option>)}</select>
      <input type='date' value={form.date} onChange={e => setForm({ ...form, date: e.target.value })} required />
      <input type='time' value={form.startTime} onChange={e => setForm({ ...form, startTime: e.target.value })} required />
      <input type='time' value={form.endTime} onChange={e => setForm({ ...form, endTime: e.target.value })} required />
      <input placeholder='Purpose' value={form.purpose} onChange={e => setForm({ ...form, purpose: e.target.value })} required />
      <input type='number' placeholder='Expected attendees' value={form.expectedAttendees} onChange={e => setForm({ ...form, expectedAttendees: e.target.value })} />
      <button>Create</button>
    </form>}

    <div className='card'>
      <h2>{role === 'ADMIN' ? 'All Bookings' : 'My Bookings'}</h2>
      <table><thead><tr><th>ID</th><th>Resource</th><th>Date</th><th>Time</th><th>User</th><th>Status</th><th>Actions</th></tr></thead>
      <tbody>{bookings.map(b => <tr key={b.id}><td>{b.id}</td><td>{b.resource.name}</td><td>{b.date}</td><td>{b.startTime} - {b.endTime}</td><td>{b.requester.username}</td><td>{b.status}{b.rejectionReason ? ` (${b.rejectionReason})` : ''}{b.checkedInAt ? ' ✅ checked in' : ''}</td><td>
        {role === 'ADMIN' && b.status === 'PENDING' && <><button onClick={() => action(b.id, 'approve')}>Approve</button><button onClick={() => action(b.id, 'reject')}>Reject</button></>}
        {role === 'USER' && b.status === 'APPROVED' && <button onClick={() => cancel(b.id)}>Cancel</button>}
        {role === 'USER' && b.status === 'APPROVED' && <small>QR: {b.qrToken}</small>}
      </td></tr>)}</tbody></table>
    </div>
  </div>
}
