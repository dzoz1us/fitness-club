import { useState } from 'react'
import type { FormEvent } from 'react'
import { Archive, Download, Plus, Upload } from 'lucide-react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { api, download, endpoint, json, useApi } from '../api'
import type { Application, BulkResult, Client, ClientFields, ImportResult, Note, Page, Tag } from '../types'
import {
  ActionNotice, Badge, Field, Info, Options, PageTitle, Pagination, QueryState, SearchForm, Status, Table,
  applicationStatuses, clientStatuses, engagementNames, formatDate, label, useAction, useFilters, value,
} from '../ui'

const clientsPath = '/clients'
const archivedPath = '/clients?view=archive'

function CsvTools() {
  const action = useAction()
  const [report, setReport] = useState<ImportResult>()
  function upload(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = event.currentTarget
    const data = new FormData(form)
    setReport(undefined)
    void action.run(() => api<ImportResult>('/clients/csv/import', { method: 'POST', body: data }), {
      done: (result) => { setReport(result); form.reset() },
    })
  }
  return <details className="panel csv-tools">
    <summary>Импорт и экспорт CSV</summary>
    <div className="csv-body">
      <form className="filters" onSubmit={upload}>
        <Field title="Файл CSV"><input name="file" type="file" accept=".csv,text/csv" required /></Field>
        <button className="button" disabled={action.busy}><Upload size={16} />Импортировать</button>
        <button className="button" type="button" disabled={action.busy} onClick={() => {
          void action.run(() => download('/clients/csv/export', 'clients.csv'), { invalidate: false })
        }}><Download size={16} />Скачать клиентов</button>
      </form>
      <p className="muted">UTF-8, до 5 МБ и 5 000 строк. Заголовки fullName, email, phone, birthDate.</p>
      <ActionNotice action={action} />
      {report ? <div className="notice" role="status">
        <p>Строк: {report.totalRows}. Импортировано: {report.importedRows}. Пропущено: {report.skippedRows}.</p>
        {report.errors.length ? <details><summary>Ошибки импорта ({report.errors.length})</summary>
          <ul>{report.errors.map((error, index) => <li key={index}>{error}</li>)}</ul>
        </details> : null}
      </div> : null}
    </div>
  </details>
}

function ClientRows({ rows, archived }: { rows: Client[]; archived: boolean }) {
  const [selection, setSelection] = useState<Set<number>>(() => new Set())
  const action = useAction()
  const [result, setResult] = useState<BulkResult>()
  const selectedIds = rows.filter((client) => selection.has(client.id)).map((client) => client.id)
  const allSelected = rows.length > 0 && selectedIds.length === rows.length

  function toggle(id: number) {
    setSelection((current) => {
      const updated = new Set(current)
      if (updated.has(id)) updated.delete(id)
      else if (updated.size < 500) updated.add(id)
      return updated
    })
  }

  function bulk() {
    const verb = archived ? 'Восстановить' : 'Архивировать'
    if (!window.confirm(verb + ' выбранных клиентов (' + selectedIds.length + ')?')) return
    setResult(undefined)
    void action.run(() => api<BulkResult>('/clients/bulk/' + (archived ? 'restore' : 'archive'),
      json('POST', { clientIds: selectedIds })), {
      done: (data) => { setResult(data); setSelection(new Set()) },
    })
  }

  return <>
    {selectedIds.length ? <div className="selection-bar">
      <span>Выбрано {selectedIds.length} из 500</span>
      <button className="button small" onClick={bulk} disabled={action.busy}>{archived ? 'Восстановить выбранных' : 'Архивировать выбранных'}</button>
      <button className="button quiet small" onClick={() => setSelection(new Set())}>Снять выделение</button>
    </div> : null}
    <ActionNotice action={action} />
    {result ? <p className="notice success" role="status">{result.message}. Обработано {result.processed} из {result.requested}.</p> : null}
    <Table headings={[
      <input type="checkbox" aria-label="Выбрать клиентов на странице" checked={allSelected}
        onChange={() => setSelection(allSelected ? new Set() : new Set(rows.slice(0, 500).map(({ id }) => id)))} />,
      'Клиент', 'Контакты', 'Статус', 'Посещения', 'Дата рождения',
    ]} empty={rows.length ? undefined : archived ? 'В архиве пока нет клиентов.' : 'Клиенты не найдены.'}>
      {rows.map((client) => <tr key={client.id}>
        <td><input type="checkbox" checked={selection.has(client.id)} aria-label={'Выбрать ' + client.fullName}
          disabled={!selection.has(client.id) && selectedIds.length >= 500} onChange={() => toggle(client.id)} /></td>
        <td><Link className="cell-link" to={'/clients/' + client.id}>{client.fullName}</Link><small>{client.clientCode}</small></td>
        <td>{client.email}<small>{client.phone}</small></td>
        <td><Status value={client.clientStatus} variants={clientStatuses} /></td>
        <td>{client.totalVisits}</td>
        <td>{formatDate(client.birthDate)}</td>
      </tr>)}
    </Table>
  </>
}

