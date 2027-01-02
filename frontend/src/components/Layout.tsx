import { Link, NavLink, Outlet } from 'react-router'

function Layout() {
    const linkClass = ({ isActive }: { isActive: boolean }) =>
        isActive ? 'font-semibold text-violet-700' : 'text-slate-600 hover:text-violet-700'

    return (
        <div className="min-h-screen bg-slate-50 text-slate-900">
            <nav className="flex flex-wrap items-center gap-6 border-b border-slate-200 bg-white px-6 py-4">
                <Link to="/" className="text-xl font-bold">TTRPG Group Finder</Link>
                <NavLink to="/" end className={linkClass}>Groups</NavLink>
                <NavLink to="/lfg" className={linkClass}>Looking for group</NavLink>
                <NavLink to="/login" className={(state) => `ml-auto ${linkClass(state)}`}>Log in</NavLink>
            </nav>

            <main className="mx-auto max-w-6xl px-6 py-8">
                <Outlet />
            </main>
        </div>
    )
}

export default Layout