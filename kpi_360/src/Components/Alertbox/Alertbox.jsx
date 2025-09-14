import "./Alertbox.css";

const AlertBox = ({ title, message, onClose }) => {
  return (
    <div className="kpi-360-alertmodel-overlay">
      <div className="kpi-360-alertmodel-box">
        <div className="kpi-360-alertmodel-header">
          <span className="kpi-360-alertmodel-icon">!</span>
          <button className="kpi-360-alertmodel-close" onClick={onClose}>
            ×
          </button>
        </div>
        <div className="kpi-360-alertmodel-body">
          <h3 className="kpi-360-alertmodel-title">{title || "Alert Title"}</h3>
          <p className="kpi-360-alertmodel-message">{message || "Alert Message"}</p>
        </div>
        <div className="kpi-360-alertmodel-footer">
          <button
            className="kpi-360-alertmodel-btn kpi-360-alertmodel-btn-ok"
            onClick={onClose}
          >
            Okay
          </button>
        </div>
      </div>
    </div>
  );
};

export default AlertBox;
