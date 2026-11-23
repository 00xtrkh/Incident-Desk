import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom'
import { useSession } from './Session'
import { Brand } from './Elements'
import { listPaths, roles } from '../labels'

export default function Navbar() {
  const { session, disconnect } = useSession()
  const navigate = useNavigate()
  const { role, fullName } = session
  return <div className="shell"><aside className="sidebar">
    <Link className="brandlink" to="/"><Brand/></Link>
    <nav aria-label="Navigation principale">
      <NavLink to="/" end><i aria-hidden="true">▦</i>Tableau de bord</NavLink>
      <NavLink to={listPaths[role]}><i aria-hidden="true">▤</i>{role === 'ADMIN' ? 'Tous les incidents' : role === 'EMPLOYEE' ? 'Mes incidents' : 'Incidents affectés'}</NavLink>
      {role === 'EMPLOYEE' && <NavLink to="/incidents/new"><i aria-hidden="true">＋</i>Déclarer un incident</NavLink>}
      {role === 'ADMIN' && <NavLink to="/admin/users"><i aria-hidden="true">♧</i>Utilisateurs</NavLink>}
      <NavLink to="/profile"><i aria-hidden="true">◎</i>Mon profil</NavLink>
    </nav>
    <div className="account"><b>{fullName}</b><small>{roles[role]}</small><button onClick={() => { disconnect(); navigate('/login', { replace: true }) }}>Déconnexion</button></div>
  </aside><div className="work"><div className="topbar"><span>Centre de suivi</span><span className="role"><span className="dot"/>Espace {roles[role].toLowerCase()}</span></div><main><Outlet/></main></div></div>
}
