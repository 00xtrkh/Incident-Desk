import { useEffect, useState } from 'react'
import { explain } from '../services/api'

export function useLoad(load) {
  const [result, setResult] = useState({ data: null, error: '', loading: true })
  const [revision, setRevision] = useState(0)
  useEffect(() => {
    let active = true
    setResult({ data: null, error: '', loading: true })
    load().then(data => {
      if (active) setResult({ data, error: '', loading: false })
    }).catch(error => {
      if (active) setResult({ data: null, error: explain(error), loading: false })
    })
    return () => { active = false }
  }, [load, revision])
  return { ...result, reload: () => setRevision(n => n + 1) }
}
