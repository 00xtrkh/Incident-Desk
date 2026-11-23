import { useState } from 'react'
import { Link, Navigate, useNavigate, useSearchParams } from 'react-router-dom'
import { useSession } from '../components/Session'
import { Brand, Feedback } from '../components/Elements'
import { authService } from '../services/authService'
import { explain } from '../services/api'

export default function Login() {
  const { session, connect } = useSession()
  const navigate = useNavigate()
  const [params] = useSearchParams()
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  if (session) return <Navigate to="/" replace />
  async function submit(e) {
    e.preventDefault()
    const form = Object.fromEntries(new FormData(e.currentTarget))
    setBusy(true); setError('')
    try { connect(await authService.login(form)); navigate('/', { replace: true }) }
    catch (err) { setError(explain(err)) } finally { setBusy(false) }
  }
  return <main className="auth"><section className="authcard"><Brand/><h1>Connexion</h1><p>Accédez à votre espace de suivi des incidents.</p>
    <Feedback error={error} message={params.has('expired') ? 'Votre session a expiré. Reconnectez-vous.' : params.has('created') ? 'Compte créé. Vous pouvez vous connecter.' : params.has('changed') ? 'Mot de passe modifié. Reconnectez-vous.' : ''}/>
    <form onSubmit={submit}><label>Adresse e-mail<input name="email" type="email" autoComplete="username" required/></label><label>Mot de passe<input name="password" type="password" autoComplete="current-password" required/></label><button className="primary" disabled={busy}>Se connecter</button></form>
    <footer>Première visite ? <Link to="/register">Créer un compte</Link></footer></section></main>
}