export function Clients() {
  const filters = useFilters()
  const archived = filters.get('view') === 'archive'
  const list = useApi<Page<Client>>(archived ? null : endpoint(clientsPath, {
    search: filters.get('search'), status: filters.get('search') ? '' : filters.get('status'),
    sortBy: filters.get('sortBy'), direction: filters.get('direction'), page: filters.page, size: 10,
  }))
  const archive = useApi<Client[]>(archived ? '/clients/archived' : null)

  return <>
    <PageTitle title="Клиенты"><Link className="button primary" to="/clients/new"><Plus size={18} />Добавить клиента</Link></PageTitle>
    <div className="tabs">
      <Link to={clientsPath} aria-current={!archived ? 'page' : undefined}>Клиенты</Link>
      <Link to={archivedPath} aria-current={archived ? 'page' : undefined}><Archive size={16} />Архив</Link>
    </div>
    {!archived ? <CsvTools /> : null}
    <section className="panel">
      {archived ? <QueryState query={archive}>{(rows) => <ClientRows key="archive" rows={rows} archived />}</QueryState> :
        <>
          <ClientFilters key={filters.key} filters={filters} />
          <QueryState query={list}>{(page) => <>
            <ClientRows key={filters.key + ':' + filters.page} rows={page.content} archived={false} />
            <Pagination page={page.number} pages={page.totalPages} total={page.totalElements} onPage={filters.go} />
          </>}</QueryState>
        </>}
    </section>
  </>
}

function ClientFilters({ filters }: { filters: ReturnType<typeof useFilters> }) {
  const [term, setTerm] = useState(filters.get('search'))
  return <SearchForm query={filters.key} onSubmit={filters.apply}>
    <Field title="Поиск"><input name="search" defaultValue={filters.get('search')} placeholder="Имя, почта или телефон"
      onChange={(event) => setTerm(event.target.value)} /></Field>
    <Field title="Статус"><select name="status" defaultValue={filters.get('status')} disabled={Boolean(term.trim())}
      title={term.trim() ? 'Статус применяется без поискового запроса' : undefined}><option value="">Все статусы</option><Options values={clientStatuses} /></select></Field>
    <Field title="Сортировка"><select name="sortBy" defaultValue={filters.get('sortBy')}>
      <option value="">По номеру</option><option value="fullName">По имени</option>
      <option value="createdAt">По дате добавления</option><option value="totalVisits">По посещениям</option>
    </select></Field>
    <Field title="Порядок"><select name="direction" defaultValue={filters.get('direction')}>
      <option value="">По возрастанию</option><option value="desc">По убыванию</option>
    </select></Field>
  </SearchForm>
}

