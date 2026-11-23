import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useSession } from '../components/Session'
import { useLoad } from '../components/useLoad'
import { Feedback, LoadState, PageTitle } from '../components/Elements'
import { authService } from '../services/authService'
import { explain } from '../services/api'
import { roles } from '../labels'

export default function Profile() {
  const { connect, disconnect } = useSession()
  const navigate = useNavigate()
  const state = useLoad(authService.profile)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)
  async function submit(e, changePassword) {
    e.preventDefault()
    const form = Object.fromEntries(new FormData(e.currentTarget))
    setBusy(true); setError(''); setMessage('')
    try {
      if (changePassword) {
        if (form.newPassword !== form.confirmation) { setError('La confirmation diffère.'); return }
        await authService.password(form); disconnect(); navigate('/login?changed=1', { replace: true })
      } else {
        connect(await authService.updateProfile(form)); state.reload(); setMessage('Profil enregistré.')
      }
    } catch (err) { setError(explain(err)) } finally { setBusy(false) }
  }
  return <><PageTitle title="Mon profil"/><Feedback error={error} message={message}/><LoadState state={state}/>
    {state.data && <div className="profilegrid"><form className="panel" onSubmit={e => submit(e, false)}><h2>Informations personnelles</h2><p className="muted">Rôle · {roles[state.data.role]}</p><label>Nom complet<input name="fullName" defaultValue={state.data.fullName} maxLength={100} required/></label><label>Adresse e-mail<input name="email" type="email" defaultValue={state.data.email} required/></label><button disabled={busy} className="primary">Enregistrer</button></form>
    <form className="panel" onSubmit={e => submit(e, true)}><h2>Mot de passe</h2><label>Ancien mot de passe<input type="password" autoComplete="current-password" name="oldPassword" required/></label><label>Nouveau mot de passe<input type="password" autoComplete="new-password" name="newPassword" minLength={10} maxLength={72} required/></label><label>Confirmation<input type="password" autoComplete="new-password" name="confirmation" required/></label><button disabled={busy}>Changer le mot de passe</button></form></div>}</>
}
