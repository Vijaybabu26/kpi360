import "./ConformationBox.css"; // Import CSS for styling

const ConformationBox = ({ title, message, onConfirm, onCancel }) => {
  return (
    <div className="kpi-360-confirmmodel-overlay">
      <div className="kpi-360-confirmmodel-box">
        <div className="kpi-360-confirmmodel-header">
          <span className="kpi-360-confirmmodel-icon">?</span>
          <button className="kpi-360-confirmmodel-close" onClick={onCancel}>
            ×
          </button>
        </div>
        <div className="kpi-360-confirmmodel-body">
          <h3 className="kpi-360-confirmmodel-title">{title || "Confirm Title"}</h3>
          <p className="kpi-360-confirmmodel-message">{message || "Confirm Message"}</p>
        </div>
        <div className="kpi-360-confirmmodel-footer">
          <button
            className="kpi-360-confirmmodel-btn kpi-360-confirmmodel-btn-ok"
            onClick={onConfirm}
          >
            Okay
          </button>
          <button
            className="kpi-360-confirmmodel-btn kpi-360-confirmmodel-btn-cancel"
            onClick={onCancel}
          >
            Cancel
          </button>
        </div>
      </div>
    </div>
  );
};

export default ConformationBox;
