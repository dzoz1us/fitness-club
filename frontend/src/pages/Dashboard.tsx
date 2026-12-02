import type { ReactNode } from 'react'
import { ArrowUpRight, ClipboardList, Plus, Users } from 'lucide-react'
import { Link } from 'react-router-dom'
import { useApi } from '../api'
import type { Application, ApplicationAnalytics, ClientAnalytics, MembershipType, Page } from '../types'
import {
  PageTitle, QueryState, Status, Table, applicationStatuses, clientStatuses, formatDate,
  formatNumber, formatPrice, label, palette,
} from '../ui'

function Distribution({ counts, labels }: { counts: Record<string, number>; labels: Record<string, string> }) {
  const entries = Object.entries(counts).filter(([, count]) => count > 0).sort((a, b) => b[1] - a[1])
  const total = entries.reduce((sum, [, count]) => sum + count, 0)
  if (!total) return <p className="muted">Пока нет данных.</p>
  return <>
    <div className="distribution" aria-hidden="true">
      {entries.map(([key, count], index) => <span key={key} style={{ flexGrow: count, background: palette[index % palette.length] }} />)}
    </div>
    <ul className="legend">
      {entries.map(([key, count], index) => <li key={key}>
        <span className="legend-dot" style={{ background: palette[index % palette.length] }} />
        <span>{label(labels, key)}</span><strong>{formatNumber(count)}</strong>
      </li>)}
    </ul>
  </>
}

function Metric({ title, children, note }: { title: string; children: ReactNode; note?: string }) {
  return <div className="metric"><span>{title}</span><strong>{children}</strong>{note ? <small>{note}</small> : null}</div>
}

export function Dashboard() {
  const clients = useApi<ClientAnalytics>('/analytics/clients')
  const applications = useApi<ApplicationAnalytics>('/analytics/applications')
  const recent = useApi<Page<Application>>('/membership-applications?page=0&size=5')
  const membershipTypes = useApi<MembershipType[]>('/membership-types')
  const typeNames = Object.fromEntries((membershipTypes.data || []).map(({ code, name }) => [code, name]))

  return <>
    <PageTitle title="Обзор">
      <Link to="/clients/new" className="button"><Plus size={18} />Клиент</Link>
      <Link to="/applications/new" className="button primary"><Plus size={18} />Заявка</Link>
    </PageTitle>
    <div className="overview">
      <section className="panel section-card overview-card">
        <div className="section-title"><h2><Users size={20} />Клиенты</h2><Link to="/clients" className="text-button">Открыть <ArrowUpRight size={16} /></Link></div>
        <QueryState query={clients}>{(data) => <>
          <div className="metrics">
            <Metric title="Вне архива" note={formatNumber(data.archivedClients) + ' в архиве'}>{formatNumber(data.activeClients)}</Metric>
            <Metric title="Посещения" note={formatNumber(data.averageVisitsPerActiveClient) + ' в среднем на клиента'}>{formatNumber(data.totalVisits)}</Metric>
          </div>
          <h3>Клиенты по статусам</h3><Distribution counts={data.activeClientsByStatus} labels={clientStatuses} />
        </>}</QueryState>
      </section>
      <section className="panel section-card overview-card">
        <div className="section-title"><h2><ClipboardList size={20} />Заявки</h2><Link to="/applications" className="text-button">Открыть <ArrowUpRight size={16} /></Link></div>
        <QueryState query={applications}>{(data) => <>
          <div className="metrics">
            <Metric title="Вне архива" note={formatNumber(data.archivedApplications) + ' в архиве'}>{formatNumber(data.activeApplications)}</Metric>
            <Metric title="Сумма заявок">{formatPrice(data.totalRequestedAmount)}</Metric>
          </div>
          <h3>Заявки по статусам</h3><Distribution counts={data.applicationsByStatus} labels={applicationStatuses} />
        </>}</QueryState>
      </section>
    </div>
    <div className="overview overview-secondary">
      <section className="panel section-card">
        <div className="section-title"><h2>Последние заявки</h2><Link to="/applications" className="text-button">Все заявки <ArrowUpRight size={16} /></Link></div>
        <QueryState query={recent}>{(data) => <Table headings={['Клиент', 'Абонемент', 'Статус', 'Начало']}
          empty={data.content.length ? undefined : 'Заявок пока нет.'}>
          {data.content.map((item) => <tr key={item.id}>
            <td><Link className="cell-link" to={'/applications/' + item.id}>{item.clientFullName}</Link></td>
            <td>{item.membershipTypeName}</td><td><Status value={item.status} variants={applicationStatuses} /></td>
            <td>{formatDate(item.startDate)}</td>
          </tr>)}
        </Table>}</QueryState>
      </section>
      <section className="panel section-card">
        <h2>Заявки по абонементам</h2>
        <QueryState query={applications}>{(data) => <Distribution counts={data.applicationsByMembershipType} labels={typeNames} />}</QueryState>
      </section>
    </div>
  </>
}
