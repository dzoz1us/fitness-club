import type { FormEvent } from 'react'
import { Plus } from 'lucide-react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { api, endpoint, json, queryClient, useApi } from '../api'
import type { AuditEntry, Page, User } from '../types'
import {
  ActionNotice, Badge, Field, Info, Options, PageTitle, Pagination, QueryState, SearchForm, Table,
  actionNames, formatDate, label, roleNames, useAction, useFilters, value,
} from '../ui'

function UserStatus({ enabled }: { enabled: boolean }) {
  return <Badge tone={enabled ? 'green' : 'neutral'}>{enabled ? 'Включён' : 'Отключён'}</Badge>
}

export function UsersPage() {
  const users = useApi<User[]>('/users')
  return <>
    <PageTitle title="Пользователи"><Link to="/users/new" className="button primary"><Plus size={18} />Добавить сотрудника</Link></PageTitle>
    <section className="panel">
      <QueryState query={users}>{(items) => <Table headings={['Логин', 'Email', 'Роль', 'Доступ', 'Дата создания']}
        empty={items.length ? undefined : 'Пользователей пока нет.'}>
        {items.map((user) => <tr key={user.id}>
          <td><Link to={'/users/' + user.id} className="cell-link">{user.username}</Link></td><td>{user.email}</td>
          <td>{roleNames[user.role]}</td><td><UserStatus enabled={user.enabled} /></td><td>{formatDate(user.createdAt)}</td>
        </tr>)}
      </Table>}</QueryState>
    </section>
  </>
}

function syncProfile(user: User) {
  const session = queryClient.getQueryData<User>(['session'])
  if (session?.id === user.id) void queryClient.invalidateQueries({ queryKey: ['session'] })
}

function UserCard({ user }: { user: User }) {
  const action = useAction()
  const path = '/users/' + user.id
  function toggle() {
    const verb = user.enabled ? 'Отключить' : 'Включить'
    if (!window.confirm(verb + ' доступ для «' + user.username + '»?')) return
    void action.run(() => api<User>(path + '/enabled', json('PATCH', { enabled: !user.enabled })), {
      done: syncProfile,
      message: user.enabled ? 'Доступ отключён.' : 'Доступ включён.',
    })
  }
  return <>
    <PageTitle title={user.username} back={['/users', 'Пользователи']}>
      <Link to={path + '/edit'} className="button">Редактировать</Link>
      <button className={user.enabled ? 'button danger' : 'button'} disabled={action.busy} onClick={toggle}>
        {user.enabled ? 'Отключить доступ' : 'Включить доступ'}
      </button>
    </PageTitle>
    <ActionNotice action={action} />
    <section className="panel section-card editor"><Info items={[
      ['Email', user.email], ['Роль', roleNames[user.role]], ['Доступ', <UserStatus enabled={user.enabled} />],
      ['Создан', formatDate(user.createdAt, true)], ['Обновлён', formatDate(user.updatedAt, true)],
    ]} /></section>
  </>
}

export function UserDetail() {
  const { id } = useParams()
  const query = useApi<User>('/users/' + id)
  return <QueryState query={query}>{(user) => <UserCard key={user.id} user={user} />}</QueryState>
}

