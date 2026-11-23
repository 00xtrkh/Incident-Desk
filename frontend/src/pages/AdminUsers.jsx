import { useState } from 'react'
import { incidentService as api } from '../services/incidentService'
import { useLoad } from '../components/useLoad'
import { Feedback, LoadState, PageTitle } from '../components/Elements'
import { explain } from '../services/api'
import { roles } from '../labels'
import { useSession } from '../components/Session'

export default function AdminUsers() {
  const state = useLoad(api.users)
  const { session } = useSession()
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  async function toggle(user) {
    setError(''); setBusy(true)
    try { await api.enable(user.id, !user.enabled); state.reload() }
    catch (err) { setError(explain(err)) } finally { setBusy(false) }
  }
  return <><PageTitle title="Utilisateurs" sub="Comptes de l’entreprise et état de leur accès."/><LoadState state={state}/><Feedback error={error}/>
    {state.data && <section className="panel flush scroll"><table><thead><tr><th>Utilisateur</th><th>Rôle</th><th>Accès</th><th>Action</th></tr></thead><tbody>{state.data.map(u => <tr key={u.id}><td><strong>{u.fullName}</strong><small>{u.email}</small></td><td>{roles[u.role]}</td><td><span className={'badge ' + (u.enabled ? 'RESOLVED' : 'CLOSED')}>{u.enabled ? 'Actif' : 'Désactivé'}</span></td><td>{u.email === session.email ? 'Votre compte' : <button disabled={busy} onClick={() => toggle(u)}>{u.enabled ? 'Désactiver' : 'Activer'}</button>}</td></tr>)}</tbody></table></section>}</>
}
