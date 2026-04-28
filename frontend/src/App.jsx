import { BrowserRouter, Outlet, Route, Routes, useLocation, useSearchParams } from 'react-router-dom'
import { useEffect, useState } from 'react'
import { AuthProvider } from './context/AuthContext'
import ProtectedRoute from './components/ProtectedRoute'
import Navbar from './components/Navbar/Navbar'
import SlideMenu from './components/SlideMenu/SlideMenu'
import UserCard from './components/UserCard/UserCard'
import HomePage from './pages/HomePage/HomePage'
import CarListPage from './pages/CarListPage/CarListPage'
import CarDetailPage from './pages/CarDetailPage/CarDetailPage'
import RegisterPage from './pages/RegisterPage/RegisterPage'
import UserDashboardPage from './pages/UserDashboardPage/UserDashboardPage'
import AdminPage from './pages/AdminPage/AdminPage'
import './AppShell.css'

function SiteShell() {
  const location = useLocation()
  const [searchParams, setSearchParams] = useSearchParams()
  const [isMenuOpen, setIsMenuOpen] = useState(false)
  const [isUserCardOpen, setIsUserCardOpen] = useState(false)
  const [adminLoginIntent, setAdminLoginIntent] = useState(false)

  useEffect(() => {
    setIsMenuOpen(false)
  }, [location.pathname])

  useEffect(() => {
    if (searchParams.get('openLogin') === '1' && !isUserCardOpen) {
      setAdminLoginIntent(false)
      setIsUserCardOpen(true)
      setIsMenuOpen(false)
      setSearchParams({}, { replace: true })
    }
  }, [isUserCardOpen, searchParams, setSearchParams])

  const openUserCard = (adminIntent = false) => {
    setAdminLoginIntent(adminIntent)
    setIsUserCardOpen(true)
    setIsMenuOpen(false)
  }

  return (
    <div className={isUserCardOpen ? 'app-shell app-shell--blurred' : 'app-shell'}>
      <div className="app-top-nav">
        <Navbar
          onMenuToggle={() => {
            setIsMenuOpen((prev) => !prev)
            setIsUserCardOpen(false)
          }}
          onUserToggle={() => {
            setAdminLoginIntent(false)
            setIsUserCardOpen((prev) => !prev)
            setIsMenuOpen(false)
          }}
        />

        <SlideMenu
          isOpen={isMenuOpen}
          onClose={() => setIsMenuOpen(false)}
          onOpenUserCard={openUserCard}
        />
      </div>

      <div className="app-route-content">
        <Outlet />
      </div>

      {isUserCardOpen && (
        <>
          <button
            type="button"
            aria-label="Stäng loginkort"
            className="app-user-overlay"
            onClick={() => setIsUserCardOpen(false)}
          />
          <div className="app-user-card-wrap">
            <UserCard
              adminIntent={adminLoginIntent}
              onClose={() => {
                setIsUserCardOpen(false)
                setAdminLoginIntent(false)
              }}
            />
          </div>
        </>
      )}
    </div>
  )
}

function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route element={<SiteShell />}>
            <Route path="/" element={<HomePage />} />
            <Route path="/bilar" element={<CarListPage />} />
            <Route path="/bil/:id" element={<CarDetailPage />} />
            <Route path="/skapa-konto" element={<RegisterPage />} />
            <Route
              path="/min-sida"
              element={
                <ProtectedRoute>
                  <UserDashboardPage />
                </ProtectedRoute>
              }
            />
            <Route
              path="/admin"
              element={
                <ProtectedRoute requireAdmin>
                  <AdminPage />
                </ProtectedRoute>
              }
            />
          </Route>
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  )
}

export default App