function Notes({ id }: { id: number }) {
  const path = '/clients/' + id + '/notes'
  const notes = useApi<Note[]>(path)
  const action = useAction()
  const [editing, setEditing] = useState<Note | null>(null)

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = event.currentTarget
    const content = value(new FormData(form), 'content')
    if (!content) return
    void action.run(() => api<Note>(editing ? path + '/' + editing.id : path, json(editing ? 'PUT' : 'POST', { content })), {
      done: () => { form.reset(); setEditing(null) },
    })
  }
  return <section className="panel section-card">
    <h2>Заметки</h2>
    <ActionNotice action={action} />
    <form className="form-stack" onSubmit={submit} key={editing?.id ?? 'new'}>
      <Field title={editing ? 'Редактировать заметку' : 'Новая заметка'}>
        <textarea name="content" rows={3} maxLength={10000} required defaultValue={editing?.content} />
      </Field>
      <div className="actions">
        <button className="button" disabled={action.busy}>{editing ? 'Сохранить заметку' : 'Добавить заметку'}</button>
        {editing ? <button className="button quiet" type="button" onClick={() => setEditing(null)}>Отмена</button> : null}
      </div>
    </form>
    <QueryState query={notes}>{(items) => items.length ? <ul className="notes">{items.map((note) => <li key={note.id}>
      <div className="note-text">{note.content}</div><small>{formatDate(note.updatedAt || note.createdAt, true)}</small>
      <div className="actions">
        <button className="button small quiet" disabled={action.busy} onClick={() => setEditing(note)}>Изменить</button>
        <button className="button small danger" disabled={action.busy} onClick={() => {
          if (window.confirm('Удалить заметку?')) void action.run(() => api<void>(path + '/' + note.id, json('DELETE')), {
            done: () => { if (editing?.id === note.id) setEditing(null) },
          })
        }}>Удалить</button>
      </div>
    </li>)}</ul> : <p className="muted">Заметок пока нет.</p>}</QueryState>
  </section>
}

function Tags({ id }: { id: number }) {
  const path = '/clients/' + id + '/tags'
  const tags = useApi<Tag[]>(path)
  const action = useAction()

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = event.currentTarget
    const name = value(new FormData(form), 'name')
    if (name) void action.run(() => api<Tag>(path, json('POST', { name })), { done: () => form.reset() })
  }

  return <section className="panel section-card">
    <h2>Теги</h2>
    <ActionNotice action={action} />
    <QueryState query={tags}>{(items) => items.length ? <ul className="tag-list">{items.map((tag) => <li key={tag.id}>
      <span>{tag.name}</span><button aria-label={'Удалить тег ' + tag.name} title="Удалить тег" disabled={action.busy} onClick={() => {
        if (window.confirm('Удалить тег «' + tag.name + '»?')) void action.run(() => api<void>(path + '/' + tag.id, json('DELETE')))
      }}>×</button>
    </li>)}</ul> : <p className="muted">Тегов пока нет.</p>}</QueryState>
    <form className="filters compact" onSubmit={submit}>
      <Field title="Название тега"><input name="name" required maxLength={50} /></Field>
      <button className="button" disabled={action.busy}>Добавить</button>
    </form>
  </section>
}

function ClientApplications({ id, archived }: { id: number; archived: boolean }) {
  const applications = useApi<Application[]>('/membership-applications/client/' + id)
  return <section className="panel section-card">
    <div className="section-title"><h2>Заявки клиента</h2>
      {!archived ? <Link className="button small" to={'/applications/new?clientId=' + id}><Plus size={16} />Создать заявку</Link> : null}
    </div>
    <QueryState query={applications}>{(items) => <Table headings={['Абонемент', 'Статус', 'Начало']}
      empty={items.length ? undefined : 'У клиента нет заявок вне архива.'}>
      {items.map((item) => <tr key={item.id}><td><Link className="cell-link" to={'/applications/' + item.id}>{item.membershipTypeName}</Link></td>
        <td><Status value={item.status} variants={applicationStatuses} /></td><td>{formatDate(item.startDate)}</td></tr>)}
    </Table>}</QueryState>
  </section>
}

