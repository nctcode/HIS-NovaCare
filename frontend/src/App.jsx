import React from 'react'
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom'
import Sidebar from './components/layout/Sidebar'
import Header from './components/layout/Header'
import Dashboard from './pages/Dashboard'
import PublicPage from './pages/public/PublicPage'
import Login from './pages/auth/Login'
import Register from './pages/auth/Register'
import { AuthProvider } from './context/AuthContext'
import ProtectedRoute from './components/ProtectedRoute'
import { ROLES } from './utils/roles'
import AdminDashboard from './pages/admin/dashboard/AdminDashboard'
import DoctorDashboard from './pages/doctor/dashboard/DoctorDashboard'
import PatientDashboard from './pages/shared/PatientDashboard'

import PatientManagement from './pages/admin/PatientManagement'
import StaffManagement from './pages/admin/StaffManagement'

import DepartmentManagement from './pages/admin/master/DepartmentManagement'
import RoomManagement from './pages/admin/master/RoomManagement'
import SpecialtyManagement from './pages/admin/master/SpecialtyManagement'
import Icd10Management from './pages/admin/master/Icd10Management'
import ServiceManagement from './pages/admin/master/ServiceManagement'

import DoctorScheduleView from './pages/doctor/schedule/DoctorScheduleView'
import ScheduleManagement from './pages/admin/schedule/ScheduleManagement'
import LeaveManagement from './pages/admin/schedule/LeaveManagement'

import PatientAppointments from './pages/patient/appointments/PatientAppointments'
import ReceptionistAppointments from './pages/receptionist/appointments/ReceptionistAppointments'
import DoctorAppointments from './pages/doctor/appointments/DoctorAppointments'

