import {
  BarChart,
  Bell,
  Globe,
  Heart,
  Home,
  LogOut,
  MessageSquare,
  Moon,
  Search,
  Settings,
  Sun,
  Wallet,
} from "lucide-react";
import { useState } from "react";
import "./Sidebar.css";

const Sidebar = () => {
  const [darkMode, setDarkMode] = useState(false);

  const toggleDarkMode = () => setDarkMode(!darkMode);

  const menuItems = [
    { icon: <Home size={20} />, label: "Dashboard" },
    { icon: <BarChart size={20} />, label: "Revenue" },
    { icon: <Bell size={20} />, label: "Notifications" },
    { icon: <Globe size={20} />, label: "Analytics" },
    { icon: <Heart size={20} />, label: "Likes" },
    { icon: <Wallet size={20} />, label: "Wallets" },
    { icon: <MessageSquare size={20} />, label: "Messages" },
  ];

  return (
    <div className={`kpi-360-sidebar collapsed ${darkMode ? "dark" : ""}`}>
      {/* Header */}
      <div className="kpi-360-sidebar-header">
        <div className="kpi-360-sidebar-logo">CL</div>
        <div className="kpi-360-sidebar-texts">
          <span className="kpi-360-sidebar-title">Codinglab</span>
          <span className="kpi-360-sidebar-subtitle">Web developer</span>
        </div>
      </div>

      {/* Search */}
      <div className="kpi-360-sidebar-search">
        <Search size={18} />
        <input type="text" placeholder="Search..." />
      </div>

      {/* Menu */}
      <ul className="kpi-360-sidebar-menu">
        {menuItems.map((item, index) => (
          <li key={index} className="kpi-360-sidebar-item">
            {item.icon}
            <span>{item.label}</span>
          </li>
        ))}
      </ul>

      {/* Footer */}
      <div className="kpi-360-sidebar-footer">
        <div className="kpi-360-sidebar-item logout">
          <LogOut size={20} />
          <span>Logout</span>
        </div>

        <div
          className="kpi-360-sidebar-item darkmode-toggle"
          onClick={toggleDarkMode}
        >
          {darkMode ? <Sun size={20} /> : <Moon size={20} />}
          <span>{darkMode ? "Light Mode" : "Dark Mode"}</span>
          <label className="switch">
            <input type="checkbox" checked={darkMode} readOnly />
            <span className="slider"></span>
          </label>
        </div>

        <div className="kpi-360-sidebar-item settings">
          <Settings size={20} />
          <span>Settings</span>
        </div>
      </div>
    </div>
  );
};

export default Sidebar;
