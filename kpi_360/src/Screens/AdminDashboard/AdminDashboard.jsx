import {
    Bar,
    BarChart,
    CartesianGrid,
    Cell,
    Legend,
    Pie,
    PieChart,
    ResponsiveContainer,
    Tooltip,
    XAxis,
    YAxis
} from "recharts";
import "./AdminDashboard.css";

const AdminDashboard = () => {
  // KPI data
  const kpis = [
    { label: "Orders", value: "85,246", icon: "🛒" },
    { label: "Income", value: "$96,147", icon: "💰" },
    { label: "Notifications", value: "846", icon: "🔔" },
    { label: "Payment", value: "$84,472", icon: "💳" },
  ];

  // Sales and views data
  const salesData = [
    { month: "Jan", sales: 18, views: 15 },
    { month: "Feb", sales: 5, views: 7 },
    { month: "Mar", sales: 60, views: 45 },
    { month: "Apr", sales: 10, views: 12 },
    { month: "May", sales: 25, views: 20 },
    { month: "Jun", sales: 20, views: 15 },
    { month: "Jul", sales: 35, views: 50 },
    { month: "Aug", sales: 15, views: 10 },
    { month: "Sep", sales: 30, views: 25 },
  ];

  // Pie data for active users
  const pieData = [
    { name: "Active Users", value: 42500 },
    { name: "Others", value: 97500 - 42500 },
  ];
  const COLORS = ["#6c63ff", "#e5e7eb"];

  return (
    <div className="kpi-360-dashboard">
      {/* Top KPI Section */}
      <div className="kpi-360-dashboard-kpi-cards">
        {kpis.map((kpi, index) => (
          <div key={index} className="kpi-360-dashboard-card">
            <div className="kpi-360-dashboard-icon">{kpi.icon}</div>
            <h3 className="kpi-360-dashboard-value">{kpi.value}</h3>
            <p className="kpi-360-dashboard-label">{kpi.label}</p>
          </div>
        ))}
      </div>

      {/* Sales & Views Chart */}
      <div className="kpi-360-dashboard-chart-box">
        <h3 className="kpi-360-dashboard-chart-title">Sales & Views</h3>
        <ResponsiveContainer width="100%" height={300}>
          <BarChart data={salesData}>
            <CartesianGrid strokeDasharray="3 3" />
            <XAxis dataKey="month" />
            <YAxis />
            <Tooltip />
            <Legend />
            <Bar dataKey="sales" fill="#4f46e5" />
            <Bar dataKey="views" fill="#9333ea" />
          </BarChart>
        </ResponsiveContainer>
      </div>

      {/* Users Section */}
      <div className="kpi-360-dashboard-two-column">
        {/* Total Users */}
        <div className="kpi-360-dashboard-card">
          <h3 className="kpi-360-dashboard-small-title">Total Users</h3>
          <p className="kpi-360-dashboard-value">97.4K</p>
          <p className="kpi-360-dashboard-subtext">
            <span className="text-green">+12.5%</span> from last month
          </p>
        </div>

        {/* Active Users Pie */}
        <div className="kpi-360-dashboard-card">
          <h3 className="kpi-360-dashboard-small-title">Active Users</h3>
          <ResponsiveContainer width="100%" height={150}>
            <PieChart>
              <Pie
                data={pieData}
                cx="50%"
                cy="50%"
                innerRadius={50}
                outerRadius={70}
                dataKey="value"
              >
                {pieData.map((entry, index) => (
                  <Cell key={`cell-${index}`} fill={COLORS[index]} />
                ))}
              </Pie>
              <Legend />
            </PieChart>
          </ResponsiveContainer>
          <p className="kpi-360-dashboard-subtext">24K users increased</p>
        </div>
      </div>

      {/* Sales This Year */}
      <div className="kpi-360-dashboard-card">
        <h3 className="kpi-360-dashboard-small-title">Sales This Year</h3>
        <h3 className="kpi-360-dashboard-value">$65,129</h3>
        <p className="kpi-360-dashboard-subtext text-green">
          +8.6% vs last year
        </p>
        <div className="kpi-360-dashboard-progress">
          <div className="kpi-360-dashboard-progress-bar" style={{ width: "78%" }} />
        </div>
        <p className="kpi-360-dashboard-subtext">285 left to goal</p>
      </div>
    </div>
  );
};

export default AdminDashboard;
