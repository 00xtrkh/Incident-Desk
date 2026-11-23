import { useState, useCallback } from 'react'
import { Link } from 'react-router-dom'
import { incidentService } from '../services/incidentService'
import { IncidentTable, LoadState, PageTitle } from './Elements'
import { useLoad } from './useLoad'
import { ref, status } from '../labels'

export default function IncidentList({ role, title }) {
  const state = useLoad(useCallback(() => incidentService.list(role), [role]))
  const [query, setQuery] = useState('')
  const [filter, setFilter] = useState('')
  const rows = (state.data || []).filter(i => (!filter || i.status === filter) && (i.title + ' ' + ref(i.id)).toLowerCase().includes(query.toLowerCase().trim()))
  return <><PageTitle title={title}>{role === 'EMPLOYEE' && <Link to="/incidents/new" className="primary">＋ Déclarer un incident</Link>}</PageTitle>
    <LoadState state={state}/>{state.data && <div className="panel flush"><div className="filters"><label>Rechercher<input type="search" placeholder="Titre ou référence" value={query} onChange={e => setQuery(e.target.value)}/></label><label>Statut<select value={filter} onChange={e => setFilter(e.target.value)}><option value="">Tous les statuts</option>{Object.entries(status).map(([k,v]) => <option key={k} value={k}>{v}</option>)}</select></label></div><IncidentTable rows={rows}/></div>}</>
}
