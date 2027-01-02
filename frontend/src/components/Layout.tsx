import { Link, NavLink, Outlet } from 'react-router'
import { useAuth } from '../hooks/useAuth.ts'

function Layout() {
    const linkClass = ({ isActive }: { isActive: boolean }) =>
        isActive ? 'font-semibold text-violet-700' : 'text-slate-600 hover:text-violet-700'
    const { token, username, logout } = useAuth()

    return (
        <div className="min-h-screen bg-slate-50 text-slate-900">
            <nav className="flex flex-wrap items-center gap-6 border-b border-slate-200 bg-white px-6 py-4">
                <Link to="/" className="text-xl font-bold">TTRPG Group Finder</Link>
                <NavLink to="/" end className={linkClass}>Groups</NavLink>
                <NavLink to="/lfg" className={linkClass}>Looking for group</NavLink>
                {token ? (
                    <div className="ml-auto flex items-center gap-4">
                        <span className="text-slate-600">{username}</span>
                        <button type="button" onClick={logout} className="rounded-lg border border-slate-300 px-3 py-1">Log out</button>
                    </div>
                ) : (
                    <NavLink to="/login" className={(state) => `ml-auto ${linkClass(state)}`}>Log in</NavLink>
                )}
            </nav>

            <main className="mx-auto max-w-6xl px-6 py-8">
                <Outlet />
            </main>
        </div>
    )
}

export default Layout