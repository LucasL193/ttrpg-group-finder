import { Route, Routes } from 'react-router'
import Layout from './components/Layout.tsx'
import GroupsPage from './pages/GroupsPage.tsx'
import LoginPage from './pages/LoginPage.tsx'
import GroupDetailsPage from './pages/GroupDetailsPage.tsx'
import NewGroupPage from './pages/NewGroupPage.tsx'

function App() {
  return (
      <Routes>
        <Route element={<Layout />}>
          <Route index element={<GroupsPage />} />
            <Route path="groups/:uuid" element={<GroupDetailsPage />} />
            <Route path="groups/new" element={<NewGroupPage />} />
          <Route path="lfg" element={<h1 className="text-3xl font-bold">Looking for group</h1>} />
          <Route path="login" element={<LoginPage />} />
          <Route path="*" element={<h1 className="text-3xl font-bold">Page not found</h1>} />
        </Route>
      </Routes>
  )
}

export default App