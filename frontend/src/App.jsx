import React from 'react'
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom'
import Sidebar from './components/Sidebar'
import Header from './components/Header'
import Dashboard from './pages/Dashboard'
import PublicPage from './pages/public/PublicPage'
import AuthPage from './pages/auth/AuthPage'
import { AuthProvider } from './context/AuthContext'
import ProtectedRoute from './components/ProtectedRoute'

import PatientManagement from './pages/admin/PatientManagement'

// Layout component for Admin/Dashboard pages
const AdminLayout = ({ children }) => (
  <div className="app-container">
    <Sidebar />
    <main className="main-content">
      <Header />
      <div className="page-content">
        {children}
      </div>
    </main>
  </div>
);

function App() {
  return (
    <AuthProvider>
      <Router>
        <Routes>
          {/* Public Routes */}
          <Route path="/" element={<PublicPage />} />
          <Route path="/login" element={<AuthPage />} />
          
          {/* Admin/Dashboard Routes - Protected */}
          <Route path="/admin" element={<ProtectedRoute allowedRoles={['ADMIN', 'DOCTOR', 'PATIENT']}><AdminLayout><Dashboard /></AdminLayout></ProtectedRoute>} />
          <Route path="/admin/patients" element={<ProtectedRoute allowedRoles={['ADMIN', 'DOCTOR']}><AdminLayout><PatientManagement /></AdminLayout></ProtectedRoute>} />
          <Route path="/admin/appointments" element={<ProtectedRoute allowedRoles={['ADMIN', 'DOCTOR', 'PATIENT']}><AdminLayout><div className="glass-panel" style={{padding: '24px'}}><h2>Lịch hẹn</h2></div></AdminLayout></ProtectedRoute>} />
          <Route path="/admin/settings" element={<ProtectedRoute allowedRoles={['ADMIN']}><AdminLayout><div className="glass-panel" style={{padding: '24px'}}><h2>Cài đặt hệ thống</h2></div></AdminLayout></ProtectedRoute>} />
        </Routes>
      </Router>
    </AuthProvider>
  )
}

export default App
