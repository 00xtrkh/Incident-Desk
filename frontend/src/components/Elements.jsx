import { category, date, priority, ref, status } from '../labels'
import { Link } from 'react-router-dom'

export function Brand() {
  return <span className="brand"><b className="mark" aria-hidden="true">i<span>/</span></b>Incident Desk</span>
}
export function Feedback({ error, message }) {
  if (error) return <p role="alert" className="feedback error">{error}</p>
  return message ? <p role="status" className="feedback">{message}</p> : null
}
export function LoadState({ state }) {
  if (state.loading) return <p role="status" className="panel">Chargement…</p>
  if (state.error) return <div className="panel"><Feedback error={state.error}/><button onClick={state.reload}>Réessayer</button></div>
  return null
}
export function Badge({ value }) {
  return <span className={'badge ' + value}>{status[value] || priority[value] || value}</span>
}
export function PageTitle({ title, sub, children }) {
  return <header className="page-title"><div><h1>{title}</h1>{sub && <p>{sub}</p>}</div>{children}</header>
}
export function IncidentTable({ rows, empty = 'Aucun incident à afficher.' }) {
  if (!rows.length) return <p className="empty">{empty}</p>
  return <div className="scroll"><table><thead><tr><th>Incident</th><th>Priorité</th><th>Statut</th><th>Mise à jour</th></tr></thead><tbody>
    {rows.map(i => <tr key={i.id}><td><small>{ref(i.id)} · {category[i.category]}</small><Link className="rowlink" to={'/incidents/' + i.id}>{i.title}</Link></td><td><Badge value={i.priority}/></td><td><Badge value={i.status}/></td><td className="date">{date(i.updatedAt)}</td></tr>)}
  </tbody></table></div>
}