import ReceptionistQueue from './pages/receptionist/appointments/ReceptionistQueue'
import DoctorQueue from './pages/doctor/appointments/DoctorQueue'
import QueueDisplay from './pages/public/queue/QueueDisplay'
import DoctorPatients from './pages/doctor/emr/DoctorPatients'
import DoctorExamination from './pages/doctor/emr/DoctorExamination'
import PatientPrescriptions from './pages/patient/prescriptions/PatientPrescriptions'
import DoctorPrescriptions from './pages/doctor/prescriptions/DoctorPrescriptions'
import PharmacistDashboard from './pages/pharmacist/dashboard/PharmacistDashboard'
import PharmacyInventory from './pages/pharmacist/inventory/PharmacyInventory'
import AccountantDashboard from './pages/accountant/AccountantDashboard'
import InvoiceDetail from './pages/accountant/InvoiceDetail'
import DepositManagement from './pages/accountant/DepositManagement'
import PatientBilling from './pages/patient/billing/PatientBilling'
import NotificationsPage from './pages/shared/NotificationsPage'
import LabTechnicianDashboard from './pages/lab/LabTechnicianDashboard'
import PatientLabResults from './pages/patient/lab/PatientLabResults'
import RadiologyTechnicianDashboard from './pages/radiology/RadiologyTechnicianDashboard'
import RadiologistDashboard from './pages/radiology/RadiologistDashboard'
import PatientRisResults from './pages/patient/ris/PatientRisResults'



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
  const allRolesList = Object.values(ROLES);

  return (
    <AuthProvider>
      <Router>
        <Routes>
          {/* Public Routes */}
          <Route path="/" element={<PublicPage />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          
          {/* Dashboard Entry Redirect Route */}
          <Route 
            path="/admin" 
            element={
              <ProtectedRoute allowedRoles={allRolesList}>
                <AdminLayout><Dashboard /></AdminLayout>
              </ProtectedRoute>
            } 
          />

          {/* Role-Specific Dashboards */}
          <Route 
            path="/admin/dashboard" 
            element={
              <ProtectedRoute allowedRoles={[ROLES.ADMIN]}>
                <AdminLayout><AdminDashboard /></AdminLayout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/doctor/dashboard" 
            element={
              <ProtectedRoute allowedRoles={[ROLES.DOCTOR]}>
                <AdminLayout><DoctorDashboard /></AdminLayout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/patient/dashboard" 
            element={
              <ProtectedRoute allowedRoles={[ROLES.PATIENT]}>
                <AdminLayout><PatientDashboard /></AdminLayout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/nurse/dashboard" 
            element={
              <ProtectedRoute allowedRoles={[ROLES.NURSE]}>
                <AdminLayout><PatientDashboard /></AdminLayout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/receptionist/dashboard" 
            element={
              <ProtectedRoute allowedRoles={[ROLES.RECEPTIONIST]}>
                <AdminLayout><PatientDashboard /></AdminLayout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/pharmacist/dashboard" 
            element={
              <ProtectedRoute allowedRoles={[ROLES.PHARMACIST, ROLES.ADMIN]}>
                <AdminLayout><PharmacistDashboard /></AdminLayout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/accountant/dashboard" 
            element={
              <ProtectedRoute allowedRoles={[ROLES.ACCOUNTANT, ROLES.ADMIN]}>
                <AdminLayout><AccountantDashboard /></AdminLayout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/accountant/invoice/:id" 
            element={
              <ProtectedRoute allowedRoles={[ROLES.ACCOUNTANT, ROLES.ADMIN]}>
                <AdminLayout><InvoiceDetail /></AdminLayout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/accountant/deposits" 
            element={
              <ProtectedRoute allowedRoles={[ROLES.ACCOUNTANT, ROLES.ADMIN]}>
                <AdminLayout><DepositManagement /></AdminLayout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/patient/billing" 
            element={
              <ProtectedRoute allowedRoles={[ROLES.PATIENT]}>
                <AdminLayout><PatientBilling /></AdminLayout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/notifications" 
            element={
              <ProtectedRoute allowedRoles={allRolesList}>
                <AdminLayout><NotificationsPage /></AdminLayout>
              </ProtectedRoute>
            } 
          />
           <Route 
            path="/lab-tech/dashboard" 
            element={
              <ProtectedRoute allowedRoles={[ROLES.LAB_TECH, ROLES.ADMIN]}>
                <AdminLayout><LabTechnicianDashboard /></AdminLayout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/lab/dashboard" 
            element={
              <ProtectedRoute allowedRoles={[ROLES.LAB_TECH, ROLES.ADMIN]}>
                <AdminLayout><LabTechnicianDashboard /></AdminLayout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/patient/lab-results" 
            element={
              <ProtectedRoute allowedRoles={[ROLES.PATIENT]}>
                <AdminLayout><PatientLabResults /></AdminLayout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/radiology/dashboard" 
            element={
              <ProtectedRoute allowedRoles={[ROLES.RADIOLOGY_TECH, ROLES.ADMIN]}>
                <AdminLayout><RadiologyTechnicianDashboard /></AdminLayout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/radiology/read" 
            element={
              <ProtectedRoute allowedRoles={[ROLES.RADIOLOGIST, ROLES.ADMIN]}>
                <AdminLayout><RadiologistDashboard /></AdminLayout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/patient/ris-results" 
            element={
              <ProtectedRoute allowedRoles={[ROLES.PATIENT]}>
                <AdminLayout><PatientRisResults /></AdminLayout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/admin/patients" 
            element={
              <ProtectedRoute allowedRoles={[ROLES.ADMIN, ROLES.DOCTOR, ROLES.NURSE, ROLES.RECEPTIONIST]}>
                <AdminLayout><PatientManagement /></AdminLayout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/admin/appointments" 
            element={
              <ProtectedRoute allowedRoles={[ROLES.ADMIN, ROLES.NURSE]}>
                <AdminLayout><ReceptionistAppointments /></AdminLayout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/patient/appointments" 
            element={
              <ProtectedRoute allowedRoles={[ROLES.PATIENT]}>
                <AdminLayout><PatientAppointments /></AdminLayout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/receptionist/appointments" 
            element={
              <ProtectedRoute allowedRoles={[ROLES.RECEPTIONIST, ROLES.ADMIN]}>
                <AdminLayout><ReceptionistAppointments /></AdminLayout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/doctor/appointments" 
            element={
              <ProtectedRoute allowedRoles={[ROLES.DOCTOR, ROLES.ADMIN]}>
                <AdminLayout><DoctorAppointments /></AdminLayout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/receptionist/queue" 
            element={
              <ProtectedRoute allowedRoles={[ROLES.RECEPTIONIST, ROLES.ADMIN]}>
                <AdminLayout><ReceptionistQueue /></AdminLayout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/doctor/queue" 
            element={
              <ProtectedRoute allowedRoles={[ROLES.DOCTOR, ROLES.ADMIN]}>
                <AdminLayout><DoctorQueue /></AdminLayout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/doctor/patients" 
            element={
              <ProtectedRoute allowedRoles={[ROLES.DOCTOR, ROLES.ADMIN]}>
                <AdminLayout><DoctorPatients /></AdminLayout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/doctor/examination" 
            element={
              <ProtectedRoute allowedRoles={[ROLES.DOCTOR, ROLES.ADMIN]}>
                <AdminLayout><DoctorExamination /></AdminLayout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/doctor/examination/:encounterId" 
            element={
              <ProtectedRoute allowedRoles={[ROLES.DOCTOR, ROLES.ADMIN]}>
                <AdminLayout><DoctorExamination /></AdminLayout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/doctor/prescriptions" 
            element={
              <ProtectedRoute allowedRoles={[ROLES.DOCTOR, ROLES.ADMIN]}>
                <AdminLayout><DoctorPrescriptions /></AdminLayout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/patient/prescriptions" 
            element={
              <ProtectedRoute allowedRoles={[ROLES.PATIENT]}>
                <AdminLayout><PatientPrescriptions /></AdminLayout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/queue/display/:doctorId" 
            element={<QueueDisplay />} 
          />
          <Route 
            path="/pharmacist/inventory" 
            element={
              <ProtectedRoute allowedRoles={[ROLES.PHARMACIST, ROLES.ADMIN]}>
                <AdminLayout><PharmacyInventory /></AdminLayout>
              </ProtectedRoute>
            } 
          />


          <Route 
            path="/admin/settings" 
            element={
              <ProtectedRoute allowedRoles={[ROLES.ADMIN]}>
                <AdminLayout><StaffManagement /></AdminLayout>
              </ProtectedRoute>
            } 
          />
          
          {/* Master Data Routes - Protected (Admin only) */}
          <Route path="/admin/master/departments" element={<ProtectedRoute allowedRoles={[ROLES.ADMIN]}><AdminLayout><DepartmentManagement /></AdminLayout></ProtectedRoute>} />
          <Route path="/admin/master/rooms" element={<ProtectedRoute allowedRoles={[ROLES.ADMIN]}><AdminLayout><RoomManagement /></AdminLayout></ProtectedRoute>} />
          <Route path="/admin/master/specialties" element={<ProtectedRoute allowedRoles={[ROLES.ADMIN]}><AdminLayout><SpecialtyManagement /></AdminLayout></ProtectedRoute>} />
          <Route path="/admin/master/icd10" element={<ProtectedRoute allowedRoles={[ROLES.ADMIN]}><AdminLayout><Icd10Management /></AdminLayout></ProtectedRoute>} />
          <Route path="/admin/master/services" element={<ProtectedRoute allowedRoles={[ROLES.ADMIN]}><AdminLayout><ServiceManagement /></AdminLayout></ProtectedRoute>} />

          {/* Schedule Service Routes */}
          <Route path="/doctor/schedule" element={<ProtectedRoute allowedRoles={[ROLES.ADMIN, ROLES.DOCTOR, ROLES.NURSE]}><AdminLayout><DoctorScheduleView /></AdminLayout></ProtectedRoute>} />
          <Route path="/admin/schedule" element={<ProtectedRoute allowedRoles={[ROLES.ADMIN]}><AdminLayout><ScheduleManagement /></AdminLayout></ProtectedRoute>} />
          <Route path="/admin/leaves" element={<ProtectedRoute allowedRoles={[ROLES.ADMIN]}><AdminLayout><LeaveManagement /></AdminLayout></ProtectedRoute>} />
        </Routes>
      </Router>
    </AuthProvider>
  )
}

export default App
