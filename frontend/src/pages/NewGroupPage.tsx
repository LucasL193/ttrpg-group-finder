import { useEffect, useState, type SubmitEvent } from 'react'
import { Link, Navigate, useNavigate } from 'react-router'
import { useAuth } from '../hooks/useAuth.ts'

interface GameSystem {
    id: number
    name: string
}

const DAYS = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY']

function NewGroupPage() {
    const { token, logout } = useAuth()
    const navigate = useNavigate()
    const [systems, setSystems] = useState<GameSystem[]>([])
    const [days, setDays] = useState<string[]>([])
    const [error, setError] = useState<string | null>(null)
    const [isSubmitting, setIsSubmitting] = useState(false)
    const [form, setForm] = useState({
        groupName: '',
        gameSystemId: '',
        groupMemberLimit: '5',
        description: '',
        time: '',
        timezone: Intl.DateTimeFormat().resolvedOptions().timeZone,
        gameFrequency: 'WEEKLY',
        mode: 'ONLINE',
        location: '',
        ownerRole: 'GM',
    })

    useEffect(() => {
        let ignore = false
        const load = async () => {
            try {
                const res = await fetch('/api/game-systems')
                if (!res.ok) throw new Error(`HTTP ${res.status}`)
                const data: GameSystem[] = await res.json()
                if (!ignore) setSystems(data)
            } catch {
                if (!ignore) setError('Could not load game systems.')
            }
        }
        load()
        return () => { ignore = true }
    }, [])

    if (!token) return <Navigate to="/login" replace />

    const handleChange = (e: { target: { name: string; value: string } }) => {
        const { name, value } = e.target
        setForm((prev) => ({ ...prev, [name]: value }))
    }

    const toggleDay = (day: string) => {
        setDays((prev) => (prev.includes(day) ? prev.filter((d) => d !== day) : [...prev, day]))
    }

    const handleSubmit = async (e: SubmitEvent<HTMLFormElement>) => {
        e.preventDefault()
        setIsSubmitting(true)
        setError(null)

        try {
            const res = await fetch('/api/game-groups', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${token}` },
                body: JSON.stringify({
                    ...form,
                    gameSystemId: Number(form.gameSystemId),
                    groupMemberLimit: Number(form.groupMemberLimit),
                    time: form.time || null,
                    location: form.mode === 'IN_PERSON' ? form.location : null,
                    day: days,
                }),
            })
            if (res.status === 401) {
                logout()
                return
            }
            const data = await res.json()
            if (!res.ok) {
                setError(data.detail ?? 'Please check the fields and try again.')
                return
            }
            navigate(`/groups/${data.uuid}`)
        } catch {
            setError('Could not create the group. Please try again.')
        } finally {
            setIsSubmitting(false)
        }
    }

    const input = 'rounded-lg border border-slate-300 bg-white px-3 py-2'
    const label = 'flex flex-col gap-1'

    return (
        <form onSubmit={handleSubmit} className="mx-auto flex max-w-2xl flex-col gap-4 rounded-xl border border-slate-200 bg-white p-8">
            <h1 className="text-3xl font-bold">New group</h1>

            <label className={label}>
                Group name
                <input className={input} name="groupName" value={form.groupName} onChange={handleChange} required />
            </label>

            <label className={label}>
                Game system
                <select className={input} name="gameSystemId" value={form.gameSystemId} onChange={handleChange} required>
                    <option value="">Choose...</option>
                    {systems.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}
                </select>
            </label>

            <label className={label}>
                Member limit (2 to 8)
                <input className={input} type="number" min="2" max="8" name="groupMemberLimit" value={form.groupMemberLimit} onChange={handleChange} required />
            </label>

            <label className={label}>
                Description
                <textarea className={input} rows={4} maxLength={2000} name="description" value={form.description} onChange={handleChange} />
            </label>

            <fieldset className="flex flex-wrap gap-4">
                <legend className="mb-1">Days</legend>
                {DAYS.map((day) => (
                    <label key={day} className="flex items-center gap-1">
                        <input type="checkbox" checked={days.includes(day)} onChange={() => toggleDay(day)} />
                        {day.slice(0, 3)}
                    </label>
                ))}
            </fieldset>

            <label className={label}>
                Time
                <input className={input} type="time" name="time" value={form.time} onChange={handleChange} />
            </label>

            <label className={label}>
                Timezone
                <input className={input} name="timezone" value={form.timezone} onChange={handleChange} required />
            </label>

            <label className={label}>
                Frequency
                <select className={input} name="gameFrequency" value={form.gameFrequency} onChange={handleChange}>
                    <option value="ONESHOT">One-shot</option>
                    <option value="WEEKLY">Weekly</option>
                    <option value="BIWEEKLY">Every 2 weeks</option>
                    <option value="MONTHLY">Monthly</option>
                    <option value="FLEXIBLE">Flexible</option>
                </select>
            </label>

            <fieldset className="flex gap-4">
                <legend className="mb-1">Mode</legend>
                <label className="flex items-center gap-1"><input type="radio" name="mode" value="ONLINE" checked={form.mode === 'ONLINE'} onChange={handleChange} />Online</label>
                <label className="flex items-center gap-1"><input type="radio" name="mode" value="IN_PERSON" checked={form.mode === 'IN_PERSON'} onChange={handleChange} />In person</label>
            </fieldset>

            {form.mode === 'IN_PERSON' && (
                <label className={label}>
                    Location
                    <input className={input} name="location" value={form.location} onChange={handleChange} required />
                </label>
            )}

            <fieldset className="flex gap-4">
                <legend className="mb-1">Your role</legend>
                <label className="flex items-center gap-1"><input type="radio" name="ownerRole" value="GM" checked={form.ownerRole === 'GM'} onChange={handleChange} />GM</label>
                <label className="flex items-center gap-1"><input type="radio" name="ownerRole" value="PLAYER" checked={form.ownerRole === 'PLAYER'} onChange={handleChange} />Player</label>
            </fieldset>

            {error && <p role="alert" className="text-red-700">{error}</p>}

            <div className="flex items-center justify-end gap-4">
                <Link to="/" className="text-violet-700">Cancel</Link>
                <button type="submit" disabled={isSubmitting} className="rounded-lg bg-violet-700 px-4 py-2 font-semibold text-white disabled:opacity-50">
                    {isSubmitting ? 'Creating...' : 'Create group'}
                </button>
            </div>
        </form>
    )
}

export default NewGroupPage