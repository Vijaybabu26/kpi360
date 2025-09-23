import { Route, BrowserRouter as Router, Routes } from "react-router-dom";
import MainLayout from "../src/Components/Layouts/MainLayout";
import PlainLayout from "../src/Components/Layouts/PlainLayout";
import "./App.css";
import CompanyProfile from "./Screens/CompanyProfile/CompanyProfile";
import DepartmentManagement from "./Screens/DepartmentManagement/DepartmentManagement";
import EmployeeDetails from "./Screens/EmployeeDetails/EmployeeDetails";
import EmployeeList from "./Screens/EmployeeList/EmployeeList";
import Home from "./Screens/Home/Home";
import KpiManagement from "./Screens/KpiManagement/KpiManagement";
import LeaveTypeManagement from "./Screens/LeaveTypeManagement/LeaveTypeManagement";
import Login from "./Screens/Login/Login";
import PermissionsList from "./Screens/PermissionsList/PermissionsList";
import Register from "./Screens/Register/Register";
import RoleDetail from "./Screens/RoleDetails/RoleDetail";
import RolesList from "./Screens/RolesList/RolesList";
import SkillManagement from "./Screens/SkillManagement/SkillManagement";
import TrainingManagement from "./Screens/TrainingManagement/TrainingManagement";

function App() {
  return (
    <Router>
      <Routes>
        {/* Plain Layout Routes */}
        <Route element={<PlainLayout />}>
          <Route path="/" element={<Login />} />
          <Route path="/register" element={<Register />} />
        </Route>

        {/* Main Layout Routes */}
        <Route element={<MainLayout />}>
          <Route path="/home" element={<Home />} />
          <Route path="/company" element={<CompanyProfile />} />
          
          <Route path="/department" element={<DepartmentManagement />} />
          <Route path="/kpi" element={<KpiManagement />} />
          <Route path="/skills" element={<SkillManagement />} />
          <Route path="/training" element={<TrainingManagement />} />
          <Route path="/leavetype" element={<LeaveTypeManagement />} />

          <Route path="/employee" element={<EmployeeList />} />
          <Route path="/employee/:empId" element={<EmployeeDetails />} />
          {/* New Role & Permission Management Routes */}
          <Route path="/roles" element={<RolesList />} />
          <Route path="/roles/:roleId" element={<RoleDetail />} />
          <Route path="/permissions" element={<PermissionsList />} />

          
        </Route>
      </Routes>
    </Router>
  );
}

export default App;
