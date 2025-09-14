import {
    Bar,
    BarChart,
    CartesianGrid,
    Cell,
    Legend,
    Line,
    LineChart,
    Pie,
    PieChart,
    ResponsiveContainer,
    Tooltip,
    XAxis,
    YAxis,
} from "recharts";
import "./Home.css";

const Home = () => {
  // KPI summary data
  const kpis = [
    { label: "Employees", value: 268 },
    { label: "On Leave", value: 46 },
    { label: "Performance", value: "94%" },
    { label: "Revenue", value: "$3809.50" },
  ];

  // Pie chart data
  const pieData = [
    { name: "Present", value: 400 },
    { name: "On Leave", value: 100 },
    { name: "Absent", value: 50 },
  ];
  const COLORS = ["#6c63ff", "#f87171", "#facc15"];

  // Line chart data
  const lineData = [
    { day: "Mon", score: 65 },
    { day: "Tue", score: 72 },
    { day: "Wed", score: 80 },
    { day: "Thu", score: 78 },
    { day: "Fri", score: 90 },
  ];

  // Bar chart data
  const barData = [
    { dept: "HR", count: 15 },
    { dept: "Tech", count: 45 },
    { dept: "Sales", count: 30 },
    { dept: "Finance", count: 20 },
  ];

  return (
    <div className="kpi-360-admindashboard">
      {/* Title */}
      <h2 className="kpi-360-admindashboard-title">Admin Dashboard</h2>

      {/* KPI Cards */}
      <div className="kpi-360-admindashboard-kpis">
        {kpis.map((kpi, index) => (
          <div key={index} className="kpi-360-admindashboard-kpi-card">
            <span className="kpi-360-admindashboard-kpi-value">{kpi.value}</span>
            <span className="kpi-360-admindashboard-kpi-label">{kpi.label}</span>
          </div>
        ))}
      </div>

      {/* Charts Row */}
      <div className="kpi-360-admindashboard-charts-row">
        {/* Pie Chart */}
        <div className="kpi-360-admindashboard-chart">
          <h3 className="kpi-360-admindashboard-chart-title">Attendance</h3>
          <ResponsiveContainer width="100%" height={250}>
            <PieChart>
              <Pie
                data={pieData}
                cx="50%"
                cy="50%"
                outerRadius={90}
                dataKey="value"
                label
              >
                {pieData.map((entry, index) => (
                  <Cell key={index} fill={COLORS[index % COLORS.length]} />
                ))}
              </Pie>
              <Tooltip />
              <Legend />
            </PieChart>
          </ResponsiveContainer>
        </div>

        {/* Line Chart */}
        <div className="kpi-360-admindashboard-chart">
          <h3 className="kpi-360-admindashboard-chart-title">
            Performance Trend
          </h3>
          <ResponsiveContainer width="100%" height={250}>
            <LineChart data={lineData}>
              <CartesianGrid strokeDasharray="3 3" />
              <XAxis dataKey="day" />
              <YAxis />
              <Tooltip />
              <Line type="monotone" dataKey="score" stroke="#6c63ff" />
            </LineChart>
          </ResponsiveContainer>
        </div>
      </div>

      {/* Bar Chart */}
      <div className="kpi-360-admindashboard-chart-full">
        <h3 className="kpi-360-admindashboard-chart-title">
          Employees by Department
        </h3>
        <ResponsiveContainer width="100%" height={300}>
          <BarChart data={barData}>
            <CartesianGrid strokeDasharray="3 3" />
            <XAxis dataKey="dept" />
            <YAxis />
            <Tooltip />
            <Bar dataKey="count" fill="#6c63ff" />
          </BarChart>
        </ResponsiveContainer>
      </div>
    </div>
  );
};

export default Home;
