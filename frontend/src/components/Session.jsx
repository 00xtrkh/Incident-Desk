import { createContext, useContext, useState } from 'react'
import { readSession } from '../services/api'
import { authService } from '../services/authService'

const Context = createContext(null)
export function SessionProvider({ children }) {
  const [session, setSession] = useState(readSession)
  function connect(data) { authService.save(data); setSession(data) }
  function disconnect() { authService.clear(); setSession(null) }
  return <Context.Provider value={{ session, connect, disconnect }}>{children}</Context.Provider>
}
export function useSession() { return useContext(Context) }
