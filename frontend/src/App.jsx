import { Link, Route, Routes } from 'react-router-dom'
import ProtectedRoute from './components/ProtectedRoute'
import RoleRoute from './components/RoleRoute'
import Navbar from './components/Navbar'
import Login from './pages/Login'
import Register from './pages/Register'
import Dashboard from './pages/Dashboard'
import Profile from './pages/Profile'
import MyIncidents from './pages/MyIncidents'
import AssignedIncidents from './pages/AssignedIncidents'
import AdminIncidents from './pages/AdminIncidents'
import AdminUsers from './pages/AdminUsers'
import NewIncident from './pages/NewIncident'
import IncidentDetails from './pages/IncidentDetails'

export default function App() {
  return <Routes>
    <Route path="/login" element={<Login/>}/><Route path="/register" element={<Register/>}/>
    <Route element={<ProtectedRoute/>}><Route element={<Navbar/>}>
      <Route index element={<Dashboard/>}/><Route path="profile" element={<Profile/>}/>
      <Route path="incidents/:id" element={<IncidentDetails/>}/>
      <Route element={<RoleRoute role="EMPLOYEE"/>}><Route path="incidents/my" element={<MyIncidents/>}/><Route path="incidents/new" element={<NewIncident/>}/></Route>
      <Route element={<RoleRoute role="TECHNICIAN"/>}><Route path="incidents/assigned" element={<AssignedIncidents/>}/></Route>
      <Route element={<RoleRoute role="ADMIN"/>}><Route path="admin/users" element={<AdminUsers/>}/><Route path="admin/incidents" element={<AdminIncidents/>}/></Route>
      <Route path="*" element={<section className="panel"><h1>Page introuvable</h1><Link to="/">Retour au tableau de bord</Link></section>}/>
    </Route></Route>
  </Routes>
}
