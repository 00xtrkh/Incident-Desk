import { Navigate, Outlet } from 'react-router-dom'
import { useSession } from './Session'

export default function ProtectedRoute() {
  return useSession().session?.token ? <Outlet /> : <Navigate to="/login" replace />
}
