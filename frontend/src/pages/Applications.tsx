import { useDeferredValue, useState } from 'react'
import type { FormEvent } from 'react'
import { Archive, Plus } from 'lucide-react'
import { Link, useNavigate, useParams, useSearchParams } from 'react-router-dom'
import { api, endpoint, json, useApi } from '../api'
import type { Application, ApplicationFields, Client, MembershipType, Page } from '../types'
import {
  ActionNotice, Badge, ErrorNotice, Field, Info, Options, PageTitle, Pagination, QueryState, SearchForm, Status, Table,
  applicationStatuses, formatDate, formatPrice, useAction, useFilters, value,
} from '../ui'

const applicationsPath = '/membership-applications'
const archiveApi = applicationsPath + '/archived'
const archiveUi = '/applications?view=archive'

function ApplicationRows({ items, archived }: { items: Application[]; archived: boolean }) {
  return <Table headings={['Заявка', 'Клиент', 'Статус', 'Сумма', 'Дата начала', 'Создана']}
    empty={items.length ? undefined : archived ? 'В архиве пока нет заявок.' : 'Заявки не найдены.'}>
    {items.map((item) => <tr key={item.id}>
      <td><Link className="cell-link" to={'/applications/' + item.id + (archived ? '?view=archive' : '')}>{item.membershipTypeName}</Link><small>№ {item.id}</small></td>
      <td><Link className="subtle-link" to={'/clients/' + item.clientId}>{item.clientFullName}</Link></td>
      <td><Status value={item.status} variants={applicationStatuses} /></td>
      <td className="numeric">{formatPrice(item.price)}</td><td>{formatDate(item.startDate)}</td><td>{formatDate(item.createdAt)}</td>
    </tr>)}
  </Table>
}

export function Applications() {
  const filters = useFilters()
  const archived = filters.get('view') === 'archive'
  const types = useApi<MembershipType[]>(archived ? null : '/membership-types')
  const listing = useApi<Page<Application>>(archived ? null : endpoint(applicationsPath, {
    search: filters.get('search'), clientId: filters.get('clientId'), status: filters.get('status'),
    membershipType: filters.get('membershipType'), sortBy: filters.get('sortBy'),
    direction: filters.get('direction'), page: filters.page, size: 10,
  }))
  const archive = useApi<Application[]>(archived ? archiveApi : null)

  return <>
    <PageTitle title="Заявки на абонементы"><Link className="button primary" to="/applications/new"><Plus size={18} />Создать заявку</Link></PageTitle>
    <div className="tabs">
      <Link to="/applications" aria-current={!archived ? 'page' : undefined}>Заявки</Link>
      <Link to={archiveUi} aria-current={archived ? 'page' : undefined}><Archive size={16} />Архив</Link>
    </div>
    <section className="panel">
      {archived ? <QueryState query={archive}>{(items) => <ApplicationRows items={items} archived />}</QueryState> :
        <>
          <SearchForm query={filters.key} onSubmit={filters.apply}>
            <Field title="Поиск"><input name="search" defaultValue={filters.get('search')} placeholder="Клиент или комментарий" /></Field>
            <Field title="Клиент"><input name="clientId" type="number" min={1} step={1} defaultValue={filters.get('clientId')} placeholder="ID клиента" /></Field>
            <Field title="Статус"><select name="status" defaultValue={filters.get('status')}><option value="">Все статусы</option><Options values={applicationStatuses} /></select></Field>
            <Field title="Абонемент"><select key={types.data ? 'loaded' : 'loading'} name="membershipType" defaultValue={filters.get('membershipType')}>
              <option value="">Все типы</option>
              {filters.get('membershipType') && !types.data?.some(({ code }) => code === filters.get('membershipType'))
                ? <option value={filters.get('membershipType')}>{filters.get('membershipType')}</option> : null}
              {types.data?.map(({ code, name }) => <option key={code} value={code}>{name}</option>)}
            </select></Field>
            <Field title="Сортировка"><select name="sortBy" defaultValue={filters.get('sortBy')}>
              <option value="">По номеру</option><option value="createdAt">По дате создания</option><option value="startDate">По дате начала</option>
              <option value="price">По сумме</option><option value="status">По статусу</option><option value="membershipType">По типу</option>
            </select></Field>
            <Field title="Порядок"><select name="direction" defaultValue={filters.get('direction')}>
              <option value="">По убыванию</option><option value="ASC">По возрастанию</option>
            </select></Field>
          </SearchForm>
          {types.isError ? <ErrorNotice error={types.error} retry={() => void types.refetch()} /> : null}
          <QueryState query={listing}>{(page) => <>
            <ApplicationRows items={page.content} archived={false} />
            <Pagination page={page.number} pages={page.totalPages} total={page.totalElements} onPage={filters.go} />
          </>}</QueryState>
        </>}
    </section>
  </>
}

