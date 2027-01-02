import { useState, type ReactNode } from 'react'
import { AuthContext } from '../hooks/useAuth.ts'

function AuthProvider({ children }: { children: ReactNode }) {
    const [token, setToken] = useState(() => localStorage.getItem('token'))
    const [username, setUsername] = useState(() => localStorage.getItem('username'))

    const login = (newToken: string, newUsername: string) => {
        localStorage.setItem('token', newToken)
        localStorage.setItem('username', newUsername)
        setToken(newToken)
        setUsername(newUsername)
    }

    const logout = () => {
        localStorage.removeItem('token')
        localStorage.removeItem('username')
        setToken(null)
        setUsername(null)
    }

    return <AuthContext value={{ token, username, login, logout }}>{children}</AuthContext>
}

export default AuthProvider