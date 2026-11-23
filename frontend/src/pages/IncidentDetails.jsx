import { useState, useCallback } from 'react'
import { Link, useParams } from 'react-router-dom'
import { incidentService as api } from '../services/incidentService'
import { explain } from '../services/api'
import { useSession } from '../components/Session'
import { useLoad } from '../components/useLoad'
import { PageTitle, LoadState, Badge, Feedback } from '../components/Elements'
import { ref, category, date, listPaths, status } from '../labels'

const transitions = { OPEN: ['ASSIGNED','IN_PROGRESS'], ASSIGNED: ['IN_PROGRESS'], IN_PROGRESS: ['RESOLVED'], RESOLVED: ['CLOSED'], CLOSED: [] }

export default function IncidentDetails() {
  const { id } = useParams()
  const { session: { role } } = useSession()
  const state = useLoad(useCallback(() => Promise.all([api.detail(id), role === 'ADMIN' ? api.users() : []]), [id, role]))
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const [message, setMessage] = useState('')
  async function submit(e, operation, message) {
    e.preventDefault()
    const form = e.currentTarget
    const value = new FormData(form).get('value')
    setBusy(true); setError(''); setMessage('')
    try { await operation(id, value); form.reset(); state.reload(); setMessage(message) }
    catch (err) { setError(explain(err)) } finally { setBusy(false) }
  }
  if (!state.data) return <LoadState state={state}/>
  const [{ incident: i, description, history, comments }, users] = state.data
  const editable = i.status !== 'CLOSED'
  return <><Link className="back" to={listPaths[role]}>← Liste des incidents</Link><PageTitle title={i.title} sub={ref(i.id) + ' · ' + category[i.category]}/>
    <div className="details"><div><section className="panel"><div className="headingline"><h2>Fiche de l’incident</h2><Badge value={i.status}/></div><p className="bodytext">{description}</p><dl className="facts"><div><dt>Déclaré par</dt><dd>{i.createdBy.fullName}</dd></div><div><dt>Technicien</dt><dd>{i.assignedTo?.fullName || 'En attente d’affectation'}</dd></div><div><dt>Priorité</dt><dd><Badge value={i.priority}/></dd></div><div><dt>Création</dt><dd>{date(i.createdAt)}</dd></div></dl></section>
    <section className="panel"><h2>Notes de traitement</h2>{comments.length ? comments.map(c => <article className="note" key={c.id}><strong>{c.author.fullName}</strong><small>{date(c.createdAt)}</small><p className="bodytext">{c.text}</p></article>) : <p className="muted">Aucune note enregistrée.</p>}
    {role === 'TECHNICIAN' && editable && <form onSubmit={e => submit(e, api.comment, 'Note ajoutée.')}><label>Nouvelle note<textarea name="value" required maxLength={2000} rows={3}/></label><button disabled={busy}>Ajouter la note</button></form>}</section></div>
    <section className="panel history"><h2>Historique</h2><ol>{history.map(h => <li key={h.id}><small>{date(h.createdAt)}</small><b>{h.text}</b><span>{h.author.fullName}</span></li>)}</ol></section></div>
    {role !== 'EMPLOYEE' && editable && <section className="panel"><h2>Traitement</h2><div className="controls">{role === 'ADMIN' && <form onSubmit={e => submit(e, api.assign, 'Affectation enregistrée.')}><label>Technicien<select name="value" defaultValue={i.assignedTo?.id || ''} required><option value="" disabled>Sélectionner</option>{users.filter(u => u.role === 'TECHNICIAN' && u.enabled).map(u => <option key={u.id} value={u.id}>{u.fullName}</option>)}</select></label><button disabled={busy}>Affecter</button></form>}
    {i.assignedTo && <form onSubmit={e => submit(e, api.status, 'Statut mis à jour.')}><label>Nouveau statut<select name="value" defaultValue="" required><option value="" disabled>Sélectionner</option>{transitions[i.status].map(k => <option key={k} value={k}>{status[k]}</option>)}</select></label><button disabled={busy}>Mettre à jour</button></form>}</div></section>}
    <Feedback error={error} message={message}/></>
}