function ApplicationCard({ item, archived }: { item: Application; archived: boolean }) {
  const action = useAction()
  const navigate = useNavigate()
  const path = applicationsPath + '/' + item.id
  const uiPath = '/applications/' + item.id
  const back: [string, string] = archived ? [archiveUi, 'Архив заявок'] : ['/applications', 'Заявки']

  function updateArchive() {
    if (!archived && !window.confirm('Перенести заявку в архив?')) return
    void action.run(() => api<void>(path + (archived ? '/restore' : ''), json(archived ? 'PATCH' : 'DELETE')), {
      done: () => navigate(uiPath + (archived ? '' : '?view=archive'), { replace: true }),
    })
  }

  function remove() {
    if (!window.confirm('Окончательно удалить заявку № ' + item.id + '? Это действие необратимо.')) return
    void action.run(() => api<void>(path + '/permanent', json('DELETE')), { done: () => navigate(archiveUi, { replace: true }) })
  }

  return <>
    <PageTitle title={'Заявка № ' + item.id} back={back}>
      {!archived ? <Link className="button" to={uiPath + '/edit'}>Редактировать</Link> : null}
      <button className="button" disabled={action.busy} onClick={updateArchive}>{archived ? 'Восстановить' : 'Архивировать'}</button>
      {archived ? <button className="button danger" disabled={action.busy} onClick={remove}>Удалить окончательно</button> : null}
    </PageTitle>
    <ActionNotice action={action} />
    <section className="panel section-card editor">
      <div className="section-title"><h2>{item.membershipTypeName}</h2>{archived ? <Badge>В архиве</Badge> : null}</div>
      <Info items={[
        ['Клиент', <Link className="subtle-link" to={'/clients/' + item.clientId}>{item.clientFullName}</Link>],
        ['Статус', <Status value={item.status} variants={applicationStatuses} />],
        ['Цена', formatPrice(item.price)], ['Начало', formatDate(item.startDate)], ['Создана', formatDate(item.createdAt, true)],
        ['Описание типа', item.membershipTypeDescription], ['Срок, месяцев', item.durationMonths],
        ['Тип доступен', item.membershipTypeActive ? 'Да' : 'Нет'], ['Комментарий', item.comment],
      ]} />
    </section>
  </>
}

export function ApplicationDetail() {
  const { id } = useParams()
  const [params] = useSearchParams()
  const archived = params.get('view') === 'archive'
  const query = useApi<Application>(archived ? null : applicationsPath + '/' + id)
  const archive = useApi<Application[]>(archived ? archiveApi : null)
  return archived ? <QueryState query={archive}>{(items) => {
    const item = items.find((entry) => String(entry.id) === id)
    return item ? <ApplicationCard key={item.id + '-archive'} item={item} archived /> :
      <section className="panel section-card"><h1>Заявка не найдена в архиве</h1><Link to={archiveUi}>Вернуться в архив</Link></section>
  }}</QueryState> : <QueryState query={query}>{(item) => <ApplicationCard key={item.id} item={item} archived={false} />}</QueryState>
}

