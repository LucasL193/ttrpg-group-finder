import { useEffect, useState } from 'react'
import type { GameGroup, Page } from '../types/gameGroup.ts'
import { Link } from 'react-router'
import { useAuth } from '../hooks/useAuth.ts'

function GroupsPage() {
    const [groups, setGroups] = useState<GameGroup[]>([])
    const [isLoading, setIsLoading] = useState(true)
    const [error, setError] = useState<string | null>(null)
    const { token } = useAuth()

    useEffect(() => {
        let ignore = false

        const load = async () => {
            try {
                const res = await fetch('/api/game-groups')
                if (!res.ok) throw new Error(`HTTP ${res.status}`)
                const data: Page<GameGroup> = await res.json()
                if (!ignore) {
                    setGroups(data.content)
                    setError(null)
                }
            } catch {
                if (!ignore) setError('Could not load groups. Please try again.')
            } finally {
                if (!ignore) setIsLoading(false)
            }
        }

        load()
        return () => { ignore = true }
    }, [])

    if (isLoading) return <p>Loading groups...</p>
    if (error) return <p className="text-red-700">{error}</p>

    return (
        <>
            <h1 className="mb-6 text-3xl font-bold">Find a group</h1>
            {token && (
                <Link to="/groups/new" className="mb-6 inline-block rounded-lg bg-violet-700 px-4 py-2 font-semibold text-white">+ New group</Link>
            )}
            {groups.length === 0 && <p>No groups yet.</p>}
            <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
                {groups.map((group) => (
                    <Link to={`/groups/${group.uuid}`} key={group.uuid} className="rounded-xl border border-slate-200 bg-white p-5 hover:border-violet-400">
                        <p className="text-sm font-semibold text-violet-700">{group.gameSystemName}</p>
                        <h2 className="text-xl font-bold">{group.groupName}</h2>
                        <p className="text-slate-600">{group.day.join(', ')} {group.time?.slice(0, 5)} · {group.gameFrequency}</p>
                        <p className="text-slate-600">{group.mode === 'ONLINE' ? 'Online' : group.location}</p>
                        <p className="mt-3">{group.members.length}/{group.groupMemberLimit} members</p>
                    </Link>
                ))}
            </div>
        </>
    )
}

export default GroupsPage