import { useState, type SubmitEvent } from 'react'
import { useNavigate } from 'react-router'
import { useAuth } from '../hooks/useAuth.ts'

function LoginPage() {
    const [username, setUsername] = useState('')
    const [password, setPassword] = useState('')
    const [message, setMessage] = useState<string | null>(null)
    const [isSubmitting, setIsSubmitting] = useState(false)
    const { login } = useAuth()
    const navigate = useNavigate()

    const handleSubmit = async (e: SubmitEvent<HTMLFormElement>) => {
        e.preventDefault()
        setIsSubmitting(true)
        setMessage(null)

        try {
            const res = await fetch('/api/auth/login', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ username, password }),
            })
            if (res.status === 401) {
                setMessage('Wrong username or password.')
                return
            }
            if (!res.ok) throw new Error(`HTTP ${res.status}`)
            setMessage('Login successful.')
            const data: { token: string } = await res.json()
            login(data.token, username)
            navigate('/')
        } catch {
            setMessage('Could not log in. Please try again.')
        } finally {
            setIsSubmitting(false)
        }
    }

    const inputClass = 'rounded-lg border border-slate-300 px-3 py-2'

    return (
        <form onSubmit={handleSubmit} className="mx-auto flex max-w-sm flex-col gap-4 rounded-xl border border-slate-200 bg-white p-8">
            <h1 className="text-2xl font-bold">Log in</h1>

            <label className="flex flex-col gap-1">
                Username
                <input className={inputClass} value={username} onChange={(e) => setUsername(e.target.value)} required />
            </label>

            <label className="flex flex-col gap-1">
                Password
                <input className={inputClass} type="password" value={password} onChange={(e) => setPassword(e.target.value)} required maxLength={72} />
            </label>

            <button type="submit" disabled={isSubmitting} className="rounded-lg bg-violet-700 px-4 py-2 font-semibold text-white disabled:opacity-50">
                {isSubmitting ? 'Logging in...' : 'Log in'}
            </button>

            {message && <p role="status">{message}</p>}
        </form>
    )
}

export default LoginPage