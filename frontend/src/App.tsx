import { useState } from 'react'
import type { FormEvent } from 'react'
import { useQuery } from '@tanstack/react-query'
import { Activity, ArrowRight, ClipboardList, LayoutDashboard, LogOut, Shield, UserRoundCog, Users } from 'lucide-react'
import { Link, NavLink, Navigate, Outlet, Route, Routes, useLocation, useNavigate } from 'react-router-dom'
import { ApiError, getSession, login, logout } from './api'
import type { User } from './types'
import { ErrorNotice, Field, roleNames } from './ui'
import { Dashboard } from './pages/Dashboard'
import { ClientDetail, ClientEditor, Clients } from './pages/Clients'
import { ApplicationDetail, ApplicationEditor, Applications } from './pages/Applications'
import { Audit, UserDetail, UserEditor, UsersPage } from './pages/Admin'

const navigation = [
  { to: '/', text: 'Обзор', icon: LayoutDashboard },
  { to: '/clients', text: 'Клиенты', icon: Users },
  { to: '/applications', text: 'Заявки', icon: ClipboardList },
]

const adminNavigation = [
  { to: '/users', text: 'Пользователи', icon: UserRoundCog },
  { to: '/audit', text: 'Аудит', icon: Shield },
]

function Brand() {
  return <span className="brand"><span className="brand-icon"><Activity size={21} strokeWidth={2.6} /></span><span>Фитнес-клуб<small>Кабинет сотрудников</small></span></span>
}

function Login({ user }: { user: User | null }) {
  const navigate = useNavigate()
  const { state } = useLocation()
  const [error, setError] = useState<unknown>(null)
  const [busy, setBusy] = useState(false)
  const destination = typeof state?.from === 'string' && /^\/(?!\/)/.test(state.from) ? state.from : '/'

  if (user) return <Navigate to={destination} replace />

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const data = new FormData(event.currentTarget)
    setError(null)
    setBusy(true)
    try {
      await login(String(data.get('username')).trim(), String(data.get('password')))
      navigate(destination, { replace: true })
    } catch (failure) {
      setError(failure instanceof ApiError && failure.status === 401
        ? new ApiError(401, 'Проверьте логин и пароль.')
        : failure)
    } finally {
      setBusy(false)
    }
  }

  return <main className="login">
    <section className="login-side"><Brand /><div className="login-title">Рабочий<br />кабинет клуба<span>.</span></div></section>
    <section className="login-main">
      <form className="login-form form-stack" onSubmit={submit}>
        <h1>Вход в систему</h1>
        {error ? <ErrorNotice error={error} /> : null}
        <Field title="Логин"><input name="username" autoComplete="username" autoFocus required /></Field>
        <Field title="Пароль"><input name="password" type="password" autoComplete="current-password" required /></Field>
        <button className="button primary login-button" disabled={busy}>{busy ? 'Вход…' : 'Войти'}<ArrowRight size={18} /></button>
      </form>
    </section>
  </main>
}

function Shell({ user }: { user: User }) {
  const [leaving, setLeaving] = useState(false)
  const items = user.role === 'ADMIN' ? [...navigation, ...adminNavigation] : navigation

  return <div className="shell">
    <aside className="sidebar">
      <Link to="/" className="brand-link"><Brand /></Link>
      <nav className="main-nav" aria-label="Разделы">
        {items.map(({ to, text, icon: Icon }) => <NavLink key={to} to={to} end={to === '/'}>
          <Icon size={20} aria-hidden="true" /><span>{text}</span>
        </NavLink>)}
      </nav>
      <div className="account">
        <span className="avatar" aria-hidden="true">{Array.from(user.username)[0]?.toUpperCase()}</span>
        <span className="identity"><strong>{user.username}</strong><small>{roleNames[user.role]}</small></span>
        <button className="icon-button" disabled={leaving} aria-label="Выйти" title="Выйти" onClick={() => {
          setLeaving(true)
          void logout().catch(() => undefined)
        }}><LogOut size={18} /></button>
      </div>
    </aside>
    <main className="content"><Outlet /></main>
  </div>
}

function MissingPage() {
  return <section className="panel empty"><h1>Страница не найдена</h1><Link to="/" className="button">На главную</Link></section>
}

function Guard({ user }: { user: User | null }) {
  const where = useLocation()
  if (!user) return <Navigate to="/login" state={{ from: where.pathname + where.search }} replace />
  return <Shell user={user} />
}

export function App() {
  const session = useQuery({ queryKey: ['session'], queryFn: getSession, staleTime: Infinity })
  if (session.isError) return <main className="initial-state"><ErrorNotice error={session.error} retry={() => void session.refetch()} /></main>
  if (session.isPending) return <main className="initial-state" role="status">Загрузка…</main>

  return <Routes>
    <Route path="/login" element={<Login user={session.data} />} />
    <Route element={<Guard user={session.data} />}>
      <Route index element={<Dashboard />} />
      <Route path="/clients" element={<Clients />} />
      <Route path="/clients/new" element={<ClientEditor />} />
      <Route path="/clients/:id" element={<ClientDetail />} />
      <Route path="/clients/:id/edit" element={<ClientEditor />} />
      <Route path="/applications" element={<Applications />} />
      <Route path="/applications/new" element={<ApplicationEditor />} />
      <Route path="/applications/:id" element={<ApplicationDetail />} />
      <Route path="/applications/:id/edit" element={<ApplicationEditor />} />
      <Route element={session.data?.role === 'ADMIN' ? <Outlet /> : <Navigate to="/" replace />}>
        <Route path="/users" element={<UsersPage />} />
        <Route path="/users/new" element={<UserEditor />} />
        <Route path="/users/:id" element={<UserDetail />} />
        <Route path="/users/:id/edit" element={<UserEditor />} />
        <Route path="/audit" element={<Audit />} />
      </Route>
      <Route path="*" element={<MissingPage />} />
    </Route>
  </Routes>
}
