import { Outlet } from "react-router-dom";
import Sidebar from "../../Components/Sidebar/Sidebar";
import "./MainLayout.css";

function MainLayout() {
  return (
    <div className="kpi-360-mainlayout">
      {/* Sidebar */}
      <aside className="kpi-360-mainlayout-sidebar">
        <Sidebar />
      </aside>

      {/* Main content */}
      <div className="kpi-360-mainlayout-content">
        <main className="kpi-360-mainlayout-page">
          <Outlet />
        </main>
      </div>
    </div>
  );
}

export default MainLayout;
