import { useEffect, useMemo, useState, type FormEvent } from 'react';
import { Navigate, Route, Routes, useNavigate } from 'react-router-dom';
import { api, errorMessage } from './api';
import type { AuthResponse, Connection, Profile, User } from './types';
import { validateProfile, type ProfileErrors } from './validation';

type View = 'home' | 'discover' | 'requests' | 'connections';
const blankProfile: Profile = { name: '', email: '', role: '', location: '', about: '', skills: [], linkedinUrl: '', githubUrl: '' };
const navItems: [View, string, string][] = [['home', '\u2302', 'My profile'], ['discover', '\u2315', 'Send request'], ['requests', '\u21b1', 'Requests'], ['connections', '\u263a', 'Connections']];

function initials(name = '') { return name.split(/\s+/).filter(Boolean).slice(0, 2).map(part => part[0]).join('').toUpperCase() || 'P'; }
function Avatar({ name, large = false }: { name: string; large?: boolean }) {
  return <div className={`avatar ${large ? 'avatar-large' : ''}`}>{initials(name)}</div>;
}

export default function App() {
  const [token, setToken] = useState(() => localStorage.getItem('profile_token'));
  const [user, setUser] = useState<User | null>(() => {
    const raw = localStorage.getItem('profile_user');
    return raw ? JSON.parse(raw) as User : null;
  });
  const [profile, setProfile] = useState<Profile | null>(null);
  const [profileLoading, setProfileLoading] = useState(Boolean(token));
  const [theme, setTheme] = useState<'light' | 'dark'>(() => localStorage.getItem('profile_theme') === 'dark' ? 'dark' : 'light');
  const [view, setView] = useState<View>('home');
  const navigate = useNavigate();

  useEffect(() => {
    document.documentElement.dataset.theme = theme;
    localStorage.setItem('profile_theme', theme);
  }, [theme]);
  useEffect(() => {
    const expire = () => { setToken(null); setUser(null); setProfile(null); };
    window.addEventListener('auth-expired', expire);
    return () => window.removeEventListener('auth-expired', expire);
  }, []);
  useEffect(() => {
    if (!token) { setProfileLoading(false); return; }
    setProfileLoading(true);
    api.get<Profile>('/profiles/me')
      .then(response => setProfile(response.data))
      .catch(error => { if (error.response?.status === 404) setProfile(null); })
      .finally(() => setProfileLoading(false));
  }, [token]);

  function onAuth(data: AuthResponse) {
    localStorage.setItem('profile_token', data.token);
    localStorage.setItem('profile_user', JSON.stringify(data.user));
    setToken(data.token); setUser(data.user); setProfile(data.profile ?? null); navigate('/app');
  }
  function logout() {
    localStorage.removeItem('profile_token'); localStorage.removeItem('profile_user');
    setToken(null); setUser(null); setProfile(null); setView('home'); navigate('/');
  }
  const signedIn = Boolean(token && user);
  return <Routes>
    <Route path="/" element={signedIn ? <Navigate to="/app" replace /> : <AuthPage onAuth={onAuth} />} />
    <Route path="/app" element={signedIn && user ? <Shell user={user} profile={profile} profileLoading={profileLoading}
      setProfile={setProfile} view={view} setView={setView} theme={theme}
      toggleTheme={() => setTheme(current => current === 'light' ? 'dark' : 'light')} logout={logout} /> : <Navigate to="/" replace />} />
    <Route path="*" element={<Navigate to={signedIn ? '/app' : '/'} replace />} />
  </Routes>;
}

