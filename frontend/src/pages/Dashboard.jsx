import { useCallback } from 'react'
import { Link } from 'react-router-dom'
import { useSession } from '../components/Session'
import { useLoad } from '../components/useLoad'
import { IncidentTable, LoadState, PageTitle } from '../components/Elements'
import { incidentService as api } from '../services/incidentService'
import { listPaths, priority } from '../labels'

function indicators(role, rows, s) {
  const count = state => rows.filter(i => i.status === state).length
  if (role === 'ADMIN') return [['Utilisateurs', s.users], ['Employés', s.employees], ['Techniciens', s.technicians], ['Incidents', s.incidents], ['Ouverts', s.open], ['En cours', s.inProgress], ['Clôturés', s.closed]]
  if (role === 'TECHNICIAN') return [['Incidents affectés', rows.length], ['Critiques', rows.filter(i => i.priority === 'CRITICAL').length], ['En cours', count('IN_PROGRESS')], ['Résolus', count('RESOLVED')]]
  return [['Mes incidents', rows.length], ['Ouverts', count('OPEN')], ['En cours', count('IN_PROGRESS')], ['Résolus ou clôturés', count('RESOLVED') + count('CLOSED')]]
}
export default function Dashboard() {
  const { session: { role } } = useSession()
  const load = useCallback(() => Promise.all([api.list(role), role === 'ADMIN' ? api.stats() : null]), [role])
  const state = useLoad(load)
  const [rows, statistics] = state.data || [[], null]
  const subtitles = { EMPLOYEE: 'Les incidents que vous avez déclarés et leur avancement.', TECHNICIAN: 'Votre file de traitement et les priorités d’intervention.', ADMIN: 'Vue générale des incidents et des comptes de l’entreprise.' }
  return <><PageTitle title="Tableau de bord" sub={subtitles[role]}>{role === 'EMPLOYEE' && <Link className="primary" to="/incidents/new">＋ Déclarer un incident</Link>}</PageTitle>
    <LoadState state={state}/>{state.data && <>
      <section className="metrics" aria-label="Indicateurs">{indicators(role, rows, statistics).map(([label, value]) => <div className="metric" key={label}><span>{label}</span><strong>{value}</strong></div>)}</section>
      <div className="panel flush"><div className="panelhead"><h2>Derniers incidents</h2><Link to={listPaths[role]}>Voir tout →</Link></div><IncidentTable rows={rows.slice(0, 5)}/></div>
      <div className="panel"><h2>Répartition par priorité</h2><div className="distribution">{Object.entries(priority).map(([key, label]) => {
        const n = rows.filter(i => i.priority === key).length
        return <div key={key}><div><span>{label}</span><b>{n}</b></div><div className="track"><span className={key} style={{width: (rows.length ? 100 * n / rows.length : 0) + '%'}}/></div></div>
      })}</div></div></>}</>
}
