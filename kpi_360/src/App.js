import { Route, BrowserRouter as Router, Routes } from "react-router-dom";
import MainLayout from "../src/Components/Layouts/MainLayout";
import PlainLayout from "../src/Components/Layouts/PlainLayout";
import "./App.css";
import CompanyProfile from "./Screens/CompanyProfile/CompanyProfile";
import DepartmentManagement from "./Screens/DepartmentManagement/DepartmentManagement";
import Home from "./Screens/Home/Home";
import Login from "./Screens/Login/Login";
import Register from "./Screens/Register/Register";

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
        </Route>
      </Routes>
    </Router>
  );
}

export default App;
