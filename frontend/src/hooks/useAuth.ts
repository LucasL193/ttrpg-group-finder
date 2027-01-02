import { createContext, useContext } from 'react'

export interface Auth {
    token: string | null
    username: string | null
    login: (token: string, username: string) => void
    logout: () => void
}

export const AuthContext = createContext<Auth | null>(null)

export function useAuth() {
    const auth = useContext(AuthContext)
    if (!auth) throw new Error('useAuth must be used inside AuthProvider')
    return auth
}