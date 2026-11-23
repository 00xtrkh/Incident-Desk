import { Link, Outlet } from 'react-router-dom'
import { useSession } from './Session'

export default function RoleRoute({ role }) {
  if (useSession().session.role === role) return <Outlet />
  return <section className="panel"><h1>Accès interdit</h1><p>Votre rôle ne donne pas accès à cette page.</p><Link to="/">Retour au tableau de bord</Link></section>
}
