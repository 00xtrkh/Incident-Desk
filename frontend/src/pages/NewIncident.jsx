import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { incidentService } from '../services/incidentService'
import { explain } from '../services/api'
import { category, priority } from '../labels'
import { PageTitle, Feedback } from '../components/Elements'

export default function NewIncident() {
  const navigate = useNavigate()
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  async function submit(e) {
    e.preventDefault()
    const form = Object.fromEntries(new FormData(e.currentTarget))
    setError(''); setBusy(true)
    try { const i = await incidentService.create(form); navigate('/incidents/' + i.id) }
    catch (err) { setError(explain(err)) } finally { setBusy(false) }
  }
  return <><PageTitle title="Déclarer un incident" sub="Précisez le service concerné, les symptômes et leur impact."/>
    <form className="panel formpanel" onSubmit={submit}><label>Titre<input name="title" maxLength={150} required placeholder="Ex. Coupures réseau en salle B12"/></label>
    <div className="pair"><label>Catégorie<select name="category" defaultValue="" required><option value="" disabled>Choisir une catégorie</option>{Object.entries(category).map(([k,v]) => <option key={k} value={k}>{v}</option>)}</select></label>
    <label>Priorité<select name="priority" defaultValue="" required><option value="" disabled>Choisir une priorité</option>{Object.entries(priority).map(([k,v]) => <option key={k} value={k}>{v}</option>)}</select></label></div>
    <label>Description<textarea name="description" rows={6} maxLength={4000} required/></label><Feedback error={error}/><div className="actions"><button className="primary" disabled={busy}>Enregistrer l’incident</button><Link to="/incidents/my">Annuler</Link></div></form></>
}
