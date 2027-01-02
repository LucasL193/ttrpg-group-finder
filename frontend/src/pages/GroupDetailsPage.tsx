import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import type { GameGroup } from '../types/gameGroup.ts'

function GroupDetailsPage() {
    const { uuid } = useParams()
    const [group, setGroup] = useState<GameGroup | null>(null)
    const [error, setError] = useState<string | null>(null)

    useEffect(() => {
        let ignore = false

        const load = async () => {
            try {
                const res = await fetch(`/api/game-groups/${uuid}`)
                if (res.status === 404) {
                    if (!ignore) setError('Group not found.')
                    return
                }
                if (!res.ok) throw new Error(`HTTP ${res.status}`)
                const data: GameGroup = await res.json()
                if (!ignore) {
                    setGroup(data)
                    setError(null)
                }
            } catch {
                if (!ignore) setError('Could not load the group. Please try again.')
            }
        }

        load()
        return () => { ignore = true }
    }, [uuid])

    if (error) return <p className="text-red-700">{error}</p>
    if (!group) return <p>Loading group...</p>

    return (
        <div className="flex flex-col gap-6">
            <Link to="/" className="text-violet-700">← All groups</Link>

            <header>
                <p className="font-semibold text-violet-700">{group.gameSystemName}</p>
                <h1 className="text-3xl font-bold">{group.groupName}</h1>
                <p className="text-slate-600">
                    {group.day.join(', ')} {group.time?.slice(0, 5)} ({group.timezone}) · {group.gameFrequency} · {group.mode === 'ONLINE' ? 'Online' : group.location}
                </p>
            </header>

            {group.description && (
                <section className="rounded-xl border border-slate-200 bg-white p-6">
                    <h2 className="mb-2 text-lg font-bold">About</h2>
                    <p>{group.description}</p>
                </section>
            )}

            <section className="rounded-xl border border-slate-200 bg-white p-6">
                <h2 className="mb-3 text-lg font-bold">Members {group.members.length}/{group.groupMemberLimit}</h2>
                <ul className="flex flex-col gap-2">
                    {group.members.map((member) => (
                        <li key={member.userUuid} className="flex justify-between">
                            <span>{member.username}{member.userUuid === group.ownerUuid && ' · owner'}</span>
                            <span className="text-slate-600">{member.groupRole === 'GM' ? 'GM' : 'Player'}</span>
                        </li>
                    ))}
                </ul>
            </section>
        </div>
    )
}

export default GroupDetailsPage