function ClientPicker({ initialId, initialName }: { initialId?: number; initialName?: string }) {
  const [search, setSearch] = useState('')
  const [selected, setSelected] = useState(initialId ? String(initialId) : '')
  const [selectedName, setSelectedName] = useState(initialName || '')
  const deferred = useDeferredValue(search.trim())
  const clients = useApi<Page<Client>>(endpoint('/clients', { search: deferred, sortBy: 'fullName', size: 25 }))
  const initialClient = useApi<Client>(initialId && !initialName ? '/clients/' + initialId : null)
  const rows = clients.data?.content || []
  const current = rows.find((client) => String(client.id) === selected)
  const archivedClient = initialClient.data?.archived && String(initialId) === selected
  return <div className="picker">
    <Field title="Найти клиента"><input value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Имя, почта или телефон" /></Field>
    <Field title="Клиент"><select name="clientId" value={selected} required onChange={(event) => {
      const id = event.target.value
      setSelected(id)
      setSelectedName(rows.find((client) => String(client.id) === id)?.fullName || initialClient.data?.fullName || initialName || '')
    }}>
      <option value="">Выберите клиента</option>
      {selected && !current ? <option value={selected}>{selectedName || initialClient.data?.fullName || 'Клиент № ' + selected}</option> : null}
      {rows.map((client) => <option key={client.id} value={client.id}>{client.fullName} · {client.clientCode}</option>)}
    </select></Field>
    {clients.isError ? <ErrorNotice error={clients.error} retry={() => void clients.refetch()} /> : null}
    {clients.isPending || deferred !== search.trim() ? <small role="status">Загрузка списка…</small> : null}
    {clients.data?.totalElements === 0 ? <small>Клиенты не найдены.</small> : null}
    {clients.data && clients.data.totalElements > rows.length ? <small>Уточните поиск, чтобы увидеть нужного клиента.</small> : null}
    {archivedClient ? <small>Выбранный клиент в архиве. Выберите другого клиента.</small> : null}
  </div>
}

function ApplicationForm({ item, initialClientId }: { item?: Application; initialClientId?: number }) {
  const action = useAction()
  const navigate = useNavigate()
  const types = useApi<MembershipType[]>('/membership-types')
  const cancel = item ? '/applications/' + item.id : '/applications'

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    const fields: ApplicationFields = {
      clientId: Number(value(form, 'clientId')), membershipType: value(form, 'membershipType'),
      status: value(form, 'status'), price: Number(value(form, 'price')), startDate: value(form, 'startDate'),
      comment: value(form, 'comment') || null,
    }
    void action.run(() => api<Application>(item ? applicationsPath + '/' + item.id : applicationsPath, json(item ? 'PUT' : 'POST', fields)), {
      done: (saved) => navigate('/applications/' + saved.id),
    })
  }

  return <>
    <PageTitle title={item ? 'Редактирование заявки' : 'Новая заявка'} back={[cancel, item ? 'Заявка № ' + item.id : 'Заявки']} />
    <form className="panel section-card form-stack editor" onSubmit={submit}>
      <ActionNotice action={action} />
      <ClientPicker initialId={item?.clientId ?? initialClientId} initialName={item?.clientFullName} />
      <QueryState query={types}>{(options) => <Field title="Тип абонемента"><select name="membershipType" required
        defaultValue={options.some(({ code }) => code === item?.membershipType) ? item?.membershipType : ''}>
        <option value="">{item && !item.membershipTypeActive ? 'Выберите активный тип абонемента' : 'Выберите тип'}</option>
        {options.map(({ code, name }) => <option key={code} value={code}>{name}</option>)}
      </select></Field>}</QueryState>
      <Field title="Статус"><select name="status" defaultValue={item?.status || 'NEW'} required><Options values={applicationStatuses} /></select></Field>
      <div className="form-grid">
        <Field title="Цена"><input name="price" type="number" min="0.01" max="99999999.99" step="0.01" defaultValue={item?.price} required /></Field>
        <Field title="Дата начала"><input name="startDate" type="date" defaultValue={item?.startDate} required /></Field>
      </div>
      <Field title="Комментарий"><textarea name="comment" rows={4} maxLength={500} defaultValue={item?.comment ?? ''} /></Field>
      <div className="actions"><button className="button primary" disabled={action.busy || !types.data?.length}>Сохранить</button>
        <Link className="button quiet" to={cancel}>Отмена</Link></div>
    </form>
  </>
}

export function ApplicationEditor() {
  const { id } = useParams()
  const [params] = useSearchParams()
  const query = useApi<Application>(id ? applicationsPath + '/' + id : null)
  const clientId = Number(params.get('clientId'))
  return id ? <QueryState query={query}>{(item) => <ApplicationForm key={item.id} item={item} />}</QueryState> :
    <ApplicationForm key={'new-' + clientId} initialClientId={Number.isSafeInteger(clientId) && clientId > 0 ? clientId : undefined} />
}