function UserForm({ user }: { user?: User }) {
  const navigate = useNavigate()
  const action = useAction()
  const cancel = user ? '/users/' + user.id : '/users'

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = event.currentTarget
    const data = new FormData(form)
    const password = String(data.get('password') ?? '')
    const fields = { username: value(data, 'username'), email: value(data, 'email'), role: value(data, 'role') }
    const passwordInput = form.elements.namedItem('password')
    if (passwordInput instanceof HTMLInputElement && new TextEncoder().encode(password).length > 72) {
      passwordInput.setCustomValidity('Пароль должен занимать не более 72 байт в UTF-8.')
      passwordInput.reportValidity()
      return
    }
    void action.run(() => api<User>(cancel, json(user ? 'PUT' : 'POST', user ? fields : { ...fields, password })), {
      done: (saved) => { syncProfile(saved); navigate('/users/' + saved.id) },
    })
  }
  return <>
    <PageTitle title={user ? 'Редактирование пользователя' : 'Новый пользователь'} back={[cancel, user?.username ?? 'Пользователи']} />
    <form className="panel section-card form-stack editor" onSubmit={submit}>
      <ActionNotice action={action} />
      <Field title="Логин"><input name="username" autoComplete="off" defaultValue={user?.username} minLength={3} maxLength={50} required /></Field>
      <Field title="Email"><input name="email" type="email" defaultValue={user?.email} maxLength={255} required /></Field>
      <Field title="Роль"><select name="role" defaultValue={user?.role ?? 'TRAINER'} required><Options values={roleNames} /></select></Field>
      {!user ? <Field title="Пароль"><input name="password" type="password" autoComplete="new-password" minLength={8} maxLength={72}
        onInput={(event) => event.currentTarget.setCustomValidity('')} required /></Field> : null}
      <div className="actions"><button className="button primary" disabled={action.busy}>Сохранить</button>
        <Link className="button quiet" to={cancel}>Отмена</Link></div>
    </form>
  </>
}

export function UserEditor() {
  const { id } = useParams()
  const query = useApi<User>(id ? '/users/' + id : null)
  return id ? <QueryState query={query}>{(user) => <UserForm key={user.id} user={user} />}</QueryState> : <UserForm key="new" />
}

export function Audit() {
  const filters = useFilters()
  const history = useApi<Page<AuditEntry>>(endpoint('/audit-logs', {
    username: filters.get('username'), action: filters.get('action'), entityType: filters.get('entityType'),
    entityId: filters.get('entityId'), success: filters.get('success'), fromDate: filters.get('fromDate'),
    toDate: filters.get('toDate'), page: filters.page, size: 20,
  }))


  return <>
    <PageTitle title="Журнал аудита" />
    <section className="panel">
      <SearchForm query={filters.key} onSubmit={filters.apply}>
        <Field title="Пользователь"><input name="username" defaultValue={filters.get('username')} /></Field>
        <Field title="Действие"><select name="action" defaultValue={filters.get('action')}><option value="">Все действия</option><Options values={actionNames} /></select></Field>
        <Field title="Сущность"><input name="entityType" defaultValue={filters.get('entityType')} /></Field>
        <Field title="ID сущности"><input name="entityId" min={1} step={1} type="number" defaultValue={filters.get('entityId')} /></Field>
        <Field title="Результат"><select name="success" defaultValue={filters.get('success')}><option value="">Все результаты</option>
          <option value="true">Успешно</option><option value="false">Ошибка</option></select></Field>
        <Field title="Начало периода"><input name="fromDate" type="datetime-local" defaultValue={filters.get('fromDate')} /></Field>
        <Field title="Конец периода"><input name="toDate" type="datetime-local" defaultValue={filters.get('toDate')} /></Field>
      </SearchForm>
      <QueryState query={history}>{(page) => <>
        <Table headings={['Время', 'Пользователь', 'Действие', 'Сущность', 'Результат', 'Запрос']}
          empty={page.content.length ? undefined : 'Записи аудита не найдены.'}>
          {page.content.map((entry) => <tr key={entry.id}>
            <td>{formatDate(entry.createdAt, true)}</td><td>{entry.username}</td><td>{label(actionNames, entry.action)}</td>
            <td>{entry.entityType}{entry.entityId ? <small>№ {entry.entityId}</small> : null}</td>
            <td><Badge tone={entry.success ? 'green' : 'red'}>{entry.success ? 'Успешно' : 'Ошибка'}</Badge></td>
            <td><details className="audit-request"><summary>{entry.requestMethod}</summary>
              <code>{entry.requestPath}</code><small>ID запроса {entry.correlationId || '—'}</small>
            </details></td>
          </tr>)}
        </Table>
        <Pagination page={page.number} pages={page.totalPages} total={page.totalElements} onPage={filters.go} />
      </>}</QueryState>
    </section>
  </>
}
