import "./Home.css";

const Home = () => {
  return (
    <div className="kpi-360-adminhome">
      {/* Top Navbar */}
      <header className="kpi-360-adminhome-header">
        <div className="kpi-360-adminhome-header-left">
          <span>Mega Menu</span>
          <span>Settings</span>
          <span>Projects</span>
        </div>
        <div className="kpi-360-adminhome-header-right">
          <span className="lang">DE</span>
          <img
            src="https://via.placeholder.com/32"
            alt="profile"
            className="profile"
          />
          <span>Alina Mclourd</span>
        </div>
      </header>

      {/* Dashboard Heading */}
      <section className="kpi-360-adminhome-dashboard">
        <h2>Analytics Dashboard</h2>
        <p>This is an example dashboard created using build-in elements and components.</p>
        <div className="buttons">
          <button className="active">Variation 1</button>
          <button>Variation 2</button>
        </div>
      </section>

      {/* Portfolio Performance */}
      <section className="kpi-360-adminhome-portfolio">
        <h3>Portfolio Performance</h3>
        <div className="cards">
          <div className="card">
            <h4>Cash Deposits</h4>
            <p className="value">1,7M</p>
            <p className="negative">↓ 54.1% less earnings</p>
          </div>
          <div className="card">
            <h4>Invested Dividends</h4>
            <p className="value">9M</p>
            <p className="positive-blue">↑ 14.1% growth rate</p>
          </div>
          <div className="card">
            <h4>Capital Gains</h4>
            <p className="value">$563</p>
            <p className="positive">↑ 7.35% increased</p>
          </div>
        </div>
        <button className="report-btn">View Complete Report</button>
      </section>

      {/* Bottom Grid */}
      <div className="kpi-360-adminhome-bottom">
        {/* Technical Support */}
        <section className="kpi-360-adminhome-support">
          <h4>Technical Support</h4>
          <p className="percentage">78%</p>
          <p className="small">New accounts since 2018</p>
          <div className="progress">
            <div className="progress-bar"></div>
          </div>
          <p className="growth">YoY Growth: 100%</p>
          <p className="orders">$1896</p>
        </section>

        {/* Timeline */}
        <section className="kpi-360-adminhome-timeline">
          <h4>Timeline Example</h4>
          <ul>
            <li>
              <span className="time">10:30 PM</span> – <b>ALL HANDS MEETING</b>
              <p>Today at 12:00 PM</p>
            </li>
            <li>
              <span className="time">12:25 PM</span> – <b>Another Meeting</b>
              <p>Today at 12:00 PM</p>
            </li>
            <li>
              <span className="time">15:00 PM</span> – <b>Build the Production Release</b>
              <p>Detailed discussion...</p>
            </li>
            <li>
              <span className="time">15:00 PM</span> – <b className="highlight">Something Important</b>
              <p>Details...</p>
            </li>
          </ul>
          <button className="messages-btn">View All Messages</button>
        </section>
      </div>
    </div>
  );
};

export default Home;