function AuthPage({ onAuth }: { onAuth: (data: AuthResponse) => void }) {
  const [mode, setMode] = useState<'login' | 'register'>('login');
  const [name, setName] = useState(''); const [email, setEmail] = useState(''); const [password, setPassword] = useState('');
  const [error, setError] = useState(''); const [busy, setBusy] = useState(false);
  async function submit(event: FormEvent) {
    event.preventDefault(); setError('');
    if (mode === 'register' && !/^[\p{L}][\p{L}\p{M} .'-]{1,79}$/u.test(name.trim())) return setError('Enter your full name (2–80 characters).');
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(email.trim())) return setError('Enter a valid email address.');
    if (password.length < 8 || password.length > 72) return setError('Password must be 8–72 characters.');
    setBusy(true);
    try {
      const { data } = await api.post<AuthResponse>(`/auth/${mode}`, mode === 'register'
        ? { name: name.trim(), email: email.trim(), password }
        : { email: email.trim(), password });
      onAuth(data);
    } catch (err) { setError(errorMessage(err)); }
    finally { setBusy(false); }
  }
  return <main className="auth-layout">
    <section className="auth-story">
      <div className="brand brand-light"><span className="brand-mark">p.</span><span>profile<span className="brand-dot">.</span></span></div>
      <div className="story-copy"><span className="eyebrow">YOUR SPACE TO GROW</span><h1>Your work<br />deserves a <em>good story.</em></h1>
        <p>A considered home for your experience, your craft, and the opportunities that move you forward.</p>
        <div className="story-pills"><span>Show what you do</span><span>Build your profile</span></div></div>
      <div className="story-footer">A more personal space for your professional story.</div>
    </section>
    <section className="auth-panel"><div className="auth-form-wrap">
      <div className="auth-topline">{mode === 'login' ? 'NEW AROUND HERE?' : 'ALREADY HAVE AN ACCOUNT?'}
        <button className="text-button" onClick={() => { setMode(mode === 'login' ? 'register' : 'login'); setError(''); }}>{mode === 'login' ? 'Create an account' : 'Sign in'}</button></div>
      <div className="auth-heading"><span className="eyebrow">{mode === 'login' ? 'WELCOME BACK' : 'A FRESH START'}</span>
        <h2>{mode === 'login' ? 'Good to see you.' : 'Make it yours.'}</h2><p>{mode === 'login' ? 'Sign in to pick up where you left off.' : 'Start by creating your account.'}</p></div>
      <form className="auth-form" onSubmit={submit}>
        {mode === 'register' && <label>Your name<input autoComplete="name" value={name} onChange={e => setName(e.target.value)} placeholder="Alex Morgan" /></label>}
        <label>Email address<input type="email" autoComplete="email" value={email} onChange={e => setEmail(e.target.value)} placeholder="you@example.com" /></label>
        <label>Password<input type="password" autoComplete={mode === 'login' ? 'current-password' : 'new-password'} value={password} onChange={e => setPassword(e.target.value)} placeholder="At least 8 characters" /></label>
        {error && <div className="alert-error" role="alert">{error}</div>}
        <button className="btn-primary" disabled={busy}>{busy ? 'One moment...' : mode === 'login' ? 'Sign in' : 'Create my account'} <span>→</span></button>
      </form><div className="auth-legal">Your professional story, kept in your hands.</div>
    </div><div className="auth-bottom">© Profile <span>Thoughtfully made for people doing good work.</span></div></section>
  </main>;
}

function Shell({ user, profile, profileLoading, setProfile, view, setView, theme, toggleTheme, logout }: {
  user: User; profile: Profile | null; profileLoading: boolean; setProfile: (profile: Profile | null) => void;
  view: View; setView: (view: View) => void; theme: string; toggleTheme: () => void; logout: () => void;
}) {
  const [editing, setEditing] = useState(false); const [toast, setToast] = useState(''); const [refresh, setRefresh] = useState(0);
  function saved(next: Profile) { setProfile(next); setEditing(false); setToast('Your profile is up to date.'); window.setTimeout(() => setToast(''), 3200); }
  return <div className="app-shell">
    <aside className="sidebar"><div className="brand"><span className="brand-mark">p.</span><span>profile<span className="brand-dot">.</span></span></div>
      <div className="side-label">WORKSPACE</div><nav>{navItems.map(([id, icon, label]) => <button key={id} className={view === id ? 'nav-item active' : 'nav-item'} onClick={() => setView(id)}><span className="nav-icon">{icon}</span>{label}</button>)}</nav>
      <div className="sidebar-bottom"><div className="side-note"><span className="note-icon">✳</span><span>Your next opportunity might start with a thoughtful introduction.</span></div>
        <button className="nav-item" onClick={toggleTheme}><span className="nav-icon">{theme === 'light' ? '☾' : '☼'}</span>{theme === 'light' ? 'Dark appearance' : 'Light appearance'}</button>
        <button className="nav-item" onClick={logout}><span className="nav-icon">↪</span>Sign out</button>
        <div className="user-mini"><Avatar name={profile?.name || user.name} /><div className="user-mini-copy"><b>{profile?.name || user.name}</b><span>{profile?.role || 'Add your role'}</span></div></div>
      </div>
    </aside>
    <main className="main-area"><header className="topbar"><div className="breadcrumb">Workspace <span>/</span> <b>{view === 'home' ? 'My profile' : view === 'discover' ? 'Send request' : view === 'requests' ? 'Requests' : 'Connections'}</b></div>
      <div className="top-actions"><span className="top-date">A little space for your next chapter.</span><button className="theme-button" onClick={toggleTheme} aria-label="Toggle color theme">{theme === 'light' ? '☾' : '☼'}</button><Avatar name={profile?.name || user.name} /></div></header>
      <div className="page-content">{view === 'home' ? <Home profile={profile} profileLoading={profileLoading} editing={editing} setEditing={setEditing} saved={saved} user={user}
        onDelete={profile ? async () => { await api.delete('/profiles/me'); setProfile(null); setEditing(false); } : undefined} />
        : view === 'discover' ? <Discover onRequestSent={() => setRefresh(value => value + 1)} />
          : view === 'requests' ? <ConnectionList refresh={refresh} mode="requests" />
            : <ConnectionList refresh={refresh} mode="connected" />}</div>
      {toast && <div className="toast-success">{toast}</div>}
    </main>
  </div>;
}

function Home({ profile, profileLoading, editing, setEditing, saved, user, onDelete }: {
  profile: Profile | null; profileLoading: boolean; editing: boolean; setEditing: (editing: boolean) => void;
  saved: (profile: Profile) => void; user: User; onDelete?: () => Promise<void>;
}) {
  if (profileLoading) return <div className="loading-state">Loading your profile...</div>;
  if (editing || !profile) return <ProfileEditor key={profile?.id ?? 'new-profile'} initial={profile ?? { ...blankProfile, name: user.name, email: user.email }} onSave={saved} onCancel={() => setEditing(false)} onDelete={onDelete} />;
  const completion = [profile.name, profile.email, profile.role, profile.location, profile.about, profile.skills.length > 0, profile.linkedinUrl || profile.githubUrl].filter(Boolean).length;
  return <><div className="welcome-row"><div><span className="eyebrow">YOUR PROFESSIONAL HOME</span><h1>A good day to <em>move forward.</em></h1><p>Your story is yours to shape. Make it a little more you.</p></div><button className="btn-outline" onClick={() => setEditing(true)}>Edit profile</button></div>
    <div className="dashboard-grid"><section className="profile-card"><div className="profile-card-top"><span className="card-caption">YOUR PROFILE CARD</span><button className="icon-action" onClick={() => setEditing(true)}>Edit</button></div>
      <div className="profile-person"><Avatar name={profile.name} large /><div><h2>{profile.name}</h2><p>{profile.role}</p></div></div>
      <div className="profile-details"><span>⌖ {profile.location}</span><a href={`mailto:${profile.email}`}>✉ {profile.email}</a></div>
      <p className="profile-about">{profile.about}</p><div className="skill-list">{profile.skills.map(skill => <span className="skill-chip" key={skill}>{skill}</span>)}</div>
      <div className="profile-links">{profile.linkedinUrl && <a href={profile.linkedinUrl} target="_blank" rel="noreferrer">LinkedIn ↗</a>}{profile.githubUrl && <a href={profile.githubUrl} target="_blank" rel="noreferrer">GitHub ↗</a>}</div>
      <div className="card-foot">Profile ready to be discovered <span>LIVE</span></div>
    </section><aside className="insight-column"><section className="completion-card"><span className="section-kicker">A SMALL NEXT STEP</span><h3>Make your profile<br /><em>more you.</em></h3><p>A little more detail helps the right people find their way to you.</p>
      <div className="progress-meta"><span>Profile strength</span><b>{Math.round(completion / 7 * 100)}%</b></div><div className="progress-track"><span style={{ width: `${completion / 7 * 100}%` }} /></div>
      <button className="inline-link" onClick={() => setEditing(true)}>Keep building your profile →</button></section></aside></div>
  </>;
}

function ProfileEditor({ initial, onSave, onCancel, onDelete }: { initial: Profile; onSave: (profile: Profile) => void; onCancel: () => void; onDelete?: () => Promise<void> }) {
  const [form, setForm] = useState<Profile>({ ...initial, skills: [...initial.skills] });
  const [skillsText, setSkillsText] = useState(initial.skills.join(', '));
  const [errors, setErrors] = useState<ProfileErrors>({}); const [serverError, setServerError] = useState(''); const [busy, setBusy] = useState(false);
  const isNew = !initial.id;
  function field(key: keyof Profile, value: string) { setForm(current => ({ ...current, [key]: value })); setErrors(current => ({ ...current, [key]: undefined })); }
  async function submit(event: FormEvent) {
    event.preventDefault(); const next = { ...form, skills: skillsText.split(',').map(skill => skill.trim()).filter(Boolean) };
    const found = validateProfile(next); setErrors(found); setServerError(''); if (Object.keys(found).length) return;
    setBusy(true);
    try { const { data } = isNew ? await api.post<Profile>('/profiles', next) : await api.put<Profile>('/profiles/me', next); onSave(data); }
    catch (error) { setServerError(errorMessage(error)); }
    finally { setBusy(false); }
  }
  return <section className="editor-wrap"><div className="welcome-row editor-title"><div><span className="eyebrow">{isNew ? 'A FRESH START' : 'MAKE IT YOURS'}</span><h1>{isNew ? <>Let's start with <em>your story.</em></> : <>Your story, <em>your words.</em></>}</h1><p>A few thoughtful details help the right people find you.</p></div>{!isNew && <button className="btn-outline" onClick={onCancel}>Cancel</button>}</div>
    <form className="editor-card" onSubmit={submit} noValidate><div className="form-section-heading"><span className="form-number">01</span><div><h3>The essentials</h3><p>How you introduce yourself.</p></div></div>
      <div className="form-grid"><Input label="Full name" value={form.name} onChange={value => field('name', value)} error={errors.name} placeholder="Alex Morgan" /><Input label="Email address" type="email" value={form.email} onChange={value => field('email', value)} error={errors.email} placeholder="alex@example.com" /><Input label="Professional role" value={form.role} onChange={value => field('role', value)} error={errors.role} placeholder="Product designer" /><Input label="Location" value={form.location} onChange={value => field('location', value)} error={errors.location} placeholder="Brooklyn, NY" /></div>
      <div className="form-divider" /><div className="form-section-heading"><span className="form-number">02</span><div><h3>Your story and craft</h3><p>What you care about and what you do well.</p></div></div>
      <div className="form-grid single"><label className="form-field">About you<textarea value={form.about} onChange={e => field('about', e.target.value)} placeholder="I care about making useful things with kind people..." rows={4} />{errors.about ? <small className="field-error">{errors.about}</small> : <small className="field-hint">20–1000 characters.</small>}</label>
        <label className="form-field">Skills<input value={skillsText} onChange={e => { setSkillsText(e.target.value); setErrors(current => ({ ...current, skills: undefined })); }} placeholder="Research, Figma, Product strategy" />{errors.skills ? <small className="field-error">{errors.skills}</small> : <small className="field-hint">Separate skills with commas (1–15 skills).</small>}</label></div>
      <div className="form-divider" /><div className="form-section-heading"><span className="form-number">03</span><div><h3>Find me elsewhere</h3><p>Optional links to the work you share publicly.</p></div></div>
      <div className="form-grid"><Input label="LinkedIn profile" type="url" value={form.linkedinUrl} onChange={value => field('linkedinUrl', value)} error={errors.linkedinUrl} placeholder="https://linkedin.com/in/you" /><Input label="GitHub profile" type="url" value={form.githubUrl} onChange={value => field('githubUrl', value)} error={errors.githubUrl} placeholder="https://github.com/you" /></div>
      {serverError && <div className="alert-error editor-error" role="alert">{serverError}</div>}
      <div className="editor-footer"><span>Your information is stored securely.</span><div>{onDelete && <button type="button" className="btn-text delete-profile" onClick={async () => { if (window.confirm('Delete your profile? Your account will remain active.')) { try { await onDelete(); } catch (error) { setServerError(errorMessage(error)); } } }}>Delete profile</button>}{!isNew && <button type="button" className="btn-text" onClick={onCancel}>Cancel</button>}<button className="btn-primary save-button" disabled={busy}>{busy ? 'Saving...' : isNew ? 'Create my profile' : 'Save changes'} <span>→</span></button></div></div>
    </form></section>;
}

function Input({ label, value, onChange, error, placeholder, type = 'text' }: { label: string; value: string; onChange: (value: string) => void; error?: string; placeholder: string; type?: string }) {
  return <label className="form-field">{label}<input type={type} value={value} onChange={event => onChange(event.target.value)} placeholder={placeholder} />{error && <small className="field-error">{error}</small>}</label>;
}

function Discover({ onRequestSent }: { onRequestSent: () => void }) {
  const [people, setPeople] = useState<Profile[]>([]); const [query, setQuery] = useState(''); const [busy, setBusy] = useState(true);
  const [sending, setSending] = useState<number | null>(null); const [message, setMessage] = useState('');
  useEffect(() => { api.get<Profile[]>('/profiles').then(r => setPeople(r.data)).catch(e => setMessage(errorMessage(e))).finally(() => setBusy(false)); }, []);
  const filtered = useMemo(() => people.filter(person => [person.name, person.role, ...person.skills].join(' ').toLowerCase().includes(query.trim().toLowerCase())), [people, query]);
  async function sendRequest(person: Profile) {
    if (!person.id) return;
    setSending(person.id); setMessage('');
    try { const { data } = await api.post('/connections', { profileId: person.id }); setMessage(data.message ?? 'Request queued through Kafka.'); onRequestSent(); }
    catch (error) { setMessage(errorMessage(error)); }
    finally { setSending(null); }
  }
  return <><div className="welcome-row"><div><span className="eyebrow">PROFESSIONAL PROFILES</span><h1>Find the right <em>people.</em></h1><p>Search by name, professional role, or skill and send a request.</p></div><span className="people-count">{people.length} {people.length === 1 ? 'profile' : 'profiles'}</span></div>
    <div className="discover-toolbar"><span className="search-icon">⌕</span><input value={query} onChange={e => setQuery(e.target.value)} placeholder="Search by name, role, or skill..." /><span className="toolbar-hint">Try a role, skill, or a person's name.</span></div>
    {message && <div className={message.toLowerCase().includes('queued') ? 'toast-success inline-toast' : 'alert-error'} role="status">{message}</div>}
    {busy ? <div className="loading-state">Loading profiles...</div> : filtered.length === 0 ? <div className="empty-state"><span>✳</span><h3>{people.length ? 'No matches found.' : 'No profiles to show yet.'}</h3><p>{people.length ? 'Try a different name, role, or skill.' : 'Shared profiles will appear here.'}</p></div> :
      <div className="people-grid">{filtered.map(person => <article className="person-card" key={person.id}><Avatar name={person.name} large /><h3>{person.name}</h3><p className="person-role">{person.role}</p><span className="person-location">{person.location}</span><p className="person-about">{person.about}</p><div className="skill-list">{person.skills.slice(0, 3).map(skill => <span className="skill-chip" key={skill}>{skill}</span>)}{person.skills.length > 3 && <span className="skill-chip">+{person.skills.length - 3}</span>}</div><button className="connect-button" disabled={sending === person.id} onClick={() => sendRequest(person)}>{sending === person.id ? 'Sending...' : 'Send request'} <span>↗</span></button></article>)}</div>}
  </>;
}

function ConnectionList({ refresh, mode }: { refresh: number; mode: 'requests' | 'connected' }) {
  const [items, setItems] = useState<Connection[]>([]); const [busy, setBusy] = useState(true); const [error, setError] = useState('');
  const [notice, setNotice] = useState(''); const [accepting, setAccepting] = useState<number | null>(null);
  useEffect(() => {
    let active = true;
    const load = () => api.get<Connection[]>('/connections').then(response => { if (active) { setItems(response.data); setError(''); } })
      .catch(err => { if (active) setError(errorMessage(err)); }).finally(() => { if (active) setBusy(false); });
    load(); const timer = window.setInterval(load, 2500);
    return () => { active = false; window.clearInterval(timer); };
  }, [refresh]);
  const visible = items.filter(item => mode === 'connected' ? item.status === 'CONNECTED' : item.status === 'PENDING');
  async function accept(item: Connection) {
    setAccepting(item.id); setNotice('');
    try { const { data } = await api.post('/connections/' + item.id + '/accept'); setNotice(data.message ?? 'Acceptance queued through Kafka.'); }
    catch (err) { setError(errorMessage(err)); }
    finally { setAccepting(null); }
  }
  return <><div className="welcome-row"><div><span className="eyebrow">{mode === 'connected' ? 'YOUR CONNECTIONS' : 'REQUESTS'}</span><h1>{mode === 'connected' ? <>Good work, <em>together.</em></> : <>Introductions, <em>in progress.</em></>}</h1><p>{mode === 'connected' ? 'People whose requests you have accepted.' : 'Accept an incoming request to add someone to your connections.'}</p></div><span className="people-count">{visible.length} {mode === 'connected' ? (visible.length === 1 ? 'connection' : 'connections') : (visible.length === 1 ? 'request' : 'requests')}</span></div>
    {notice && <div className="toast-success inline-toast" role="status">{notice}</div>}{error && <div className="alert-error" role="alert">{error}</div>}
    {busy ? <div className="loading-state">Loading {mode === 'connected' ? 'connections' : 'requests'}...</div> : visible.length === 0 ? <div className="empty-state"><span>{mode === 'connected' ? 'C' : 'R'}</span><h3>{mode === 'connected' ? 'No connections yet.' : 'No requests yet.'}</h3><p>{mode === 'connected' ? 'Accepted requests appear here.' : 'Requests appear here after Kafka processes them.'}</p></div> :
      <div className="connections-list">{visible.map(item => <article className="connection-card" key={item.id}><Avatar name={item.profile.name} /><div className="connection-copy"><b>{item.profile.name}</b><span>{item.profile.role} | {item.profile.location}</span></div><span className={'connection-state ' + item.status.toLowerCase()}>{item.status === 'CONNECTED' ? 'Connected' : item.direction === 'INCOMING' ? 'Incoming request' : 'Request pending'}</span>{mode === 'requests' && item.status === 'PENDING' && item.direction === 'INCOMING' && <button className="btn-primary accept-button" disabled={accepting === item.id} onClick={() => accept(item)}>{accepting === item.id ? 'Sending...' : 'Accept'}</button>}</article>)}</div>}
  </>;
}
