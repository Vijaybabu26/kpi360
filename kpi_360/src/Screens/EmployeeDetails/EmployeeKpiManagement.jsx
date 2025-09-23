import axios from "axios";
import { BarElement, CategoryScale, Chart as ChartJS, Legend, LinearScale, Title, Tooltip } from "chart.js";
import { useEffect, useState } from "react";
import { Bar } from "react-chartjs-2";
import { baseUrl } from "../../Components/StringConstants/CommonScript";
import "./EmployeeKpiManagement.css";

ChartJS.register(CategoryScale, LinearScale, BarElement, Title, Tooltip, Legend);

const EmployeeKpiManagement = ({ empId, companyId, token, changedByEmpId, isAdmin, setAlert, setConfirmBox }) => {
  const [kpis, setKpis] = useState([]);
  const [chartData, setChartData] = useState(null);
  const [availableKpis, setAvailableKpis] = useState([]);
  const [loading, setLoading] = useState({
    kpis: false,
    charts: false,
    availableKpis: false,
    form: false,
  });
  const [errors, setErrors] = useState({
    kpis: null,
    charts: null,
    availableKpis: null,
    form: null,
  });
  const [showAssignForm, setShowAssignForm] = useState(false);
  const [showUpdateForm, setShowUpdateForm] = useState(false);
  const [assignFormData, setAssignFormData] = useState({
    kpiId: "",
    targetValue: "",
    periodStart: "",
    periodEnd: "",
  });
  const [updateFormData, setUpdateFormData] = useState({
    kpiId: "", // Changed from empKpiId to kpiId to match API
    targetValue: "",
    achievedValue: "",
    status: "",
  });
  const [currentPage, setCurrentPage] = useState(1);
  const [entriesPerPage, setEntriesPerPage] = useState(5);

  // Fetch available KPIs
  const fetchAvailableKpis = async () => {
    if (!companyId || !token) {
      setErrors((prev) => ({ ...prev, availableKpis: "Invalid company ID or session expired." }));
      return;
    }
    setLoading((prev) => ({ ...prev, availableKpis: true }));
    setErrors((prev) => ({ ...prev, availableKpis: null }));
    try {
      const response = await axios.get(`${baseUrl}kpi?companyId=${companyId}`, {
        headers: { Authorization: `Bearer ${token}` },
      });
      setAvailableKpis(response.data.kpis || []);
    } catch (err) {
      setErrors((prev) => ({
        ...prev,
        availableKpis: err.response?.data?.message || "Failed to load available KPIs.",
      }));
    } finally {
      setLoading((prev) => ({ ...prev, availableKpis: false }));
    }
  };

  // Fetch assigned KPIs
  const fetchKpis = async () => {
    if (!empId || !token) {
      setErrors((prev) => ({ ...prev, kpis: "Invalid employee ID or session expired." }));
      return;
    }
    setLoading((prev) => ({ ...prev, kpis: true }));
    setErrors((prev) => ({ ...prev, kpis: null }));
    try {
      const response = await axios.get(`${baseUrl}employee/${empId}/kpis`, {
        headers: { Authorization: `Bearer ${token}` },
      });
      setKpis(response.data.kpis || []);
    } catch (err) {
      setErrors((prev) => ({
        ...prev,
        kpis: err.response?.data?.message || "Failed to load KPIs.",
      }));
    } finally {
      setLoading((prev) => ({ ...prev, kpis: false }));
    }
  };

  // Fetch KPI chart data using the summary endpoint
  const fetchChartData = async () => {
    if (!empId || !token) {
      setErrors((prev) => ({ ...prev, charts: "Invalid employee ID or session expired." }));
      return;
    }
    setLoading((prev) => ({ ...prev, charts: true }));
    setErrors((prev) => ({ ...prev, charts: null }));
    try {
      const response = await axios.get(`${baseUrl}employee/${empId}/kpis/summary`, {
        headers: { Authorization: `Bearer ${token}` },
      });
      const data = response.data || {};
      const kpiData = Array.isArray(data) ? data : data.kpis || [];
      setChartData({
        labels: kpiData.map((kpi) => kpi.kpiName || "Unknown"),
        datasets: [
          {
            label: "Target Value",
            data: kpiData.map((kpi) => kpi.targetValue || 0),
            backgroundColor: "rgba(54, 162, 235, 0.5)",
          },
          {
            label: "Achieved Value",
            data: kpiData.map((kpi) => kpi.achievedValue || 0),
            backgroundColor: "rgba(255, 99, 132, 0.5)",
          },
        ],
      });
    } catch (err) {
      setErrors((prev) => ({
        ...prev,
        charts: err.response?.data?.message || "Failed to load chart data.",
      }));
    } finally {
      setLoading((prev) => ({ ...prev, charts: false }));
    }
  };

  // Assign new KPI
  const handleAssignKpi = async (e) => {
    e.preventDefault();
    if (!changedByEmpId || !token) {
      setAlert({ title: "Error", message: "User session expired. Please log in again." });
      return;
    }
    if (!isAdmin) {
      setAlert({ title: "Error", message: "Only admins can assign KPIs." });
      return;
    }

    const { kpiId, targetValue, periodStart, periodEnd } = assignFormData;
    if (!kpiId) {
      setErrors((prev) => ({ ...prev, form: "Please select a KPI." }));
      return;
    }
    if (!targetValue || isNaN(targetValue) || Number(targetValue) <= 0) {
      setErrors((prev) => ({ ...prev, form: "Target value must be a positive number." }));
      return;
    }
    if (!periodStart || !periodEnd) {
      setErrors((prev) => ({ ...prev, form: "Period start and end dates are required." }));
      return;
    }
    if (new Date(periodStart) > new Date(periodEnd)) {
      setErrors((prev) => ({ ...prev, form: "Start date cannot be after end date." }));
      return;
    }

    setLoading((prev) => ({ ...prev, form: true }));
    setErrors((prev) => ({ ...prev, form: null }));
    try {
      const response = await axios.post(
        `${baseUrl}employee/${empId}/kpis?changedByEmpId=${changedByEmpId}`,
        {
          kpiId: Number(kpiId),
          targetValue: Number(targetValue),
          periodStart,
          periodEnd,
        },
        {
          headers: { Authorization: `Bearer ${token}` },
        }
      );
      setAlert({ title: "Success", message: response.data.message || "KPI assigned successfully." });
      setShowAssignForm(false);
      setAssignFormData({ kpiId: "", targetValue: "", periodStart: "", periodEnd: "" });
      fetchKpis();
      fetchChartData();
    } catch (err) {
      const message = err.response?.status === 403
        ? "You are not authorized to assign KPIs."
        : err.response?.data?.message || "Failed to assign KPI.";
      setAlert({ title: "Error", message });
      setErrors((prev) => ({ ...prev, form: message }));
    } finally {
      setLoading((prev) => ({ ...prev, form: false }));
    }
  };

  // Update KPI
  const handleUpdateKpi = async (e) => {
    e.preventDefault();
    if (!changedByEmpId || !token) {
      setAlert({ title: "Error", message: "User session expired. Please log in again." });
      return;
    }
    if (!isAdmin) {
      setAlert({ title: "Error", message: "Only admins can update KPIs." });
      return;
    }

    const { kpiId, targetValue, achievedValue, status } = updateFormData;
    if (!kpiId) {
      setErrors((prev) => ({ ...prev, form: "Please select a KPI." }));
      return;
    }
    if (targetValue && (isNaN(targetValue) || Number(targetValue) <= 0)) {
      setErrors((prev) => ({ ...prev, form: "Target value must be a positive number." }));
      return;
    }
    if (achievedValue && (isNaN(achievedValue) || Number(achievedValue) < 0)) {
      setErrors((prev) => ({ ...prev, form: "Achieved value must be a non-negative number." }));
      return;
    }
    if (status && !["NOT_STARTED", "IN_PROGRESS", "COMPLETED"].includes(status)) {
      setErrors((prev) => ({ ...prev, form: "Invalid status." }));
      return;
    }

    setLoading((prev) => ({ ...prev, form: true }));
    setErrors((prev) => ({ ...prev, form: null }));
    try {
      const response = await axios.put(
        `${baseUrl}employee/${empId}/kpis/${kpiId}?changedByEmpId=${changedByEmpId}`, // Use kpiId
        {
          targetValue: targetValue ? Number(targetValue) : null,
          achievedValue: achievedValue ? Number(achievedValue) : null,
          status: status || null,
        },
        {
          headers: { Authorization: `Bearer ${token}` },
        }
      );
      setAlert({ title: "Success", message: response.data.message || "KPI updated successfully." });
      setShowUpdateForm(false);
      setUpdateFormData({ kpiId: "", targetValue: "", achievedValue: "", status: "" });
      fetchKpis();
      fetchChartData();
    } catch (err) {
      const message = err.response?.status === 403
        ? "You are not authorized to update KPIs."
        : err.response?.data?.message || "Failed to update KPI.";
      setAlert({ title: "Error", message });
      setErrors((prev) => ({ ...prev, form: message }));
    } finally {
      setLoading((prev) => ({ ...prev, form: false }));
    }
  };

  // Delete KPI
  const handleDeleteKpi = (kpiId) => {
    if (!changedByEmpId || !token) {
      setAlert({ title: "Error", message: "User session expired. Please log in again." });
      return;
    }
    if (!isAdmin) {
      setAlert({ title: "Error", message: "Only admins can delete KPIs." });
      return;
    }

    setConfirmBox({
      title: "Confirm Delete",
      message: "Are you sure you want to delete this KPI assignment?",
      onConfirm: async () => {
        try {
          const response = await axios.delete(
            `${baseUrl}employee/${empId}/kpis/${kpiId}?changedByEmpId=${changedByEmpId}`, // Use kpiId
            {
              headers: { Authorization: `Bearer ${token}` },
            }
          );
          setAlert({ title: "Success", message: response.data.message || "KPI deleted successfully." });
          fetchKpis();
          fetchChartData();
        } catch (err) {
          const message = err.response?.status === 403
            ? "You are not authorized to delete this KPI."
            : err.response?.data?.message || "Failed to delete KPI.";
          setAlert({ title: "Error", message });
        } finally {
          setConfirmBox(null);
        }
      },
      onCancel: () => setConfirmBox(null),
    });
  };

  // Recalculate KPI
  const handleRecalculateKpi = (kpiId) => {
    if (!token) {
      setAlert({ title: "Error", message: "User session expired. Please log in again." });
      return;
    }
    if (!isAdmin && !JSON.parse(sessionStorage.getItem("roles") || "[]").includes("MANAGER")) {
      setAlert({ title: "Error", message: "Only admins or managers can recalculate KPIs." });
      return;
    }

    setConfirmBox({
      title: "Confirm Recalculate",
      message: "Are you sure you want to recalculate this KPI's progress?",
      onConfirm: async () => {
        try {
          const response = await axios.post(
            `${baseUrl}employee/${empId}/kpis/${kpiId}/refresh`, // Use kpiId
            {},
            {
              headers: { Authorization: `Bearer ${token}` },
            }
          );
          setAlert({ title: "Success", message: response.data.message || "KPI recalculated successfully." });
          fetchKpis();
          fetchChartData();
        } catch (err) {
          const message = err.response?.status === 403
            ? "You are not authorized to recalculate this KPI."
            : err.response?.data?.message || "Failed to recalculate KPI.";
          setAlert({ title: "Error", message });
        } finally {
          setConfirmBox(null);
        }
      },
      onCancel: () => setConfirmBox(null),
    });
  };

  // Handle assign form changes
  const handleAssignFormChange = (e) => {
    const { name, value } = e.target;
    setAssignFormData((prev) => ({ ...prev, [name]: value }));
    setErrors((prev) => ({ ...prev, form: null }));
  };

  // Handle update form changes
  const handleUpdateFormChange = (e) => {
    const { name, value } = e.target;
    setUpdateFormData((prev) => ({ ...prev, [name]: value }));
    setErrors((prev) => ({ ...prev, form: null }));
  };

  // Pagination
  const indexOfLast = currentPage * entriesPerPage;
  const indexOfFirst = indexOfLast - entriesPerPage;
  const currentKpis = kpis.slice(indexOfFirst, indexOfLast);
  const totalPages = Math.ceil(kpis.length / entriesPerPage);

  // Map kpiId to kpiName
  const getKpiName = (kpiId) => {
    const kpi = availableKpis.find((k) => k.kpiId === Number(kpiId));
    return kpi ? kpi.kpiName : "N/A";
  };

  useEffect(() => {
    if (!companyId || !empId || !token) {
      setErrors((prev) => ({
        ...prev,
        kpis: "Missing required session data.",
        availableKpis: "Missing required session data.",
        charts: "Missing required session data.",
      }));
      return;
    }
    fetchAvailableKpis();
    fetchKpis();
    fetchChartData();
  }, [empId, companyId, token]);

  return (
    <div className="kpi-360-kpimanagement-section">
      <h2>KPI Management</h2>

      {/* KPI Chart */}
      <div className="kpi-360-kpimanagement-subsection">
        <h3>KPI Progress Chart</h3>
        {loading.charts ? (
          <p>Loading chart...</p>
        ) : errors.charts ? (
          <p className="kpi-360-kpimanagement-error">{errors.charts}</p>
        ) : chartData ? (
          <div className="kpi-360-kpimanagement-chart">
            <Bar
              data={chartData}
              options={{
                responsive: true,
                plugins: {
                  legend: { position: "top" },
                  title: { display: true, text: "KPI Progress" },
                },
                scales: {
                  y: { beginAtZero: true, title: { display: true, text: "Value" } },
                  x: { title: { display: true, text: "KPIs" } },
                },
              }}
            />
          </div>
        ) : (
          <p>No chart data available.</p>
        )}
      </div>

      {/* Assigned KPIs */}
      <div className="kpi-360-kpimanagement-subsection">
        <div className="kpi-360-kpimanagement-header">
          <h3>Assigned KPIs</h3>
          {isAdmin && (
            <button
              className="kpi-360-kpimanagement-action-btn"
              onClick={() => setShowAssignForm(true)}
              disabled={loading.form}
            >
              Assign KPI
            </button>
          )}
        </div>
        {loading.kpis ? (
          <p>Loading KPIs...</p>
        ) : errors.kpis ? (
          <p className="kpi-360-kpimanagement-error">{errors.kpis}</p>
        ) : kpis.length === 0 ? (
          <p>No KPIs assigned.</p>
        ) : (
          <>
            <table className="kpi-360-kpimanagement-table">
              <thead>
                <tr>
                  <th>KPI Name</th>
                  <th>Target Value</th>
                  <th>Achieved Value</th>
                  <th>Progress (%)</th>
                  <th>Status</th>
                  <th>Period Start</th>
                  <th>Period End</th>
                  {(isAdmin || JSON.parse(sessionStorage.getItem("roles") || "[]").includes("MANAGER")) && <th>Actions</th>}
                </tr>
              </thead>
              <tbody>
                {currentKpis.map((kpi) => (
                  <tr key={kpi.empKpiId}> {/* Use empKpiId for rendering table rows */}
                    <td>{getKpiName(kpi.kpiId)}</td>
                    <td>{kpi.targetValue.toFixed(2)}</td>
                    <td>{kpi.achievedValue != null ? kpi.achievedValue.toFixed(2) : "N/A"}</td>
                    <td>{kpi.progressPercent != null ? kpi.progressPercent.toFixed(1) : "N/A"}</td>
                    <td className={`kpi-360-kpimanagement-status ${kpi.status?.toLowerCase()}`}>
                      {kpi.status || "N/A"}
                    </td>
                    <td>{kpi.periodStart ? new Date(kpi.periodStart).toLocaleDateString("en-CA") : "N/A"}</td>
                    <td>{kpi.periodEnd ? new Date(kpi.periodEnd).toLocaleDateString("en-CA") : "N/A"}</td>
                    {(isAdmin || JSON.parse(sessionStorage.getItem("roles") || "[]").includes("MANAGER")) && (
                      <td>
                        {isAdmin && (
                          <>
                            <button
                              title="Edit KPI"
                              onClick={() => {
                                setUpdateFormData({
                                  kpiId: kpi.kpiId, // Use kpiId for API
                                  targetValue: kpi.targetValue || "",
                                  achievedValue: kpi.achievedValue || "",
                                  status: kpi.status || "",
                                });
                                setShowUpdateForm(true);
                              }}
                              className="kpi-360-kpimanagement-edit-btn"
                              disabled={loading.form}
                            >
                              ✏️
                            </button>
                            <button
                              title="Delete KPI"
                              onClick={() => handleDeleteKpi(kpi.kpiId)} // Use kpiId
                              className="kpi-360-kpimanagement-delete-btn"
                              disabled={loading.form}
                            >
                              🗑️
                            </button>
                          </>
                        )}
                        <button
                          title="Recalculate KPI"
                          onClick={() => handleRecalculateKpi(kpi.kpiId)} // Use kpiId
                          className="kpi-360-kpimanagement-recalculate-btn"
                          disabled={loading.form}
                        >
                          🔄
                        </button>
                      </td>
                    )}
                  </tr>
                ))}
              </tbody>
            </table>
            <div className="kpi-360-kpimanagement-footer">
              <div className="kpi-360-kpimanagement-entries-wrapper">
                <label>Show</label>
                <select
                  value={entriesPerPage}
                  onChange={(e) => {
                    setEntriesPerPage(Number(e.target.value));
                    setCurrentPage(1);
                  }}
                  className="kpi-360-kpimanagement-entries"
                >
                  <option value={5}>5</option>
                  <option value={10}>10</option>
                  <option value={20}>20</option>
                </select>
                <span>entries</span>
              </div>
              <div className="kpi-360-kpimanagement-pagination">
                {[...Array(totalPages)].map((_, i) => (
                  <button
                    key={i}
                    onClick={() => setCurrentPage(i + 1)}
                    className={`kpi-360-kpimanagement-page-btn ${currentPage === i + 1 ? "active" : ""}`}
                  >
                    {i + 1}
                  </button>
                ))}
              </div>
            </div>
          </>
        )}
      </div>

      {/* Assign KPI Form */}
      {showAssignForm && isAdmin && (
        <div className="kpi-360-kpimanagement-form-overlay">
          <div className="kpi-360-kpimanagement-form-box">
            <h2>Assign KPI</h2>
            {errors.form && <p className="kpi-360-kpimanagement-error">{errors.form}</p>}
            <form onSubmit={handleAssignKpi}>
              <div className="kpi-360-kpimanagement-field">
                <label>KPI</label>
                <select
                  name="kpiId"
                  value={assignFormData.kpiId}
                  onChange={handleAssignFormChange}
                  required
                  disabled={loading.form || loading.availableKpis}
                >
                  <option value="">Select KPI</option>
                  {availableKpis.map((kpi) => (
                    <option key={kpi.kpiId} value={kpi.kpiId}>
                      {kpi.kpiName}
                    </option>
                  ))}
                </select>
              </div>
              <div className="kpi-360-kpimanagement-field">
                <label>Target Value</label>
                <input
                  type="number"
                  name="targetValue"
                  value={assignFormData.targetValue}
                  onChange={handleAssignFormChange}
                  min="0"
                  step="0.01"
                  required
                  disabled={loading.form}
                />
              </div>
              <div className="kpi-360-kpimanagement-field">
                <label>Period Start</label>
                <input
                  type="date"
                  name="periodStart"
                  value={assignFormData.periodStart}
                  onChange={handleAssignFormChange}
                  required
                  disabled={loading.form}
                />
              </div>
              <div className="kpi-360-kpimanagement-field">
                <label>Period End</label>
                <input
                  type="date"
                  name="periodEnd"
                  value={assignFormData.periodEnd}
                  onChange={handleAssignFormChange}
                  required
                  disabled={loading.form}
                />
              </div>
              <div className="kpi-360-kpimanagement-actions">
                <button
                  type="button"
                  onClick={() => {
                    setShowAssignForm(false);
                    setAssignFormData({ kpiId: "", targetValue: "", periodStart: "", periodEnd: "" });
                    setErrors((prev) => ({ ...prev, form: null }));
                  }}
                  className="kpi-360-kpimanagement-cancel-btn"
                  disabled={loading.form}
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="kpi-360-kpimanagement-save-btn"
                  disabled={loading.form}
                >
                  {loading.form ? "Assigning..." : "Assign"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Update KPI Form */}
      {showUpdateForm && isAdmin && (
        <div className="kpi-360-kpimanagement-form-overlay">
          <div className="kpi-360-kpimanagement-form-box">
            <h2>Update KPI</h2>
            {errors.form && <p className="kpi-360-kpimanagement-error">{errors.form}</p>}
            <form onSubmit={handleUpdateKpi}>
              <div className="kpi-360-kpimanagement-field">
                <label>KPI</label>
                <select
                  name="kpiId" // Changed to kpiId
                  value={updateFormData.kpiId}
                  onChange={handleUpdateFormChange}
                  required
                  disabled={loading.form || loading.kpis}
                >
                  <option value="">Select KPI</option>
                  {kpis.map((kpi) => (
                    <option key={kpi.empKpiId} value={kpi.kpiId}> {/* Use kpiId for value */}
                      {getKpiName(kpi.kpiId)}
                    </option>
                  ))}
                </select>
              </div>
              <div className="kpi-360-kpimanagement-field">
                <label>Target Value</label>
                <input
                  type="number"
                  name="targetValue"
                  value={updateFormData.targetValue}
                  onChange={handleUpdateFormChange}
                  min="0"
                  step="0.01"
                  disabled={loading.form}
                />
              </div>
              <div className="kpi-360-kpimanagement-field">
                <label>Achieved Value</label>
                <input
                  type="number"
                  name="achievedValue"
                  value={updateFormData.achievedValue}
                  onChange={handleUpdateFormChange}
                  min="0"
                  step="0.01"
                  disabled={loading.form}
                />
              </div>
              <div className="kpi-360-kpimanagement-field">
                <label>Status</label>
                <select
                  name="status"
                  value={updateFormData.status}
                  onChange={handleUpdateFormChange}
                  disabled={loading.form}
                >
                  <option value="">Select Status</option>
                  <option value="NOT_STARTED">Not Started</option>
                  <option value="IN_PROGRESS">In Progress</option>
                  <option value="COMPLETED">Completed</option>
                </select>
              </div>
              <div className="kpi-360-kpimanagement-actions">
                <button
                  type="button"
                  onClick={() => {
                    setShowUpdateForm(false);
                    setUpdateFormData({ kpiId: "", targetValue: "", achievedValue: "", status: "" });
                    setErrors((prev) => ({ ...prev, form: null }));
                  }}
                  className="kpi-360-kpimanagement-cancel-btn"
                  disabled={loading.form}
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="kpi-360-kpimanagement-save-btn"
                  disabled={loading.form}
                >
                  {loading.form ? "Updating..." : "Update"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default EmployeeKpiManagement;