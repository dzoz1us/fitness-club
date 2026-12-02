import { cloneElement, useId, useState } from 'react'
import type { FormEvent, ReactElement, ReactNode } from 'react'
import { ArrowLeft, ChevronLeft, ChevronRight } from 'lucide-react'
import { Link, useSearchParams } from 'react-router-dom'
import { errorText, queryClient } from './api'

export const clientStatuses = { ACTIVE: 'Активный', INACTIVE: 'Неактивный', SUSPENDED: 'Приостановлен' }
export const applicationStatuses = {
  NEW: 'Новая', APPROVED: 'Одобрена', REJECTED: 'Отклонена', CANCELLED: 'Отменена', COMPLETED: 'Завершена',
}
export const roleNames = { ADMIN: 'Администратор', MANAGER: 'Менеджер', TRAINER: 'Тренер' }
export const engagementNames = { LOW: 'Низкая', MEDIUM: 'Средняя', HIGH: 'Высокая' }
export const actionNames = { CREATE: 'Создание', UPDATE: 'Изменение', DELETE: 'Удаление' }
export const formatNumber = new Intl.NumberFormat('ru-RU').format
export const formatPrice = new Intl.NumberFormat('ru-RU', { minimumFractionDigits: 2, maximumFractionDigits: 2 }).format

export function label(labels: Record<string, string>, value: string) {
  return Object.hasOwn(labels, value) ? labels[value] : value
}

export function formatDate(value: string | null, withTime = false) {
  if (!value) return '—'
  const date = new Date(value.length === 10 ? value + 'T00:00:00' : value)
  if (Number.isNaN(date.getTime())) return value
  return new Intl.DateTimeFormat('ru-RU', {
    dateStyle: 'medium',
    ...(withTime ? { timeStyle: 'short' } : {}),
  }).format(date)
}

export function PageTitle({ title, back, children }: { title: string; back?: [string, string]; children?: ReactNode }) {
  return <header className="page-title">
    <div>{back ? <Link className="back" to={back[0]}><ArrowLeft size={16} />{back[1]}</Link> : null}<h1>{title}</h1></div>
    {children ? <div className="actions">{children}</div> : null}
  </header>
}

export function ErrorNotice({ error, retry }: { error: unknown; retry?: () => void }) {
  return <div className="notice error" role="alert">
    <span>{errorText(error)}</span>
    {retry ? <button className="button small" onClick={retry}>Повторить</button> : null}
  </div>
}

export function QueryState<T>({ query, children }: {
  query: { data: T | undefined; isError: boolean; error: unknown; refetch: () => unknown }
  children: (data: T) => ReactNode
}) {
  if (query.isError) return <ErrorNotice error={query.error} retry={() => void query.refetch()} />
  if (query.data === undefined) return <p className="muted loading" role="status">Загрузка…</p>
  return children(query.data)
}

export function Badge({ children, tone = 'neutral' }: { children: ReactNode; tone?: string }) {
  return <span className={'badge ' + tone}>{children}</span>
}

export function Status({ value, variants }: { value: string; variants: Record<string, string> }) {
  const tones: Record<string, string> = {
    ACTIVE: 'green', APPROVED: 'green', NEW: 'blue', COMPLETED: 'blue',
    REJECTED: 'red', SUSPENDED: 'amber', CANCELLED: 'neutral',
  }
  return <Badge tone={Object.hasOwn(tones, value) ? tones[value] : 'neutral'}>{label(variants, value)}</Badge>
}

export function Table({ headings, children, empty }: {
  headings: ReactNode[]; children: ReactNode; empty?: string
}) {
  if (empty) return <p className="empty">{empty}</p>
  return <div className="table-scroll">
    <table><thead><tr>{headings.map((heading, index) => <th scope="col" key={index}>{heading}</th>)}</tr></thead>
      <tbody>{children}</tbody></table>
  </div>
}

export function Field({ title, children }: { title: string; children: ReactElement<{ id?: string }> }) {
  const id = useId()
  return <div className="field">
    <label htmlFor={id}>{title}</label>
    {cloneElement(children, { id })}
  </div>
}

export function Options({ values }: { values: Record<string, string> }) {
  return Object.entries(values).map(([value, name]) => <option key={value} value={value}>{name}</option>)
}

export function SearchForm({ query, children, onSubmit }: {
  query: string; children?: ReactNode; onSubmit: (data: FormData) => void
}) {
  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    onSubmit(new FormData(event.currentTarget))
  }
  return <form className="filters" onSubmit={submit} key={query}>
    {children}
    <button className="button" type="submit">Применить</button>
    {query ? <Link className="button quiet" to=".">Сбросить</Link> : null}
  </form>
}

export function useFilters() {
  const [params, setParams] = useSearchParams()
  const rawPage = Number(params.get('page'))
  const page = Number.isSafeInteger(rawPage) && rawPage >= 0 ? rawPage : 0
  const filterKey = new URLSearchParams(params)
  filterKey.delete('page')
  const get = (name: string) => params.get(name) || ''
  const apply = (data: FormData) => {
    const next = new URLSearchParams()
    for (const [name, value] of data) {
      if (typeof value === 'string' && value.trim()) next.set(name, value.trim())
    }
    setParams(next)
  }
  const go = (next: number) => {
    const updated = new URLSearchParams(params)
    if (next === 0) updated.delete('page')
    else updated.set('page', String(next))
    setParams(updated)
  }
  return { get, page, go, apply, key: filterKey.toString() }
}

export function Pagination({ page, pages, total, onPage }: {
  page: number; pages: number; total: number; onPage: (page: number) => void
}) {
  if (total === 0 && page === 0) return null
  return <nav className="pagination" aria-label="Страницы">
    <span>{formatNumber(total)} записей</span>
    <div className="actions">
      <button className="button small" aria-label="Предыдущая страница" disabled={page === 0} onClick={() => onPage(page - 1)}><ChevronLeft size={17} /></button>
      <span>{page + 1} / {Math.max(pages, 1)}</span>
      <button className="button small" aria-label="Следующая страница" disabled={page + 1 >= pages} onClick={() => onPage(page + 1)}><ChevronRight size={17} /></button>
    </div>
  </nav>
}

export function useAction() {
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState<unknown>(null)
  const [message, setMessage] = useState('')
  async function run<T>(
    task: () => Promise<T>,
    options: { done?: (result: T) => void; message?: string; invalidate?: boolean } = {},
  ) {
    setBusy(true)
    setError(null)
    setMessage('')
    try {
      const result = await task()
      options.done?.(result)
      setMessage(options.message || '')
      if (options.invalidate !== false) {
        await queryClient.invalidateQueries({ queryKey: ['api'] })
      }
    } catch (failure) {
      setError(failure)
    } finally {
      setBusy(false)
    }
  }
  return { run, busy, error, message }
}

export function ActionNotice({ action }: { action: ReturnType<typeof useAction> }) {
  if (action.error) return <ErrorNotice error={action.error} />
  return action.message ? <p className="notice success" role="status">{action.message}</p> : null
}

export function Info({ items }: { items: [string, ReactNode][] }) {
  return <dl className="details">{items.map(([name, value]) => <div key={name}><dt>{name}</dt><dd>{value ?? '—'}</dd></div>)}</dl>
}

export function value(data: FormData, name: string) {
  return String(data.get(name) ?? '').trim()
}

export const palette = ['#d94934', '#315e91', '#34816e', '#996330', '#6b5b97']
