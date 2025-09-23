import axios from "axios";
import { useEffect, useState } from "react";
import { baseUrl } from "../../Components/StringConstants/CommonScript";
import "./EmployeeTrainingManagement.css";

const EmployeeTrainingManagement = ({ empId, companyId, token, changedByEmpId, isAdmin, setAlert, setConfirmBox }) => {
  const [trainings, setTrainings] = useState([]);
  const [courses, setCourses] = useState([]);
  const [companySummary, setCompanySummary] = useState(null);
  const [loading, setLoading] = useState({
    trainings: false,
    courses: false,
    summaries: false,
    form: false,
    bulkForm: false,
  });
  const [errors, setErrors] = useState({
    trainings: null,
    courses: null,
    summaries: null,
    form: null,
    bulkForm: null,
  });
  const [showAssignForm, setShowAssignForm] = useState(false);
  const [showBulkAssignForm, setShowBulkAssignForm] = useState(false);
  const [assignFormData, setAssignFormData] = useState({
    courseId: "",
    dueDate: "",
  });
  const [bulkAssignFormData, setBulkAssignFormData] = useState({
    employeeIds: [],
    courseId: "",
    dueDate: "",
  });
  const [currentPage, setCurrentPage] = useState(1);
  const [entriesPerPage, setEntriesPerPage] = useState(5);
  const [employees, setEmployees] = useState([]);

  // Fetch data only if admin
  useEffect(() => {
    if (!isAdmin) return;
    if (!companyId || !empId || !token) {
      setErrors((prev) => ({
        ...prev,
        trainings: "Missing required session data.",
        courses: "Missing required session data.",
        summaries: "Missing required session data.",
      }));
      return;
    }
    fetchCourses();
    fetchTrainings();
    fetchSummaries();
    // fetchEmployees();
  }, [companyId, empId, token, isAdmin]);

  // Fetch available courses (trainings)
  const fetchCourses = async () => {
    setLoading((prev) => ({ ...prev, courses: true }));
    setErrors((prev) => ({ ...prev, courses: null }));
    try {
      // Assuming an endpoint for fetching courses exists; adjust as per backend
      const response = await axios.get(`${baseUrl}courses/company/${companyId}`, {
        headers: { Authorization: `Bearer ${token}` },
      });
      setCourses(response.data || []);
    } catch (err) {
      setErrors((prev) => ({
        ...prev,
        courses: err.response?.data?.message || "Failed to load courses.",
      }));
    } finally {
      setLoading((prev) => ({ ...prev, courses: false }));
    }
  };

  // Fetch trainings for the company
  const fetchTrainings = async () => {
    setLoading((prev) => ({ ...prev, trainings: true }));
    setErrors((prev) => ({ ...prev, trainings: null }));
    try {
      const response = await axios.get(`${baseUrl}api/trainings/employee/${empId}`, {
        headers: { Authorization: `Bearer ${token}` },
      });
      setTrainings(response.data || []);
    } catch (err) {
      setErrors((prev) => ({
        ...prev,
        trainings: err.response?.data?.message || "Failed to load trainings.",
      }));
    } finally {
      setLoading((prev) => ({ ...prev, trainings: false }));
    }
  };

  // Fetch company training summary
  const fetchSummaries = async () => {
    setLoading((prev) => ({ ...prev, summaries: true }));
    setErrors((prev) => ({ ...prev, summaries: null }));
    try {
      const response = await axios.get(`${baseUrl}api/trainings/company/${companyId}/summary`, {
        headers: { Authorization: `Bearer ${token}` },
      });
      setCompanySummary(response.data || null);
    } catch (err) {
      setErrors((prev) => ({
        ...prev,
        summaries: err.response?.data?.message || "Failed to load summaries.",
      }));
    } finally {
      setLoading((prev) => ({ ...prev, summaries: false }));
    }
  };

  // Fetch employees for bulk assign
  // const fetchEmployees = async () => {
  //   try {
  //     const response = await axios.get(`${baseUrl}api/employees/company/${companyId}`, {
  //       headers: { Authorization: `Bearer ${token}` },
  //     });
  //     setEmployees(response.data || []);
  //   } catch (err) {
  //     setErrors((prev) => ({
  //       ...prev,
  //       bulkForm: err.response?.data?.message || "Failed to load employees.",
  //     }));
  //   }
  // };

  // Assign single training
  const handleAssignTraining = async (e) => {
    e.preventDefault();
    if (!changedByEmpId || !token) {
      setAlert({ title: "Error", message: "User session expired. Please log in again." });
      return;
    }

    const { courseId, dueDate } = assignFormData;
    if (!courseId) {
      setErrors((prev) => ({ ...prev, form: "Please select a course." }));
      return;
    }
    if (!dueDate) {
      setErrors((prev) => ({ ...prev, form: "Due date is required." }));
      return;
    }
    if (new Date(dueDate) < new Date()) {
      setErrors((prev) => ({ ...prev, form: "Due date cannot be in the past." }));
      return;
    }

    setLoading((prev) => ({ ...prev, form: true }));
    setErrors((prev) => ({ ...prev, form: null }));
    try {
      await axios.post(
        `${baseUrl}api/trainings/assign`,
        {
          empId: Number(empId),
          courseId: Number(courseId),
          dueDate,
        },
        {
          headers: { Authorization: `Bearer ${token}` },
          params: { changedByEmpId },
        }
      );
      setAlert({ title: "Success", message: "Training assigned successfully." });
      setShowAssignForm(false);
      setAssignFormData({ courseId: "", dueDate: "" });
      fetchTrainings();
      fetchSummaries();
    } catch (err) {
      const message = err.response?.status === 403
        ? "You are not authorized to assign trainings."
        : err.response?.data?.message || "Failed to assign training.";
      setAlert({ title: "Error", message });
      setErrors((prev) => ({ ...prev, form: message }));
    } finally {
      setLoading((prev) => ({ ...prev, form: false }));
    }
  };

  // Assign bulk training
  const handleBulkAssignTraining = async (e) => {
    e.preventDefault();
    if (!changedByEmpId || !token) {
      setAlert({ title: "Error", message: "User session expired. Please log in again." });
      return;
    }

    const { employeeIds, courseId, dueDate } = bulkAssignFormData;
    if (!employeeIds.length) {
      setErrors((prev) => ({ ...prev, bulkForm: "Please select at least one employee." }));
      return;
    }
    if (!courseId) {
      setErrors((prev) => ({ ...prev, bulkForm: "Please select a course." }));
      return;
    }
    if (!dueDate) {
      setErrors((prev) => ({ ...prev, bulkForm: "Due date is required." }));
      return;
    }
    if (new Date(dueDate) < new Date()) {
      setErrors((prev) => ({ ...prev, bulkForm: "Due date cannot be in the past." }));
      return;
    }

    setLoading((prev) => ({ ...prev, bulkForm: true }));
    setErrors((prev) => ({ ...prev, bulkForm: null }));
    try {
      await axios.post(
        `${baseUrl}api/trainings/assign-bulk`,
        {
          employeeIds: employeeIds.map(Number),
          courseId: Number(courseId),
          dueDate,
        },
        {
          headers: { Authorization: `Bearer ${token}` },
          params: { changedByEmpId },
        }
      );
      setAlert({ title: "Success", message: "Bulk training assigned successfully." });
      setShowBulkAssignForm(false);
      setBulkAssignFormData({ employeeIds: [], courseId: "", dueDate: "" });
      fetchTrainings();
      fetchSummaries();
    } catch (err) {
      const message = err.response?.status === 403
        ? "You are not authorized to assign trainings."
        : err.response?.data?.message || "Failed to assign bulk training.";
      setAlert({ title: "Error", message });
      setErrors((prev) => ({ ...prev, bulkForm: message }));
    } finally {
      setLoading((prev) => ({ ...prev, bulkForm: false }));
    }
  };

  // Verify training
  const handleVerifyTraining = async (trainingId) => {
    if (!changedByEmpId || !token) {
      setAlert({ title: "Error", message: "User session expired. Please log in again." });
      return;
    }

    setConfirmBox({
      title: "Confirm Verify Training",
      message: "Are you sure you want to verify this training completion?",
      onConfirm: async () => {
        try {
          await axios.put(
            `${baseUrl}api/trainings/${trainingId}/verify`,
            { isVerified: true },
            {
              headers: { Authorization: `Bearer ${token}` },
            }
          );
          setAlert({ title: "Success", message: "Training verified successfully." });
          fetchTrainings();
          fetchSummaries();
        } catch (err) {
          const message = err.response?.status === 403
            ? "You are not authorized to verify this training."
            : err.response?.data?.message || "Failed to verify training.";
          setAlert({ title: "Error", message });
        } finally {
          setConfirmBox(null);
        }
      },
      onCancel: () => setConfirmBox(null),
    });
  };

  // Download certificate
  const handleDownloadCertificate = async (trainingId) => {
    if (!token) {
      setAlert({ title: "Error", message: "User session expired. Please log in again." });
      return;
    }
    try {
      const response = await axios.get(`${baseUrl}api/trainings/${trainingId}/certificate`, {
        headers: { Authorization: `Bearer ${token}` },
        responseType: "blob",
      });
      const url = window.URL.createObjectURL(new Blob([response.data]));
      const link = document.createElement("a");
      link.href = url;
      link.setAttribute("download", `certificate_${trainingId}.pdf`);
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      window.URL.revokeObjectURL(url);
    } catch (err) {
      setAlert({
        title: "Error",
        message: err.response?.status === 404
          ? "Certificate not found."
          : "Failed to download certificate.",
      });
    }
  };

  // Handle form changes
  const handleAssignFormChange = (e) => {
    const { name, value } = e.target;
    setAssignFormData((prev) => ({ ...prev, [name]: value }));
    setErrors((prev) => ({ ...prev, form: null }));
  };

  // Handle bulk form changes
  const handleBulkAssignFormChange = (e) => {
    const { name, value } = e.target;
    if (name === "employeeIds") {
      const selectedOptions = Array.from(e.target.selectedOptions).map(option => option.value);
      setBulkAssignFormData((prev) => ({ ...prev, employeeIds: selectedOptions }));
    } else {
      setBulkAssignFormData((prev) => ({ ...prev, [name]: value }));
    }
    setErrors((prev) => ({ ...prev, bulkForm: null }));
  };

  // Pagination
  const indexOfLast = currentPage * entriesPerPage;
  const indexOfFirst = indexOfLast - entriesPerPage;
  const currentTrainings = trainings.slice(indexOfFirst, indexOfLast);
  const totalPages = Math.ceil(trainings.length / entriesPerPage);

  // Map courseId to course name and provider
  const getCourseName = (courseId) => {
    const course = courses.find((c) => c.courseId === Number(courseId));
    return course ? course.courseName : "N/A";
  };

  const getProvider = (courseId) => {
    const course = courses.find((c) => c.courseId === Number(courseId));
    return course ? course.provider : "N/A";
  };

  // Map empId to employee name
  const getEmployeeName = (empId) => {
    const training = trainings.find((t) => t.employee?.empId === Number(empId));
    return training ? training.employee?.name : "N/A";
  };

  // Render access denied for non-admins
  if (!isAdmin) {
    return (
      <div className="kpi-360-trainingmanagement-section">
        <h2>Training Management</h2>
        <p className="kpi-360-trainingmanagement-error">Access denied. This page is restricted to administrators only.</p>
      </div>
    );
  }

  return (
    <div className="kpi-360-trainingmanagement-section">
      <h2>Training Management</h2>

      {/* Summaries */}
      <div className="kpi-360-trainingmanagement-subsection">
        <h3>Company Training Summary</h3>
        {loading.summaries ? (
          <p>Loading summaries...</p>
        ) : errors.summaries ? (
          <p className="kpi-360-trainingmanagement-error">{errors.summaries}</p>
        ) : companySummary ? (
          <div className="kpi-360-trainingmanagement-summary">
            <p>Assigned: {companySummary.assignedCount || 0}</p>
            <p>In Progress: {companySummary.inProgressCount || 0}</p>
            <p>Completed: {companySummary.completedCount || 0}</p>
          </div>
        ) : (
          <p>No company summary available.</p>
        )}
      </div>

      {/* Trainings */}
      <div className="kpi-360-trainingmanagement-subsection">
        <div className="kpi-360-trainingmanagement-header">
          <h3>Trainings</h3>
          <div>
            <button
              className="kpi-360-trainingmanagement-action-btn"
              onClick={() => setShowAssignForm(true)}
              disabled={loading.form}
            >
              Assign Training
            </button>
            <button
              className="kpi-360-trainingmanagement-action-btn"
              onClick={() => setShowBulkAssignForm(true)}
              disabled={loading.bulkForm}
            >
              Bulk Assign Training
            </button>
          </div>
        </div>
        {loading.trainings ? (
          <p>Loading trainings...</p>
        ) : errors.trainings ? (
          <p className="kpi-360-trainingmanagement-error">{errors.trainings}</p>
        ) : trainings.length === 0 ? (
          <p>No trainings found.</p>
        ) : (
          <>
            <table className="kpi-360-trainingmanagement-table">
              <thead>
                <tr>
                  <th>Employee</th>
                  <th>Course Name</th>
                  <th>Provider</th>
                  <th>Status</th>
                  <th>Due Date</th>
                  <th>Completion Date</th>
                  <th>Score</th>
                  <th>Feedback</th>
                  <th>Certificate</th>
                  <th>Verified</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {currentTrainings.map((t) => (
                  <tr key={t.trainingId}>
                    <td>{getEmployeeName(t.employee?.empId)}</td>
                    <td>{getCourseName(t.training?.courseId)}</td>
                    <td>{getProvider(t.training?.courseId)}</td>
                    <td className={`kpi-360-trainingmanagement-status ${t.status?.toLowerCase()}`}>
                      {t.status || "N/A"}
                    </td>
                    <td>{t.dueDate ? new Date(t.dueDate).toLocaleDateString("en-CA") : "N/A"}</td>
                    <td>{t.completionDate ? new Date(t.completionDate).toLocaleDateString("en-CA") : "N/A"}</td>
                    <td>{t.score != null ? t.score.toFixed(1) : "N/A"}</td>
                    <td>{t.feedback || "N/A"}</td>
                    <td>
                      {t.certificateFile ? (
                        <button
                          className="kpi-360-trainingmanagement-download-btn"
                          onClick={() => handleDownloadCertificate(t.trainingId)}
                        >
                          Download
                        </button>
                      ) : (
                        "N/A"
                      )}
                    </td>
                    <td>{t.verified ? "Yes" : "No"}</td>
                    <td>
                      <button
                        title="Verify Training"
                        onClick={() => handleVerifyTraining(t.trainingId)}
                        className="kpi-360-trainingmanagement-verify-btn"
                        disabled={loading.form || t.status !== "COMPLETED" || t.verified}
                      >
                        ✅
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
            <div className="kpi-360-trainingmanagement-footer">
              <div className="kpi-360-trainingmanagement-entries-wrapper">
                <label>Show</label>
                <select
                  value={entriesPerPage}
                  onChange={(e) => {
                    setEntriesPerPage(Number(e.target.value));
                    setCurrentPage(1);
                  }}
                  className="kpi-360-trainingmanagement-entries"
                >
                  <option value={5}>5</option>
                  <option value={10}>10</option>
                  <option value={20}>20</option>
                </select>
                <span>entries</span>
              </div>
              <div className="kpi-360-trainingmanagement-pagination">
                {[...Array(totalPages)].map((_, i) => (
                  <button
                    key={i}
                    onClick={() => setCurrentPage(i + 1)}
                    className={`kpi-360-trainingmanagement-page-btn ${currentPage === i + 1 ? "active" : ""}`}
                  >
                    {i + 1}
                  </button>
                ))}
              </div>
            </div>
          </>
        )}
      </div>

      {/* Assign Training Form */}
      {showAssignForm && (
        <div className="kpi-360-trainingmanagement-form-overlay">
          <div className="kpi-360-trainingmanagement-form-box">
            <h2>Assign Training</h2>
            {errors.form && <p className="kpi-360-trainingmanagement-error">{errors.form}</p>}
            <form onSubmit={handleAssignTraining}>
              <div className="kpi-360-trainingmanagement-field">
                <label>Course</label>
                <select
                  name="courseId"
                  value={assignFormData.courseId}
                  onChange={handleAssignFormChange}
                  required
                  disabled={loading.form || loading.courses}
                >
                  <option value="">Select Course</option>
                  {courses.map((course) => (
                    <option key={course.courseId} value={course.courseId}>
                      {course.courseName}
                    </option>
                  ))}
                </select>
              </div>
              <div className="kpi-360-trainingmanagement-field">
                <label>Due Date</label>
                <input
                  type="date"
                  name="dueDate"
                  value={assignFormData.dueDate}
                  onChange={handleAssignFormChange}
                  required
                  disabled={loading.form}
                />
              </div>
              <div className="kpi-360-trainingmanagement-actions">
                <button
                  type="button"
                  onClick={() => {
                    setShowAssignForm(false);
                    setAssignFormData({ courseId: "", dueDate: "" });
                    setErrors((prev) => ({ ...prev, form: null }));
                  }}
                  className="kpi-360-trainingmanagement-cancel-btn"
                  disabled={loading.form}
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="kpi-360-trainingmanagement-save-btn"
                  disabled={loading.form}
                >
                  {loading.form ? "Assigning..." : "Assign"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Bulk Assign Training Form */}
      {showBulkAssignForm && (
        <div className="kpi-360-trainingmanagement-form-overlay">
          <div className="kpi-360-trainingmanagement-form-box">
            <h2>Bulk Assign Training</h2>
            {errors.bulkForm && <p className="kpi-360-trainingmanagement-error">{errors.bulkForm}</p>}
            <form onSubmit={handleBulkAssignTraining}>
              <div className="kpi-360-trainingmanagement-field">
                <label>Employees</label>
                <select
                  name="employeeIds"
                  multiple
                  value={bulkAssignFormData.employeeIds}
                  onChange={handleBulkAssignFormChange}
                  required
                  disabled={loading.bulkForm || !employees.length}
                >
                  {employees.map((employee) => (
                    <option key={employee.empId} value={employee.empId}>
                      {employee.name}
                    </option>
                  ))}
                </select>
              </div>
              <div className="kpi-360-trainingmanagement-field">
                <label>Course</label>
                <select
                  name="courseId"
                  value={bulkAssignFormData.courseId}
                  onChange={handleBulkAssignFormChange}
                  required
                  disabled={loading.bulkForm || loading.courses}
                >
                  <option value="">Select Course</option>
                  {courses.map((course) => (
                    <option key={course.courseId} value={course.courseId}>
                      {course.courseName}
                    </option>
                  ))}
                </select>
              </div>
              <div className="kpi-360-trainingmanagement-field">
                <label>Due Date</label>
                <input
                  type="date"
                  name="dueDate"
                  value={bulkAssignFormData.dueDate}
                  onChange={handleBulkAssignFormChange}
                  required
                  disabled={loading.bulkForm}
                />
              </div>
              <div className="kpi-360-trainingmanagement-actions">
                <button
                  type="button"
                  onClick={() => {
                    setShowBulkAssignForm(false);
                    setBulkAssignFormData({ employeeIds: [], courseId: "", dueDate: "" });
                    setErrors((prev) => ({ ...prev, bulkForm: null }));
                  }}
                  className="kpi-360-trainingmanagement-cancel-btn"
                  disabled={loading.bulkForm}
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="kpi-360-trainingmanagement-save-btn"
                  disabled={loading.bulkForm}
                >
                  {loading.bulkForm ? "Assigning..." : "Assign"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default EmployeeTrainingManagement;