function ClientCard({ client }: { client: Client }) {
  const navigate = useNavigate()
  const action = useAction()
  const path = '/clients/' + client.id
  function changeArchive() {
    const archived = client.archived
    if (!archived && !window.confirm('Архивировать клиента?')) return
    void action.run(() => api(path + (archived ? '/restore' : ''), json(archived ? 'PATCH' : 'DELETE')), {
      message: archived ? 'Клиент восстановлен.' : 'Клиент перенесён в архив.',
    })
  }

  function remove() {
    if (window.confirm('Окончательно удалить клиента «' + client.fullName + '»? Это действие необратимо.')) {
      void action.run(() => api<void>(path + '/permanent', json('DELETE')), { done: () => navigate(archivedPath) })
    }
  }

  return <>
    <PageTitle title={client.fullName} back={client.archived ? [archivedPath, 'Архив клиентов'] : [clientsPath, 'Клиенты']}>
      <Link className="button" to={path + '/edit'}>Редактировать</Link>
      <button className="button" disabled={action.busy} onClick={changeArchive}>{client.archived ? 'Восстановить' : 'Архивировать'}</button>
      {client.archived ? <button className="button danger" disabled={action.busy} onClick={remove}>Удалить окончательно</button> : null}
    </PageTitle>
    <ActionNotice action={action} />
    <div className="card-grid">
      <section className="panel section-card">
        <div className="section-title"><h2>Данные клиента</h2>{client.archived ? <Badge>В архиве</Badge> : null}</div>
        <Info items={[
          ['Код клиента', client.clientCode], ['Статус', <Status value={client.clientStatus} variants={clientStatuses} />],
          ['Email', client.email], ['Телефон', client.phone], ['Дата рождения', formatDate(client.birthDate)],
          ['Посещения', client.totalVisits], ['Вовлечённость', label(engagementNames, client.engagementLevel)],
          ['Согласие на рассылку', client.marketingConsent ? 'Да' : 'Нет'], ['Добавлен', formatDate(client.createdAt, true)],
          ['Обновлён', formatDate(client.updatedAt, true)],
        ]} />
      </section>
      <Tags id={client.id} />
      <Notes id={client.id} />
      <ClientApplications id={client.id} archived={client.archived} />
    </div>
  </>
}

export function ClientDetail() {
  const { id } = useParams()
  const query = useApi<Client>('/clients/' + id)
  return <QueryState query={query}>{(client) => <ClientCard key={client.id} client={client} />}</QueryState>
}

function ClientForm({ client }: { client?: Client }) {
  const action = useAction()
  const navigate = useNavigate()
  const cancel = client ? '/clients/' + client.id : clientsPath
  const yesterday = new Date()
  yesterday.setDate(yesterday.getDate() - 1)
  const maxDate = [yesterday.getFullYear(), String(yesterday.getMonth() + 1).padStart(2, '0'), String(yesterday.getDate()).padStart(2, '0')].join('-')

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    const fields: ClientFields = {
      fullName: value(form, 'fullName'), email: value(form, 'email'),
      phone: value(form, 'phone'), birthDate: value(form, 'birthDate'),
    }
    void action.run(() => api<Client>(client ? cancel : clientsPath, json(client ? 'PUT' : 'POST', fields)), {
      done: (saved) => navigate('/clients/' + saved.id),
    })
  }
  return <>
    <PageTitle title={client ? 'Редактирование клиента' : 'Новый клиент'} back={[cancel, client?.fullName ?? 'Клиенты']} />
    <form className="panel section-card form-stack editor" onSubmit={submit}>
      <ActionNotice action={action} />
      <Field title="ФИО"><input name="fullName" defaultValue={client?.fullName} required maxLength={150} /></Field>
      <Field title="Email"><input name="email" type="email" defaultValue={client?.email} required maxLength={150} /></Field>
      <Field title="Телефон"><input name="phone" type="tel" defaultValue={client?.phone} required maxLength={30} /></Field>
      <Field title="Дата рождения"><input name="birthDate" type="date" defaultValue={client?.birthDate} required max={maxDate} /></Field>
      <div className="actions"><button className="button primary" disabled={action.busy}>Сохранить</button><Link className="button quiet" to={cancel}>Отмена</Link></div>
    </form>
  </>
}

export function ClientEditor() {
  const { id } = useParams()
  const query = useApi<Client>(id ? '/clients/' + id : null)
  return id ? <QueryState query={query}>{(client) => <ClientForm key={client.id} client={client} />}</QueryState> : <ClientForm key="new" />
}
