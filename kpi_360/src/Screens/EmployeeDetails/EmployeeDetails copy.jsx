
import axios from "axios";
// import jwtDecode from "jwt-decode";
import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import AlertBox from "../../Components/Alertbox/Alertbox";
import ConfirmationBox from "../../Components/Confirmationbox/ConformationBox";
import { baseUrl } from "../../Components/StringConstants/CommonScript";
import "./EmployeeDetails.css";
import { handleEdit } from "./employeeUtils";

const EmployeeDetails = () => {
  const { empId } = useParams();
  const navigate = useNavigate();
  const [employee, setEmployee] = useState(null);
  const [departments, setDepartments] = useState([]);
  const [trainings, setTrainings] = useState([]);
  const [kpis, setKpis] = useState([]);
  const [leaveBalances, setLeaveBalances] = useState([]);
  const [leaveRequests, setLeaveRequests] = useState([]);
  const [loading, setLoading] = useState({ profile: true, trainings: false, kpis: false, leaveBalances: false, leaveRequests: false });
  const [error, setError] = useState(null);
  const [alert, setAlert] = useState(null);
  const [confirmBox, setConfirmBox] = useState(null);
  const [showForm, setShowForm] = useState(false);
  const [formMode, setFormMode] = useState("edit");
  const [formData, setFormData] = useState({
    empName: "",
    empdesignation: "",
    empemail: "",
    empphone: "",
    empdepartmentId: "",
    empType: "FULL_TIME",
    empprofilePhotoFile: null,
    empisActive: true,
  });
  const [editEmpId, setEditEmpId] = useState(null);
  const [currentPhoto, setCurrentPhoto] = useState(null);
  const [photoPreview, setPhotoPreview] = useState(null);
  const [activeTab, setActiveTab] = useState("profile");
  const [kpiFilters, setKpiFilters] = useState({ startDate: "", endDate: "" });
  const [leaveBalanceYear, setLeaveBalanceYear] = useState(new Date().getFullYear());
  const [leaveRequestFilters, setLeaveRequestFilters] = useState({ startDate: "", endDate: "" });

  const companyId = sessionStorage.getItem("companyId");
  const token = sessionStorage.getItem("accessToken");
  const changedByEmpId = sessionStorage.getItem("empId");
  const isAdmin = token;

  // Fetch employee details
  const fetchEmployee = async () => {
    if (!empId || !token) {
      setError("Invalid employee ID or session expired.");
      setLoading((prev) => ({ ...prev, profile: false }));
      return;
    }

    setLoading((prev) => ({ ...prev, profile: true }));
    setError(null);

    try {
      const response = await axios.get(`${baseUrl}employee/${empId}`, {
        headers: { Authorization: `Bearer ${token}` },
      });

      if (response.data.status === "error") {
        setError(response.data.message);
      } else {
        setEmployee(response.data);
        setFormData({
          empName: response.data.empName,
          empdesignation: response.data.empdesignation,
          empemail: response.data.empemail,
          empphone: response.data.empphone,
          empdepartmentId: response.data.empdepartmentId || "",
          empType: response.data.empType,
          empisActive: response.data.empisActive,
          empprofilePhotoFile: null,
        });
        setCurrentPhoto(response.data.empprofilePhoto ? `${baseUrl}${response.data.empprofilePhoto}` : null);
      }
    } catch (err) {
      setError(err.response?.data?.message || "Failed to load employee details.");
    } finally {
      setLoading((prev) => ({ ...prev, profile: false }));
    }
  };

  // Fetch departments
  const fetchDepartments = async () => {
    if (!companyId || !token) return;
    try {
      const response = await axios.get(`${baseUrl}department?companyId=${companyId}`, {
        headers: { Authorization: `Bearer ${token}` },
      });
      setDepartments(response.data.departments || []);
    } catch (err) {
      console.error("Failed to load departments:", err);
    }
  };

  // Fetch trainings
  const fetchTrainings = async () => {
    setLoading((prev) => ({ ...prev, trainings: true }));
    try {
      const response = await axios.get(`${baseUrl}employee/${empId}/trainings`, {
        headers: { Authorization: `Bearer ${token}` },
      });
      if (response.data.status === "error") {
        setError(response.data.message);
      } else {
        setTrainings(response.data.trainings || []);
      }
    } catch (err) {
      setError(err.response?.data?.message || "Failed to load trainings.");
    } finally {
      setLoading((prev) => ({ ...prev, trainings: false }));
    }
  };

  // Fetch KPIs
  const fetchKpis = async () => {
    setLoading((prev) => ({ ...prev, kpis: true }));
    try {
      const params = {};
      if (kpiFilters.startDate) params.startDate = kpiFilters.startDate;
      if (kpiFilters.endDate) params.endDate = kpiFilters.endDate;
      const response = await axios.get(`${baseUrl}employee/${empId}/kpis`, {
        headers: { Authorization: `Bearer ${token}` },
        params,
      });
      if (response.data.status === "error") {
        setError(response.data.message);
      } else {
        setKpis(response.data.kpis || []);
      }
    } catch (err) {
      setError(err.response?.data?.message || "Failed to load KPIs.");
    } finally {
      setLoading((prev) => ({ ...prev, kpis: false }));
    }
  };

  // Fetch leave balances
  const fetchLeaveBalances = async () => {
    setLoading((prev) => ({ ...prev, leaveBalances: true }));
    try {
      const response = await axios.get(`${baseUrl}employee/${empId}/leave-balances`, {
        headers: { Authorization: `Bearer ${token}` },
        params: { year: leaveBalanceYear },
      });
      if (response.data.status === "error") {
        setError(response.data.message);
      } else {
        setLeaveBalances(response.data.leaveBalances || []);
      }
    } catch (err) {
      setError(err.response?.data?.message || "Failed to load leave balances.");
    } finally {
      setLoading((prev) => ({ ...prev, leaveBalances: false }));
    }
  };

  // Fetch leave requests
  const fetchLeaveRequests = async () => {
    setLoading((prev) => ({ ...prev, leaveRequests: true }));
    try {
      const params = {};
      if (leaveRequestFilters.startDate) params.startDate = leaveRequestFilters.startDate;
      if (leaveRequestFilters.endDate) params.endDate = leaveRequestFilters.endDate;
      const response = await axios.get(`${baseUrl}employee/${empId}/leave-requests`, {
        headers: { Authorization: `Bearer ${token}` },
        params,
      });
      if (response.data.status === "error") {
        setError(response.data.message);
      } else {
        setLeaveRequests(response.data.leaveRequests || []);
      }
    } catch (err) {
      setError(err.response?.data?.message || "Failed to load leave requests.");
    } finally {
      setLoading((prev) => ({ ...prev, leaveRequests: false }));
    }
  };

  // Handle form changes
  const handleChange = (e) => {
    const { name, value, files } = e.target;
    if (name === "empprofilePhotoFile") {
      const file = files && files[0];
      setFormData((prev) => ({ ...prev, empprofilePhotoFile: file }));
      if (file) {
        const reader = new FileReader();
        reader.onloadend = () => setPhotoPreview(reader.result);
        reader.readAsDataURL(file);
      } else {
        setPhotoPreview(null);
      }
    } else {
      setFormData((prev) => ({ ...prev, [name]: value }));
    }
  };

  // Save updated employee
  const handleSave = async (e) => {
    e.preventDefault();

    if (!changedByEmpId) {
      setAlert({ title: "Error", message: "User session expired. Please log in again." });
      return;
    }

    try {
      const payload = new FormData();
      const employeeData = {
        ...formData,
        empdepartmentId: formData.empdepartmentId ? Number(formData.empdepartmentId) : null,
      };
      payload.append("employeeData", JSON.stringify(employeeData));
      if (formData.empprofilePhotoFile) payload.append("empprofilePhoto", formData.empprofilePhotoFile);

      const response = await axios.put(
        `${baseUrl}employee/${editEmpId}?changedByEmpId=${changedByEmpId}`,
        payload,
        {
          headers: { Authorization: `Bearer ${token}` },
        }
      );

      setAlert({ title: "Success", message: response.data.message || "Employee updated successfully." });
      setShowForm(false);
      setFormData({
        empName: "",
        empdesignation: "",
        empemail: "",
        empphone: "",
        empdepartmentId: "",
        empType: "FULL_TIME",
        empprofilePhotoFile: null,
        empisActive: true,
      });
      setPhotoPreview(null);
      fetchEmployee();
    } catch (err) {
      setAlert({ title: "Error", message: err.response?.data?.message || "Failed to update employee." });
    }
  };

  // Handle tab change
  const handleTabChange = (tab) => {
    setActiveTab(tab);
    if (tab === "trainings" && trainings.length === 0) fetchTrainings();
    if (tab === "kpis" && kpis.length === 0) fetchKpis();
    if (tab === "leaveBalances" && leaveBalances.length === 0) fetchLeaveBalances();
    if (tab === "leaveRequests" && leaveRequests.length === 0) fetchLeaveRequests();
  };

  useEffect(() => {
    fetchEmployee();
    fetchDepartments();
  }, [empId]);

  useEffect(() => {
    if (activeTab === "kpis") fetchKpis();
  }, [kpiFilters]);

  useEffect(() => {
    if (activeTab === "leaveBalances") fetchLeaveBalances();
  }, [leaveBalanceYear]);

  useEffect(() => {
    if (activeTab === "leaveRequests") fetchLeaveRequests();
  }, [leaveRequestFilters]);

  if (loading.profile) return <p className="kpi-360-employeedetails-loading">Loading...</p>;
  if (error) return <p className="kpi-360-employeedetails-error">{error}</p>;
  if (!employee) return <p className="kpi-360-employeedetails-error">Employee not found.</p>;

  return (
    <div className="kpi-360-employeedetails-container">
      <div className="kpi-360-employeedetails-header">
        <h1 className="kpi-360-employeedetails-title">Employee Details</h1>
        <button
          className="kpi-360-employeedetails-back-btn"
          onClick={() => navigate("/employee")}
        >
          Back to List
        </button>
      </div>

      <div className="kpi-360-employeedetails-tabs">
        {["profile", "trainings", "kpis", "leaveBalances", "leaveRequests"].map((tab) => (
          <button
            key={tab}
            className={`kpi-360-employeedetails-tab ${activeTab === tab ? "active" : ""}`}
            onClick={() => handleTabChange(tab)}
          >
            {tab.charAt(0).toUpperCase() + tab.slice(1).replace(/([A-Z])/g, " $1")}
          </button>
        ))}
      </div>

      <div className="kpi-360-employeedetails-content">
        {activeTab === "profile" && (
          <div className="kpi-360-employeedetails-profile">
            <div className="kpi-360-employeedetails-photo-section">
              {employee.empprofilePhoto ? (
                <img
                  src={`${baseUrl}${employee.empprofilePhoto}`}
                  alt={employee.empName}
                  className="kpi-360-employeedetails-photo"
                />
              ) : (
                <div className="kpi-360-employeedetails-photo-placeholder">
                  {employee.empName?.charAt(0) || "👤"}
                </div>
              )}
            </div>
            <div className="kpi-360-employeedetails-info">
              <div className="kpi-360-employeedetails-field">
                <label>Full Name:</label>
                <span>{employee.empName}</span>
              </div>
              <div className="kpi-360-employeedetails-field">
                <label>Designation:</label>
                <span>{employee.empdesignation || "N/A"}</span>
              </div>
              <div className="kpi-360-employeedetails-field">
                <label>Email:</label>
                <span>{employee.empemail}</span>
              </div>
              <div className="kpi-360-employeedetails-field">
                <label>Phone:</label>
                <span>{employee.empphone || "N/A"}</span>
              </div>
              <div className="kpi-360-employeedetails-field">
                <label>Department:</label>
                <span>
                  {departments.find((d) => d.deptId === employee.empdepartmentId)?.deptName || "N/A"}
                </span>
              </div>
              <div className="kpi-360-employeedetails-field">
                <label>Company:</label>
                <span>{employee.empcompanyName || "N/A"}</span>
              </div>
              <div className="kpi-360-employeedetails-field">
                <label>Joined On:</label>
                <span>{new Date(employee.empdateJoined).toLocaleDateString()}</span>
              </div>
              <div className="kpi-360-employeedetails-field">
                <label>Status:</label>
                <span className={`kpi-360-employeedetails-status ${employee.empisActive ? "active" : "inactive"}`}>
                  {employee.empisActive ? "Active" : "Inactive"}
                </span>
              </div>
              <div className="kpi-360-employeedetails-field">
                <label>Type:</label>
                <span>{employee.empType}</span>
              </div>
              <div className="kpi-360-employeedetails-field">
                <label>Last Login:</label>
                <span>{employee.emplastLogin ? new Date(employee.emplastLogin).toLocaleString() : "N/A"}</span>
              </div>
              <div className="kpi-360-employeedetails-field">
                <label>Online:</label>
                <span>{employee.empisOnline ? "Yes" : "No"}</span>
              </div>
              {isAdmin && (
                <div className="kpi-360-employeedetails-actions">
                  <button
                    title="Edit"
                    onClick={() =>
                      handleEdit(
                        employee,
                        setFormMode,
                        setEditEmpId,
                        setFormData,
                        setCurrentPhoto,
                        setPhotoPreview,
                        setShowForm
                      )
                    }
                    className="kpi-360-employeedetails-edit-btn"
                  >
                    ✏️ Edit
                  </button>
                  {/* <button
                    title="Delete"
                    onClick={() =>
                      handleDelete(empId, changedByEmpId, token, setConfirmBox, setAlert, () => navigate("/employees"))
                    }
                    className="kpi-360-employeedetails-delete-btn"
                  >
                    🗑️ Delete
                  </button> */}
                </div>
              )}
            </div>
          </div>
        )}

        {activeTab === "trainings" && (
          <div className="kpi-360-employeedetails-section">
            <h2>Trainings</h2>
            {loading.trainings ? (
              <p>Loading trainings...</p>
            ) : trainings.length === 0 ? (
              <p>No trainings found.</p>
            ) : (
              <table className="kpi-360-employeedetails-table">
                <thead>
                  <tr>
                    <th>Course Name</th>
                    <th>Provider</th>
                    <th>Completion Date</th>
                    <th>Score</th>
                    <th>Feedback</th>
                  </tr>
                </thead>
                <tbody>
                  {trainings.map((t) => (
                    <tr key={t.trainingId}>
                      <td>{t.courseName}</td>
                      <td>{t.provider || "N/A"}</td>
                      <td>{t.completionDate ? new Date(t.completionDate).toLocaleDateString() : "N/A"}</td>
                      <td>{t.score || "N/A"}</td>
                      <td>{t.feedback || "N/A"}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>
        )}

        {activeTab === "kpis" && (
          <div className="kpi-360-employeedetails-section">
            <h2>KPIs</h2>
            <div className="kpi-360-employeedetails-filters">
              <input
                type="date"
                value={kpiFilters.startDate}
                onChange={(e) => setKpiFilters((prev) => ({ ...prev, startDate: e.target.value }))}
                placeholder="Start Date"
              />
              <input
                type="date"
                value={kpiFilters.endDate}
                onChange={(e) => setKpiFilters((prev) => ({ ...prev, endDate: e.target.value }))}
                placeholder="End Date"
              />
            </div>
            {loading.kpis ? (
              <p>Loading KPIs...</p>
            ) : kpis.length === 0 ? (
              <p>No KPIs found.</p>
            ) : (
              <table className="kpi-360-employeedetails-table">
                <thead>
                  <tr>
                    <th>KPI Name</th>
                    <th>Category</th>
                    <th>Target</th>
                    <th>Achieved</th>
                    <th>Progress (%)</th>
                    <th>Period</th>
                    <th>Status</th>
                  </tr>
                </thead>
                <tbody>
                  {kpis.map((k) => (
                    <tr key={k.empKpiId}>
                      <td>{k.kpiName}</td>
                      <td>{k.kpiCategory || "N/A"}</td>
                      <td>{k.targetValue}</td>
                      <td>{k.achievedValue || "N/A"}</td>
                      <td>{k.progressPercentage || "N/A"}</td>
                      <td>
                        {k.periodStart && k.periodEnd
                          ? `${new Date(k.periodStart).toLocaleDateString()} - ${new Date(k.periodEnd).toLocaleDateString()}`
                          : "N/A"}
                      </td>
                      <td>{k.status}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>
        )}

        {activeTab === "leaveBalances" && (
          <div className="kpi-360-employeedetails-section">
            <h2>Leave Balances</h2>
            <div className="kpi-360-employeedetails-filters">
              <input
                type="number"
                value={leaveBalanceYear}
                onChange={(e) => setLeaveBalanceYear(Number(e.target.value))}
                placeholder="Year"
                min="2000"
                max="2099"
              />
            </div>
            {loading.leaveBalances ? (
              <p>Loading leave balances...</p>
            ) : leaveBalances.length === 0 ? (
              <p>No leave balances found.</p>
            ) : (
              <table className="kpi-360-employeedetails-table">
                <thead>
                  <tr>
                    <th>Leave Type</th>
                    <th>Year</th>
                    <th>Balance</th>
                    <th>Accrued</th>
                    <th>Used</th>
                  </tr>
                </thead>
                <tbody>
                  {leaveBalances.map((lb) => (
                    <tr key={lb.balanceId}>
                      <td>{lb.leaveType}</td>
                      <td>{lb.year}</td>
                      <td>{lb.balance}</td>
                      <td>{lb.accrued}</td>
                      <td>{lb.used}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>
        )}

        {activeTab === "leaveRequests" && (
          <div className="kpi-360-employeedetails-section">
            <h2>Leave Requests</h2>
            <div className="kpi-360-employeedetails-filters">
              <input
                type="date"
                value={leaveRequestFilters.startDate}
                onChange={(e) => setLeaveRequestFilters((prev) => ({ ...prev, startDate: e.target.value }))}
                placeholder="Start Date"
              />
              <input
                type="date"
                value={leaveRequestFilters.endDate}
                onChange={(e) => setLeaveRequestFilters((prev) => ({ ...prev, endDate: e.target.value }))}
                placeholder="End Date"
              />
            </div>
            {loading.leaveRequests ? (
              <p>Loading leave requests...</p>
            ) : leaveRequests.length === 0 ? (
              <p>No leave requests found.</p>
            ) : (
              <table className="kpi-360-employeedetails-table">
                <thead>
                  <tr>
                    <th>Leave Type</th>
                    <th>Start Date</th>
                    <th>End Date</th>
                    <th>Status</th>
                    <th>Applied On</th>
                    <th>Reason</th>
                    <th>Approved By</th>
                  </tr>
                </thead>
                <tbody>
                  {leaveRequests.map((lr) => (
                    <tr key={lr.leaveId}>
                      <td>{lr.leaveType}</td>
                      <td>{new Date(lr.startDate).toLocaleDateString()}</td>
                      <td>{new Date(lr.endDate).toLocaleDateString()}</td>
                      <td>{lr.status}</td>
                      <td>{new Date(lr.appliedOn).toLocaleDateString()}</td>
                      <td>{lr.reason || "N/A"}</td>
                      <td>{lr.approvedByName || "N/A"}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>
        )}
      </div>

      {/* Edit Form */}
      {showForm && (
        <div className="kpi-360-employeedetails-form-overlay">
          <div className="kpi-360-employeedetails-form-box">
            <h2>Edit Employee</h2>
            <form onSubmit={handleSave}>
              <div className="kpi-360-employeedetails-field">
                <label>Full Name</label>
                <input
                  type="text"
                  name="empName"
                  value={formData.empName}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="kpi-360-employeedetails-field">
                <label>Designation</label>
                <input
                  type="text"
                  name="empdesignation"
                  value={formData.empdesignation}
                  onChange={handleChange}
                />
              </div>
              <div className="kpi-360-employeedetails-field">
                <label>Email</label>
                <input
                  type="email"
                  name="empemail"
                  value={formData.empemail}
                  onChange={handleChange}
                  required
                  disabled
                />
              </div>
              <div className="kpi-360-employeedetails-field">
                <label>Phone</label>
                <input
                  type="tel"
                  name="empphone"
                  value={formData.empphone}
                  onChange={handleChange}
                />
              </div>
              <div className="kpi-360-employeedetails-field">
                <label>Department</label>
                <select
                  name="empdepartmentId"
                  value={formData.empdepartmentId}
                  onChange={handleChange}
                >
                  <option value="">None</option>
                  {departments.map((dept) => (
                    <option key={dept.deptId} value={dept.deptId}>
                      {dept.deptName}
                    </option>
                  ))}
                </select>
              </div>
              <div className="kpi-360-employeedetails-field">
                <label>Employee Type</label>
                <select
                  name="empType"
                  value={formData.empType}
                  onChange={handleChange}
                  required
                >
                  <option value="FULL_TIME">FULL_TIME</option>
                  <option value="PART_TIME">PART_TIME</option>
                  <option value="CONTRACTOR">CONTRACTOR</option>
                </select>
              </div>
              <div className="kpi-360-employeedetails-field">
                <label>Status</label>
                <select
                  name="empisActive"
                  value={formData.empisActive}
                  onChange={handleChange}
                >
                  <option value={true}>Active</option>
                  <option value={false}>Inactive</option>
                </select>
              </div>
              <div className="kpi-360-employeedetails-field">
                <label>Profile Photo</label>
                <input
                  type="file"
                  name="empprofilePhotoFile"
                  onChange={handleChange}
                  accept="image/*"
                  className="kpi-360-employeedetails-file-input"
                />
                {photoPreview && (
                  <div className="kpi-360-employeedetails-photo-preview">
                    <p>Preview</p>
                    <img
                      src={photoPreview}
                      alt="Preview"
                      className="kpi-360-employeedetails-preview-img"
                    />
                  </div>
                )}
                {currentPhoto && !photoPreview && (
                  <div className="kpi-360-employeedetails-photo-preview">
                    <p>Current Photo</p>
                    <img
                      src={currentPhoto}
                      alt="Current Profile"
                      className="kpi-360-employeedetails-preview-img"
                    />
                  </div>
                )}
              </div>
              <div className="kpi-360-employeedetails-actions">
                <button
                  type="button"
                  onClick={() => {
                    setShowForm(false);
                    setFormData({
                      empName: "",
                      empdesignation: "",
                      empemail: "",
                      empphone: "",
                      empdepartmentId: "",
                      empType: "FULL_TIME",
                      empprofilePhotoFile: null,
                      empisActive: true,
                    });
                    setPhotoPreview(null);
                    setCurrentPhoto(null);
                  }}
                  className="kpi-360-employeedetails-cancel-btn"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="kpi-360-employeedetails-save-btn"
                >
                  Save
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Alerts & Confirm */}
      {alert && <AlertBox title={alert.title} message={alert.message} onClose={() => setAlert(null)} />}
      {confirmBox && <ConfirmationBox {...confirmBox} />}
    </div>
  );
};

export default EmployeeDetails;
// import axios from "axios";
// import { useEffect, useState } from "react";
// import { useNavigate, useParams } from "react-router-dom";
// import AlertBox from "../../Components/Alertbox/Alertbox";
// import ConfirmationBox from "../../Components/Confirmationbox/ConformationBox";
// import { baseUrl } from "../../Components/StringConstants/CommonScript";
// import "./EmployeeDetails.css";
// import { handleEdit } from "./employeeUtils";

// const EmployeeDetails = () => {
//   const { empId } = useParams();
//   const navigate = useNavigate();
//   const [employee, setEmployee] = useState(null);
//   const [departments, setDepartments] = useState([]);
//   const [loading, setLoading] = useState(true);
//   const [error, setError] = useState(null);
//   const [alert, setAlert] = useState(null);
//   const [confirmBox, setConfirmBox] = useState(null);
//   const [showForm, setShowForm] = useState(false);
//   const [formMode, setFormMode] = useState("edit");
//   const [formData, setFormData] = useState({
//     empName: "",
//     empdesignation: "",
//     empemail: "",
//     empphone: "",
//     empdepartmentId: "",
//     empType: "FULL_TIME",
//     empprofilePhotoFile: null,
//     empisActive: true,
//   });
//   const [editEmpId, setEditEmpId] = useState(null);
//   const [currentPhoto, setCurrentPhoto] = useState(null);
//   const [photoPreview, setPhotoPreview] = useState(null);

//   const companyId = sessionStorage.getItem("companyId");
//   const token = sessionStorage.getItem("accessToken");
//   const changedByEmpId = sessionStorage.getItem("empId");

//   // Fetch employee details
//   const fetchEmployee = async () => {
//     if (!empId || !token) {
//       setError("Invalid employee ID or session expired.");
//       setLoading(false);
//       return;
//     }

//     setLoading(true);
//     setError(null);

//     try {
//       const response = await axios.get(`${baseUrl}employee/${empId}`, {
//         headers: { Authorization: `Bearer ${token}` },
//       });

//       if (response.data.status === "error") {
//         setError(response.data.message);
//       } else {
//         setEmployee(response.data);
//         setFormData({
//           empName: response.data.empName,
//           empdesignation: response.data.empdesignation,
//           empemail: response.data.empemail,
//           empphone: response.data.empphone,
//           empdepartmentId: response.data.empdepartmentId || "",
//           empType: response.data.empType,
//           empisActive: response.data.empisActive,
//           empprofilePhotoFile: null,
//         });
//         setCurrentPhoto(response.data.empprofilePhoto);
//       }
//     } catch (err) {
//       setError(err.response?.data?.message || "Failed to load employee details.");
//     } finally {
//       setLoading(false);
//     }
//   };

//   // Fetch departments
//   const fetchDepartments = async () => {
//     if (!companyId || !token) return;
//     try {
//       const response = await axios.get(`${baseUrl}department?companyId=${companyId}`, {
//         headers: { Authorization: `Bearer ${token}` },
//       });
//       setDepartments(response.data.departments || []);
//     } catch (err) {
//       console.error("Failed to load departments:", err);
//     }
//   };

//   // Handle form changes
//   const handleChange = (e) => {
//     const { name, value, files } = e.target;
//     if (name === "empprofilePhotoFile") {
//       const file = files && files[0];
//       setFormData((prev) => ({ ...prev, empprofilePhotoFile: file }));
//       if (file) {
//         const reader = new FileReader();
//         reader.onloadend = () => setPhotoPreview(reader.result);
//         reader.readAsDataURL(file);
//       } else {
//         setPhotoPreview(null);
//       }
//     } else {
//       setFormData((prev) => ({ ...prev, [name]: value }));
//     }
//   };

//   // Save updated employee
//   const handleSave = async (e) => {
//     e.preventDefault();

//     if (!changedByEmpId) {
//       setAlert({ title: "Error", message: "User session expired. Please log in again." });
//       return;
//     }

//     try {
//       const payload = new FormData();
//       const employeeData = {
//         ...formData,
//         empdepartmentId: formData.empdepartmentId ? Number(formData.empdepartmentId) : null,
//       };
//       payload.append("employeeData", JSON.stringify(employeeData));
//       if (formData.empprofilePhotoFile) payload.append("empprofilePhoto", formData.empprofilePhotoFile);

//       const response = await axios.put(
//         `${baseUrl}employee/${editEmpId}?changedByEmpId=${changedByEmpId}`,
//         payload,
//         {
//           headers: { Authorization: `Bearer ${token}` },
//         }
//       );

//       setAlert({ title: "Success", message: response.data.message || "Employee updated successfully." });
//       setShowForm(false);
//       setFormData({
//         empName: "",
//         empdesignation: "",
//         empemail: "",
//         empphone: "",
//         empdepartmentId: "",
//         empType: "FULL_TIME",
//         empprofilePhotoFile: null,
//         empisActive: true,
//       });
//       setPhotoPreview(null);
//       fetchEmployee();
//     } catch (err) {
//       setAlert({ title: "Error", message: err.response?.data?.message || "Failed to update employee." });
//     }
//   };

//   useEffect(() => {
//     fetchEmployee();
//     fetchDepartments();
//   }, [empId]);

//   if (loading) return <p className="kpi-360-employeedetails-loading">Loading...</p>;
//   if (error) return <p className="kpi-360-employeedetails-error">{error}</p>;
//   if (!employee) return <p className="kpi-360-employeedetails-error">Employee not found.</p>;

//   return (
//     <div className="kpi-360-employeedetails-container">
//       <div className="kpi-360-employeedetails-header">
//         <h1 className="kpi-360-employeedetails-title">Employee Details</h1>
//         <button
//           className="kpi-360-employeedetails-back-btn"
//           onClick={() => navigate("/employee")}
//         >
//           Back to List
//         </button>
//       </div>

//       <div className="kpi-360-employeedetails-content">
//         <div className="kpi-360-employeedetails-photo-section">
//           {employee.empprofilePhoto ? (
//             <img
//               src={`${baseUrl}${employee.empprofilePhoto}`}
//               alt={employee.empName}
//               className="kpi-360-employeedetails-photo"
//             />
//           ) : (
//             <div className="kpi-360-employeedetails-photo-placeholder">
//               {employee.empName?.charAt(0) || "👤"}
//             </div>
//           )}
//         </div>

//         <div className="kpi-360-employeedetails-info">
//           <div className="kpi-360-employeedetails-field">
//             <label>Full Name:</label>
//             <span>{employee.empName}</span>
//           </div>
//           <div className="kpi-360-employeedetails-field">
//             <label>Designation:</label>
//             <span>{employee.empdesignation || "N/A"}</span>
//           </div>
//           <div className="kpi-360-employeedetails-field">
//             <label>Email:</label>
//             <span>{employee.empemail}</span>
//           </div>
//           <div className="kpi-360-employeedetails-field">
//             <label>Phone:</label>
//             <span>{employee.empphone || "N/A"}</span>
//           </div>
//           <div className="kpi-360-employeedetails-field">
//             <label>Department:</label>
//             <span>
//               {departments.find((d) => d.deptId === employee.empdepartmentId)?.deptName || "N/A"}
//             </span>
//           </div>
//           <div className="kpi-360-employeedetails-field">
//             <label>Joined On:</label>
//             <span>{new Date(employee.empdateJoined).toLocaleDateString()}</span>
//           </div>
//           <div className="kpi-360-employeedetails-field">
//             <label>Status:</label>
//             <span className={`kpi-360-employeedetails-status ${employee.empisActive ? "active" : "inactive"}`}>
//               {employee.empisActive ? "Active" : "Inactive"}
//             </span>
//           </div>
//           <div className="kpi-360-employeedetails-field">
//             <label>Type:</label>
//             <span>{employee.empType}</span>
//           </div>
//           <div className="kpi-360-employeedetails-field">
//             <label>Last Login:</label>
//             <span>{employee.emplastLogin ? new Date(employee.emplastLogin).toLocaleString() : "N/A"}</span>
//           </div>
//           <div className="kpi-360-employeedetails-field">
//             <label>Online:</label>
//             <span>{employee.empisOnline ? "Yes" : "No"}</span>
//           </div>
//         </div>

//         <div className="kpi-360-employeedetails-actions">
//           <button
//             title="Edit"
//             onClick={() =>
//               handleEdit(
//                 employee,
//                 setFormMode,
//                 setEditEmpId,
//                 setFormData,
//                 setCurrentPhoto,
//                 setPhotoPreview,
//                 setShowForm
//               )
//             }
//             className="kpi-360-employeedetails-edit-btn"
//           >
//             ✏️ Edit
//           </button>
//           {/* <button
//             title="Delete"
//             onClick={() =>
//               handleDelete(empId, changedByEmpId, token, setConfirmBox, setAlert, fetchEmployee)
//             }
//             className="kpi-360-employeedetails-delete-btn"
//           >
//             🗑️ Delete
//           </button> */}
//         </div>
//       </div>

//       {/* Edit Form */}
//       {showForm && (
//         <div className="kpi-360-employeedetails-form-overlay">
//           <div className="kpi-360-employeedetails-form-box">
//             <h2>Edit Employee</h2>
//             <form onSubmit={handleSave}>
//               <div className="kpi-360-employeedetails-field">
//                 <label>Full Name</label>
//                 <input
//                   type="text"
//                   name="empName"
//                   value={formData.empName}
//                   onChange={handleChange}
//                   required
//                 />
//               </div>
//               <div className="kpi-360-employeedetails-field">
//                 <label>Designation</label>
//                 <input
//                   type="text"
//                   name="empdesignation"
//                   value={formData.empdesignation}
//                   onChange={handleChange}
//                 />
//               </div>
//               <div className="kpi-360-employeedetails-field">
//                 <label>Email</label>
//                 <input
//                   type="email"
//                   name="empemail"
//                   value={formData.empemail}
//                   onChange={handleChange}
//                   required
//                   disabled
//                 />
//               </div>
//               <div className="kpi-360-employeedetails-field">
//                 <label>Phone</label>
//                 <input
//                   type="tel"
//                   name="empphone"
//                   value={formData.empphone}
//                   onChange={handleChange}
//                 />
//               </div>
//               <div className="kpi-360-employeedetails-field">
//                 <label>Department</label>
//                 <select
//                   name="empdepartmentId"
//                   value={formData.empdepartmentId}
//                   onChange={handleChange}
//                 >
//                   <option value="">None</option>
//                   {departments.map((dept) => (
//                     <option key={dept.deptId} value={dept.deptId}>
//                       {dept.deptName}
//                     </option>
//                   ))}
//                 </select>
//               </div>
//               <div className="kpi-360-employeedetails-field">
//                 <label>Employee Type</label>
//                 <select
//                   name="empType"
//                   value={formData.empType}
//                   onChange={handleChange}
//                   required
//                 >
//                   <option value="FULL_TIME">FULL_TIME</option>
//                   <option value="PART_TIME">PART_TIME</option>
//                   <option value="CONTRACTOR">CONTRACTOR</option>
//                 </select>
//               </div>
//               <div className="kpi-360-employeedetails-field">
//                 <label>Status</label>
//                 <select
//                   name="empisActive"
//                   value={formData.empisActive}
//                   onChange={handleChange}
//                 >
//                   <option value={true}>Active</option>
//                   <option value={false}>Inactive</option>
//                 </select>
//               </div>
//               <div className="kpi-360-employeedetails-field">
//                 <label>Profile Photo</label>
//                 <input
//                   type="file"
//                   name="empprofilePhotoFile"
//                   onChange={handleChange}
//                   accept="image/*"
//                   className="kpi-360-employeedetails-file-input"
//                 />
//                 {photoPreview && (
//                   <div className="kpi-360-employeedetails-photo-preview">
//                     <p>Preview</p>
//                     <img
//                       src={photoPreview}
//                       alt="Preview"
//                       className="kpi-360-employeedetails-preview-img"
//                     />
//                   </div>
//                 )}
//                 {currentPhoto && !photoPreview && (
//                   <div className="kpi-360-employeedetails-photo-preview">
//                     <p>Current Photo</p>
//                     <img
//                       src={currentPhoto}
//                       alt="Current Profile"
//                       className="kpi-360-employeedetails-preview-img"
//                     />
//                   </div>
//                 )}
//               </div>
//               <div className="kpi-360-employeedetails-actions">
//                 <button
//                   type="button"
//                   onClick={() => {
//                     setShowForm(false);
//                     setFormData({
//                       empName: "",
//                       empdesignation: "",
//                       empemail: "",
//                       empphone: "",
//                       empdepartmentId: "",
//                       empType: "FULL_TIME",
//                       empprofilePhotoFile: null,
//                       empisActive: true,
//                     });
//                     setPhotoPreview(null);
//                     setCurrentPhoto(null);
//                   }}
//                   className="kpi-360-employeedetails-cancel-btn"
//                 >
//                   Cancel
//                 </button>
//                 <button
//                   type="submit"
//                   className="kpi-360-employeedetails-save-btn"
//                 >
//                   Save
//                 </button>
//               </div>
//             </form>
//           </div>
//         </div>
//       )}

//       {/* Alerts & Confirm */}
//       {alert && <AlertBox title={alert.title} message={alert.message} onClose={() => setAlert(null)} />}
//       {confirmBox && <ConfirmationBox {...confirmBox} />}
//     </div>
//   );
// };

// export default EmployeeDetails;