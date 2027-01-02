import { Route, Routes } from 'react-router'
import Layout from './components/Layout.tsx'

function App() {
  return (
      <Routes>
        <Route element={<Layout />}>
          <Route index element={<h1 className="text-3xl font-bold">Find a group</h1>} />
          <Route path="lfg" element={<h1 className="text-3xl font-bold">Looking for group</h1>} />
          <Route path="login" element={<h1 className="text-3xl font-bold">Log in</h1>} />
          <Route path="*" element={<h1 className="text-3xl font-bold">Page not found</h1>} />
        </Route>
      </Routes>
  )
}

export default App