import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { Brand, Feedback } from '../components/Elements'
import { authService } from '../services/authService'
import { explain } from '../services/api'

export default function Register() {
  const navigate = useNavigate()
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  async function submit(e) {
    e.preventDefault()
    const form = Object.fromEntries(new FormData(e.currentTarget))
    setBusy(true); setError('')
    try { await authService.register(form); navigate('/login?created=1', { replace: true }) }
    catch (err) { setError(explain(err)) } finally { setBusy(false) }
  }
  return <main className="auth"><section className="authcard"><Brand/><h1>Créer un compte</h1><p>Votre compte employé permet de déclarer et de suivre vos incidents.</p><Feedback error={error}/>
    <form onSubmit={submit}><label>Nom complet<input name="fullName" autoComplete="name" maxLength={100} required/></label><label>Adresse e-mail<input name="email" type="email" autoComplete="email" required/></label><label>Mot de passe · 10 caractères minimum<input name="password" type="password" autoComplete="new-password" minLength={10} maxLength={72} required/></label><button className="primary" disabled={busy}>Créer mon compte</button></form><footer><Link to="/login">Retour à la connexion</Link></footer></section></main>
}
