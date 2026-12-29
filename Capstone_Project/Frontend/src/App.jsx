import { useEffect, useState } from 'react';
import { eventHubApi } from './api';

export default function App() {
  const [auth, setAuth] = useState(() => {
    const saved = sessionStorage.getItem('eventhub_auth');
    return saved ? JSON.parse(saved) : null;
  });
  const [authMode, setAuthMode] = useState('login');
  const [authForm, setAuthForm] = useState({ username: 'student', email: '', password: '', role: 'ATTENDEE' });

  const [tab, setTab] = useState('events');
  const [status, setStatus] = useState({ type: '', text: '' });

  // Events & Categories
  const [events, setEvents] = useState([]);
  const [categories, setCategories] = useState([]);
  const [filters, setFilters] = useState({ q: '', city: '', categoryId: '', maxPrice: '' });
  const [newEvent, setNewEvent] = useState({
    title: '', description: '', city: 'Bengaluru', venue: '', eventDate: '', ticketPrice: 299, totalSeats: 100, categoryId: 1,
  });

  // Booking & Payment
  const [selectedEvent, setSelectedEvent] = useState(null);
  const [qty, setQty] = useState(1);
  const [payMethod, setPayMethod] = useState('UPI');
  const [tickets, setTickets] = useState([]);

  // Check-in & Reports
  const [checkInCode, setCheckInCode] = useState('');
  const [checkIns, setCheckIns] = useState([]);
  const [report, setReport] = useState(null);

  const flash = (type, text) => setStatus({ type, text });

  const loadPublic = async () => {
    try {
      const [ev, cats] = await Promise.all([eventHubApi.searchEvents(filters), eventHubApi.getCategories()]);
      setEvents(ev);
      setCategories(cats);
    } catch (err) {
      flash('error', `API Gateway unreachable (${err.message}). Start backend services on :8080.`);
    }
  };

  const loadPrivate = async (currentAuth) => {
    if (!currentAuth?.token) return;
    try {
      const [tks, cis, rep] = await Promise.all([
        eventHubApi.getTickets(currentAuth.role === 'ATTENDEE' ? currentAuth.username : '', currentAuth.token),
        eventHubApi.getCheckIns(currentAuth.token),
        eventHubApi.getReportSummary(currentAuth.token),
      ]);
      setTickets(tks);
      setCheckIns(cis);
      setReport(rep);
    } catch {
      // Optional downstream services may still be starting
    }
  };

  useEffect(() => { loadPublic(); }, []);
  useEffect(() => { if (auth) loadPrivate(auth); }, [auth]);

  const handleAuth = async (e) => {
    e.preventDefault();
    flash('', '');
    try {
      const data = authMode === 'login'
        ? await eventHubApi.login(authForm.username, authForm.password)
        : await eventHubApi.register(authForm);
      sessionStorage.setItem('eventhub_auth', JSON.stringify(data));
      setAuth(data);
      setTab('events');
      flash('success', `Welcome, ${data.username} (${data.role})!`);
    } catch (err) {
      flash('error', err.message);
    }
  };

  const logout = () => {
    sessionStorage.removeItem('eventhub_auth');
    setAuth(null);
    setTickets([]);
  };

  const handleCreateEvent = async (e) => {
    e.preventDefault();
    try {
      await eventHubApi.createEvent({
        title: newEvent.title,
        description: newEvent.description,
        city: newEvent.city,
        venue: newEvent.venue,
        eventDate: newEvent.eventDate,
        ticketPrice: Number(newEvent.ticketPrice),
        totalSeats: Number(newEvent.totalSeats),
        availableSeats: Number(newEvent.totalSeats),
        category: { id: Number(newEvent.categoryId) },
      }, auth.token);
      setNewEvent({ title: '', description: '', city: 'Bengaluru', venue: '', eventDate: '', ticketPrice: 299, totalSeats: 100, categoryId: 1 });
      flash('success', 'Event created successfully!');
      loadPublic();
    } catch (err) { flash('error', err.message); }
  };

  const handleBookAndPay = async (e) => {
    e.preventDefault();
    if (!auth) return flash('error', 'Please sign in first to book tickets.');
    const totalAmount = Number(selectedEvent.ticketPrice) * Number(qty);
    try {
      await eventHubApi.reserveSeats(selectedEvent.id, qty, auth.token);
      const ticket = await eventHubApi.bookTicket({
        eventId: selectedEvent.id,
        eventTitle: selectedEvent.title,
        attendeeUsername: auth.username,
        quantity: Number(qty),
        totalAmount,
      }, auth.token);
      await eventHubApi.processPayment({
        ticketCode: ticket.ticketCode,
        payerUsername: auth.username,
        amount: totalAmount,
        method: payMethod,
      }, auth.token);
      setSelectedEvent(null);
      setTab('tickets');
      flash('success', `Booked & Paid! Your QR pass ${ticket.ticketCode} is ready.`);
      loadPublic();
      loadPrivate(auth);
    } catch (err) { flash('error', err.message); }
  };

  const handleCheckIn = async (e) => {
    e.preventDefault();
    const code = checkInCode.trim().toUpperCase();
    try {
      const ticket = await eventHubApi.getTicketByCode(code, auth.token);
      await eventHubApi.checkIn({
        ticketCode: ticket.ticketCode,
        eventId: ticket.eventId,
        attendeeUsername: ticket.attendeeUsername,
      }, auth.token);
      setCheckInCode('');
      flash('success', `Checked in ${ticket.attendeeUsername} for "${ticket.eventTitle}"!`);
      loadPrivate(auth);
    } catch (err) { flash('error', err.message); }
  };

  if (!auth && tab === 'auth') {
    return (
      <div className="auth-wrap">
        <form className="card auth-card" onSubmit={handleAuth}>
          <h1>EventHub</h1>
          <p className="muted">{authMode === 'login' ? 'Sign in to book tickets or manage events' : 'Create your EventHub account'}</p>
          {status.text && <div className={`alert ${status.type}`}>{status.text}</div>}
          <input placeholder="Username" value={authForm.username} onChange={(e) => setAuthForm({ ...authForm, username: e.target.value })} required />
          {authMode === 'register' && (
            <>
              <input type="email" placeholder="Email" value={authForm.email} onChange={(e) => setAuthForm({ ...authForm, email: e.target.value })} required />
              <select value={authForm.role} onChange={(e) => setAuthForm({ ...authForm, role: e.target.value })}>
                <option value="ATTENDEE">Attendee / Student</option>
                <option value="ORGANIZER">Event Organizer</option>
              </select>
            </>
          )}
          <input type="password" placeholder="Password" value={authForm.password} onChange={(e) => setAuthForm({ ...authForm, password: e.target.value })} required />
          <button type="submit">{authMode === 'login' ? 'Sign In' : 'Register'}</button>
          <button type="button" className="secondary" onClick={() => setAuthMode(authMode === 'login' ? 'register' : 'login')}>
            {authMode === 'login' ? 'Need an account? Register' : 'Already registered? Sign In'}
          </button>
          <button type="button" className="link-btn" onClick={() => setTab('events')}>← Back to Events</button>
          <small className="muted">Demo: student/student123 | organizer/org123 | admin/admin123</small>
        </form>
      </div>
    );
  }

  return (
    <div className="container">
      <header className="topbar">
        <div>
          <h1>EventHub</h1>
          <p className="muted">Event Management & QR Ticket Booking Platform</p>
        </div>
        <div className="actions">
          {auth ? (
            <>
              <span className="pill">{auth.username} · {auth.role}</span>
              <button className="secondary" onClick={logout}>Logout</button>
            </>
          ) : (
            <button onClick={() => setTab('auth')}>Sign In / Register</button>
          )}
        </div>
      </header>

      <nav className="tabs">
        <button className={tab === 'events' ? 'active' : 'secondary'} onClick={() => setTab('events')}>Events</button>
        {auth && <button className={tab === 'tickets' ? 'active' : 'secondary'} onClick={() => setTab('tickets')}>My QR Tickets</button>}
        {auth && (auth.role === 'ORGANIZER' || auth.role === 'ADMIN') && (
          <>
            <button className={tab === 'create' ? 'active' : 'secondary'} onClick={() => setTab('create')}>Create Event</button>
            <button className={tab === 'checkin' ? 'active' : 'secondary'} onClick={() => setTab('checkin')}>Check-In</button>
            <button className={tab === 'reports' ? 'active' : 'secondary'} onClick={() => setTab('reports')}>Reports</button>
          </>
        )}
      </nav>

      {status.text && <div className={`alert ${status.type}`}>{status.text}</div>}

      {tab === 'events' && (
        <>
          <form className="card filter-bar" onSubmit={(e) => { e.preventDefault(); loadPublic(); }}>
            <input placeholder="Search events..." value={filters.q} onChange={(e) => setFilters({ ...filters, q: e.target.value })} />
            <input placeholder="City" value={filters.city} onChange={(e) => setFilters({ ...filters, city: e.target.value })} />
            <select value={filters.categoryId} onChange={(e) => setFilters({ ...filters, categoryId: e.target.value })}>
              <option value="">All Categories</option>
              {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
            </select>
            <input type="number" placeholder="Max ₹" value={filters.maxPrice} onChange={(e) => setFilters({ ...filters, maxPrice: e.target.value })} />
            <button type="submit">Filter</button>
          </form>

          <div className="grid">
            {events.map((ev) => (
              <article key={ev.id} className="card event-card">
                <span className="badge">{ev.category?.name || 'Event'}</span>
                <h3>{ev.title}</h3>
                <p className="muted">{ev.description}</p>
                <p><strong>{ev.city}</strong> · {ev.venue}</p>
                <p>{ev.eventDate} · Seats left: {ev.availableSeats}/{ev.totalSeats}</p>
                <div className="event-footer">
                  <span className="price">₹{ev.ticketPrice}</span>
                  <div className="actions">
                    {auth && (auth.role === 'ORGANIZER' || auth.role === 'ADMIN') && (
                      <button
                        type="button"
                        className="secondary"
                        onClick={async () => {
                          try {
                            await eventHubApi.deleteEvent(ev.id, auth.token);
                            flash('success', `Deleted "${ev.title}".`);
                            loadPublic();
                          } catch (err) { flash('error', err.message); }
                        }}
                      >
                        Delete
                      </button>
                    )}
                    <button
                      disabled={ev.availableSeats <= 0}
                      onClick={() => {
                        if (!auth) {
                          setTab('auth');
                          flash('error', 'Please sign in first to book tickets.');
                          return;
                        }
                        setSelectedEvent(ev);
                        setQty(1);
                      }}
                    >
                      {ev.availableSeats > 0 ? 'Book Ticket' : 'Sold Out'}
                    </button>
                  </div>
                </div>
              </article>
            ))}
          </div>
        </>
      )}

      {selectedEvent && (
        <div className="modal-backdrop">
          <form className="card modal" onSubmit={handleBookAndPay}>
            <h2>Book: {selectedEvent.title}</h2>
            <p className="muted">{selectedEvent.venue}, {selectedEvent.city} · ₹{selectedEvent.ticketPrice}/ticket</p>
            <label>Quantity <input type="number" min="1" max={selectedEvent.availableSeats} value={qty} onChange={(e) => setQty(e.target.value)} /></label>
            <label>Payment Method
              <select value={payMethod} onChange={(e) => setPayMethod(e.target.value)}>
                <option value="UPI">UPI</option><option value="CARD">Card</option><option value="NETBANKING">Net Banking</option>
              </select>
            </label>
            <p className="price">Total: ₹{Number(selectedEvent.ticketPrice) * Number(qty)}</p>
            <div className="actions">
              <button type="submit">Pay & Generate QR Pass</button>
              <button type="button" className="secondary" onClick={() => setSelectedEvent(null)}>Cancel</button>
            </div>
          </form>
        </div>
      )}

      {tab === 'tickets' && (
        <div className="grid">
          {tickets.map((t) => (
            <div key={t.id} className="card ticket-card">
              <h3>{t.eventTitle}</h3>
              <p><strong>Pass Code:</strong> {t.ticketCode}</p>
              <p>Attendee: {t.attendeeUsername} · Qty: {t.quantity} · ₹{t.totalAmount}</p>
              {t.qrCodeBase64 && <img className="qr" src={t.qrCodeBase64} alt={`QR ${t.ticketCode}`} />}
              <span className="badge">{t.status}</span>
            </div>
          ))}
          {tickets.length === 0 && <p className="muted">No tickets booked yet.</p>}
        </div>
      )}

      {tab === 'create' && (
        <form className="card form-grid" onSubmit={handleCreateEvent}>
          <h2>Create New Event</h2>
          <input placeholder="Event Title" value={newEvent.title} onChange={(e) => setNewEvent({ ...newEvent, title: e.target.value })} required />
          <input placeholder="City" value={newEvent.city} onChange={(e) => setNewEvent({ ...newEvent, city: e.target.value })} required />
          <input placeholder="Venue" value={newEvent.venue} onChange={(e) => setNewEvent({ ...newEvent, venue: e.target.value })} required />
          <input type="date" value={newEvent.eventDate} onChange={(e) => setNewEvent({ ...newEvent, eventDate: e.target.value })} required />
          <input type="number" placeholder="Price (INR)" value={newEvent.ticketPrice} onChange={(e) => setNewEvent({ ...newEvent, ticketPrice: e.target.value })} required />
          <input type="number" placeholder="Total Seats" value={newEvent.totalSeats} onChange={(e) => setNewEvent({ ...newEvent, totalSeats: e.target.value })} required />
          <select value={newEvent.categoryId} onChange={(e) => setNewEvent({ ...newEvent, categoryId: e.target.value })}>
            {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
          </select>
          <textarea placeholder="Event description..." value={newEvent.description} onChange={(e) => setNewEvent({ ...newEvent, description: e.target.value })} />
          <button type="submit">Publish Event</button>
        </form>
      )}

      {tab === 'checkin' && (
        <section className="card">
          <h2>Event Check-In Verification</h2>
          <form className="filter-bar" onSubmit={handleCheckIn}>
            <input placeholder="Scan / enter ticket code (e.g. EVH-1A2B3C4D)" value={checkInCode} onChange={(e) => setCheckInCode(e.target.value)} required />
            <button type="submit">Verify & Check In</button>
          </form>
          <table>
            <thead><tr><th>Ticket Code</th><th>Event ID</th><th>Verified By</th><th>Time</th></tr></thead>
            <tbody>{checkIns.map((c) => <tr key={c.id}><td>{c.ticketCode}</td><td>{c.eventId}</td><td>{c.verifiedBy}</td><td>{c.checkedInAt}</td></tr>)}</tbody>
          </table>
        </section>
      )}

      {tab === 'reports' && (
        <section className="stats-grid">
          <div className="card stat"><span className="muted">Total Events</span><h2>{report?.totalEvents ?? events.length}</h2></div>
          <div className="card stat"><span className="muted">Tickets Sold</span><h2>{report?.totalTicketsBooked ?? tickets.length}</h2></div>
          <div className="card stat"><span className="muted">Checked In</span><h2>{report?.totalCheckIns ?? checkIns.length}</h2></div>
          <div className="card stat"><span className="muted">Revenue</span><h2>₹{report?.totalRevenue ?? 0}</h2></div>
          <div className="card stat"><span className="muted">Attendance Rate</span><h2>{report?.attendanceRate ?? 0}%</h2></div>
        </section>
      )}
    </div>
  );
}
