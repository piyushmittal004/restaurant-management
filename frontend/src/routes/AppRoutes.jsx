import { Navigate, Route, Routes } from "react-router-dom";
import { getSession } from "../api/client.js";
import AdminHomePage from "../pages/AdminHomePage.jsx";
import AttendanceDayPage from "../pages/AttendanceDayPage.jsx";
import AttendanceMonthPage from "../pages/AttendanceMonthPage.jsx";
import DutyRosterPage from "../pages/DutyRosterPage.jsx";
import LoginPage from "../pages/LoginPage.jsx";
import ManagerHomePage from "../pages/ManagerHomePage.jsx";
import RosterPage from "../pages/RosterPage.jsx";
import SalaryPage from "../pages/SalaryPage.jsx";
import StaffPage from "../pages/StaffPage.jsx";

function RequireAuth({ children, role }) {
  const session = getSession();
  if (!session) {
    return <Navigate to="/login" replace />;
  }
  if (role && session.role !== role) {
    return <Navigate to="/" replace />;
  }
  return children;
}

export default function AppRoutes() {
  return (
    <Routes>
      <Route
        path="/"
        element={
          <RequireAuth>
            <ManagerHomePage screen="order" />
          </RequireAuth>
        }
      />
      <Route
        path="/bills"
        element={
          <RequireAuth>
            <ManagerHomePage screen="bill" />
          </RequireAuth>
        }
      />
      <Route
        path="/expense-sheet"
        element={
          <RequireAuth>
            <ManagerHomePage screen="sheet" />
          </RequireAuth>
        }
      />
      <Route
        path="/staff"
        element={
          <RequireAuth>
            <StaffPage />
          </RequireAuth>
        }
      />
      <Route
        path="/attendance"
        element={
          <RequireAuth>
            <AttendanceDayPage />
          </RequireAuth>
        }
      />
      <Route
        path="/attendance/month"
        element={
          <RequireAuth>
            <AttendanceMonthPage />
          </RequireAuth>
        }
      />
      <Route
        path="/roster"
        element={
          <RequireAuth>
            <RosterPage />
          </RequireAuth>
        }
      />
      <Route
        path="/duty-roster"
        element={
          <RequireAuth>
            <DutyRosterPage />
          </RequireAuth>
        }
      />
      <Route
        path="/salary"
        element={
          <RequireAuth role="ADMIN">
            <SalaryPage />
          </RequireAuth>
        }
      />
      <Route path="/login" element={<LoginPage />} />
      <Route
        path="/prices"
        element={
          <RequireAuth role="ADMIN">
            <AdminHomePage screen="prices" />
          </RequireAuth>
        }
      />
      <Route
        path="/vendors"
        element={
          <RequireAuth role="ADMIN">
            <AdminHomePage screen="vendors" />
          </RequireAuth>
        }
      />
      <Route
        path="/sections"
        element={
          <RequireAuth role="ADMIN">
            <AdminHomePage screen="sections" />
          </RequireAuth>
        }
      />
      <Route
        path="/cutoffs"
        element={
          <RequireAuth role="ADMIN">
            <AdminHomePage screen="cutoffs" />
          </RequireAuth>
        }
      />
      <Route path="/admin" element={<Navigate to="/prices" replace />} />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
