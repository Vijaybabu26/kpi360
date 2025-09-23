import axios from "axios";
import { useEffect, useState } from "react";
import { baseUrl } from "../../Components/StringConstants/CommonScript";
import "./LeaveManagement.css";

const LeaveManagement = ({ empId, companyId, token, changedByEmpId, isAdmin, setAlert, setConfirmBox }) => {
  const [leaveBalances, setLeaveBalances] = useState([]);
  const [leaveRequests, setLeaveRequests] = useState([]);
  const [pendingRequests, setPendingRequests] = useState([]);
  const [leaveTypes, setLeaveTypes] = useState([]);
  const [employees, setEmployees] = useState({});
  const [loading, setLoading] = useState({
    balances: false,
    requests: false,
    pending: false,
    leaveTypes: false,
    form: false,
  });
  const [errors, setErrors] = useState({
    balances: null,
    requests: null,
    pending: null,
    leaveTypes: null,
    form: null,
  });
  const [showBalanceForm, setShowBalanceForm] = useState(false);
  const [showRequestForm, setShowRequestForm] = useState(false);
  const [balanceFormData, setBalanceFormData] = useState({
    leaveTypeId: "",
    year: new Date().getFullYear(),
    balance: "",
    accrued: "",
    used: "",
  });
  const [requestFormData, setRequestFormData] = useState({
    leaveTypeId: "",
    startDate: "",
    endDate: "",
    reason: "",
  });
  const [leaveBalanceYear, setLeaveBalanceYear] = useState(new Date().getFullYear());
  const [leaveRequestFilters, setLeaveRequestFilters] = useState({ startDate: "", endDate: "" });
  const [leaveRequestsPage, setLeaveRequestsPage] = useState(1);
  const [pendingRequestsPage, setPendingRequestsPage] = useState(1);
  const [entriesPerPage, setEntriesPerPage] = useState(5);

  // Fetch employee name by ID
  const fetchEmployeeName = async (empId) => {
    if (!empId || employees[empId]) return employees[empId] || `Employee ${empId}`;
    try {
      const response = await axios.get(`${baseUrl}employee/${empId}`, {
        headers: { Authorization: `Bearer ${token}` },
      });
      const name = response.data.empName || `Employee ${empId}`;
      setEmployees((prev) => ({ ...prev, [empId]: name }));
      return name;
    } catch (err) {
      console.error(`Failed to fetch employee name for ID: ${empId}`, err);
      return `Employee ${empId}`;
    }
  };

  // Fetch leave types
  const fetchLeaveTypes = async () => {
    if (!companyId || !token) {
      setErrors((prev) => ({ ...prev, leaveTypes: "Invalid company ID or session expired." }));
      return;
    }
    setLoading((prev) => ({ ...prev, leaveTypes: true }));
    setErrors((prev) => ({ ...prev, leaveTypes: null }));
    try {
      const response = await axios.get(`${baseUrl}leave-types/company/${companyId}`, {
        headers: { Authorization: `Bearer ${token}` },
      });
      setLeaveTypes(response.data || []);
    } catch (err) {
      setErrors((prev) => ({
        ...prev,
        leaveTypes: err.response?.data?.message || "Failed to load leave types.",
      }));
    } finally {
      setLoading((prev) => ({ ...prev, leaveTypes: false }));
    }
  };

  // Fetch leave balances
  const fetchLeaveBalances = async () => {
    if (!empId || !token) {
      setErrors((prev) => ({ ...prev, balances: "Invalid employee ID or session expired." }));
      return;
    }
    setLoading((prev) => ({ ...prev, balances: true }));
    setErrors((prev) => ({ ...prev, balances: null }));
    try {
      const response = await axios.get(`${baseUrl}employees-leave/${empId}/leaves/balance`, {
        headers: { Authorization: `Bearer ${token}` },
        params: { year: leaveBalanceYear },
      });
      setLeaveBalances(response.data || []);
    } catch (err) {
      setErrors((prev) => ({
        ...prev,
        balances: err.response?.data?.message || "Failed to load leave balances.",
      }));
    } finally {
      setLoading((prev) => ({ ...prev, balances: false }));
    }
  };

  // Fetch leave requests
  const fetchLeaveRequests = async () => {
    if (!empId || !token) {
      setErrors((prev) => ({ ...prev, requests: "Invalid employee ID or session expired." }));
      return;
    }
    setLoading((prev) => ({ ...prev, requests: true }));
    setErrors((prev) => ({ ...prev, requests: null }));
    try {
      const params = {};
      if (leaveRequestFilters.startDate) params.startDate = leaveRequestFilters.startDate;
      if (leaveRequestFilters.endDate) params.endDate = leaveRequestFilters.endDate;
      const response = await axios.get(`${baseUrl}employees-leave/${empId}/leaves/requests`, {
        headers: { Authorization: `Bearer ${token}` },
        params,
      });
      const requests = response.data || [];
      for (const req of requests) {
        if (req.approvedById) {
          req.approvedByName = await fetchEmployeeName(req.approvedById);
        }
      }
      setLeaveRequests(requests);
    } catch (err) {
      setErrors((prev) => ({
        ...prev,
        requests: err.response?.data?.message || "Failed to load leave requests.",
      }));
    } finally {
      setLoading((prev) => ({ ...prev, requests: false }));
    }
  };

  // Fetch company-wide pending leave requests (for admins)
  const fetchPendingRequests = async () => {
    if (!isAdmin || !companyId || !token) {
      setErrors((prev) => ({ ...prev, pending: "Not authorized or invalid company ID." }));
      return;
    }
    setLoading((prev) => ({ ...prev, pending: true }));
    setErrors((prev) => ({ ...prev, pending: null }));
    try {
      const response = await axios.get(`${baseUrl}employees-leave/companies/${companyId}/leaves/requests`, {
        headers: { Authorization: `Bearer ${token}` },
        params: { status: "PENDING" },
      });
      const requests = response.data || [];
      for (const req of requests) {
        req.employeeName = await fetchEmployeeName(req.employeeId);
        if (req.approvedById) {
          req.approvedByName = await fetchEmployeeName(req.approvedById);
        }
      }
      setPendingRequests(requests);
    } catch (err) {
      setErrors((prev) => ({
        ...prev,
        pending: err.response?.data?.message || "Failed to load pending leave requests.",
      }));
    } finally {
      setLoading((prev) => ({ ...prev, pending: false }));
    }
  };

  // Update leave balance
  const handleUpdateBalance = async (e) => {
    e.preventDefault();
    if (!changedByEmpId || !token) {
      setAlert({ title: "Error", message: "User session expired. Please log in again." });
      return;
    }
    if (!isAdmin) {
      setAlert({ title: "Error", message: "Only admins can update leave balances." });
      return;
    }

    const { leaveTypeId, year, balance, accrued, used } = balanceFormData;
    if (!leaveTypeId) {
      setErrors((prev) => ({ ...prev, form: "Please select a leave type." }));
      return;
    }
    if (!year || year < 2000 || year > 2099) {
      setErrors((prev) => ({ ...prev, form: "Year must be between 2000 and 2099." }));
      return;
    }
    if (balance === "" || isNaN(balance) || Number(balance) < 0) {
      setErrors((prev) => ({ ...prev, form: "Balance must be a non-negative number." }));
      return;
    }
    if (accrued === "" || isNaN(accrued) || Number(accrued) < 0) {
      setErrors((prev) => ({ ...prev, form: "Accrued days must be a non-negative number." }));
      return;
    }
    if (used === "" || isNaN(used) || Number(used) < 0) {
      setErrors((prev) => ({ ...prev, form: "Used days must be a non-negative number." }));
      return;
    }

    setLoading((prev) => ({ ...prev, form: true }));
    setErrors((prev) => ({ ...prev, form: null }));
    try {
      const response = await axios.put(
        `${baseUrl}employees-leave/${empId}/leaves/balance/update?changedByEmpId=${changedByEmpId}`,
        {
          leaveTypeId: Number(leaveTypeId),
          year: Number(year),
          balance: Number(balance),
          accrued: Number(accrued),
          used: Number(used),
          employeeId: Number(empId),
        },
        {
          headers: { Authorization: `Bearer ${token}` },
        }
      );
      setAlert({ title: "Success", message: response.data.message || "Leave balance updated successfully." });
      setShowBalanceForm(false);
      setBalanceFormData({
        leaveTypeId: "",
        year: new Date().getFullYear(),
        balance: "",
        accrued: "",
        used: "",
      });
      fetchLeaveBalances();
    } catch (err) {
      const message = err.response?.status === 403
        ? "You are not authorized to update leave balances."
        : err.response?.data?.message || "Failed to update leave balance.";
      setAlert({ title: "Error", message });
      setErrors((prev) => ({ ...prev, form: message }));
    } finally {
      setLoading((prev) => ({ ...prev, form: false }));
    }
  };

  // Add new leave request
  const handleAddRequest = async (e) => {
    e.preventDefault();
    if (!changedByEmpId || !token) {
      setAlert({ title: "Error", message: "User session expired. Please log in again." });
      return;
    }
    if (!isAdmin && changedByEmpId !== empId) {
      setAlert({ title: "Error", message: "You can only submit leave requests for yourself." });
      return;
    }

    const { leaveTypeId, startDate, endDate, reason } = requestFormData;
    if (!leaveTypeId) {
      setErrors((prev) => ({ ...prev, form: "Please select a leave type." }));
      return;
    }
    if (!startDate || !endDate) {
      setErrors((prev) => ({ ...prev, form: "Start and end dates are required." }));
      return;
    }
    if (new Date(startDate) > new Date(endDate)) {
      setErrors((prev) => ({ ...prev, form: "Start date cannot be after end date." }));
      return;
    }
    if (new Date(startDate) < new Date()) {
      setErrors((prev) => ({ ...prev, form: "Start date cannot be in the past." }));
      return;
    }

    setLoading((prev) => ({ ...prev, form: true }));
    setErrors((prev) => ({ ...prev, form: null }));
    try {
      const response = await axios.post(
        isAdmin
          ? `${baseUrl}employees-leave/${empId}/leaves/admin-request?changedByEmpId=${changedByEmpId}`
          : `${baseUrl}employees-leave/${empId}/leaves/request`,
        {
          leaveTypeId: Number(leaveTypeId),
          startDate,
          endDate,
          reason: reason || null,
          employeeId: Number(empId),
        },
        {
          headers: { Authorization: `Bearer ${token}` },
        }
      );
      setAlert({ title: "Success", message: response.data.message || "Leave request submitted successfully." });
      setShowRequestForm(false);
      setRequestFormData({
        leaveTypeId: "",
        startDate: "",
        endDate: "",
        reason: "",
      });
      fetchLeaveRequests();
      if (isAdmin) fetchPendingRequests();
    } catch (err) {
      const message = err.response?.status === 403
        ? "You are not authorized to submit this leave request."
        : err.response?.data?.message || "Failed to submit leave request.";
      setAlert({ title: "Error", message });
      setErrors((prev) => ({ ...prev, form: message }));
    } finally {
      setLoading((prev) => ({ ...prev, form: false }));
    }
  };

  // Cancel leave request
  const handleCancelRequest = (leaveId) => {
    if (!changedByEmpId || !token) {
      setAlert({ title: "Error", message: "User session expired. Please log in again." });
      return;
    }
    setConfirmBox({
      title: "Confirm Cancel",
      message: "Are you sure you want to cancel this leave request?",
      onConfirm: async () => {
        try {
          const response = await axios.put(
            `${baseUrl}employees-leave/leaves/${leaveId}/cancel?changedByEmpId=${changedByEmpId}`,
            {},
            {
              headers: { Authorization: `Bearer ${token}` },
            }
          );
          setAlert({ title: "Success", message: response.data.message || "Leave request cancelled successfully." });
          fetchLeaveRequests();
          if (isAdmin) fetchPendingRequests();
        } catch (err) {
          const message = err.response?.status === 403
            ? "You are not authorized to cancel this leave request."
            : err.response?.data?.message || "Failed to cancel leave request.";
          setAlert({ title: "Error", message });
        } finally {
          setConfirmBox(null);
        }
      },
      onCancel: () => setConfirmBox(null),
    });
  };

  // Approve leave request
  const handleApproveRequest = (leaveId) => {
    if (!isAdmin) {
      setAlert({ title: "Error", message: "Only admins can approve leave requests." });
      return;
    }
    if (!changedByEmpId || !token) {
      setAlert({ title: "Error", message: "User session expired. Please log in again." });
      return;
    }
    setConfirmBox({
      title: "Confirm Approve",
      message: "Are you sure you want to approve this leave request?",
      onConfirm: async () => {
        try {
          const response = await axios.put(
            `${baseUrl}employees-leave/leaves/${leaveId}/approve?changedByEmpId=${changedByEmpId}`,
            {},
            {
              headers: { Authorization: `Bearer ${token}` },
            }
          );
          setAlert({ title: "Success", message: response.data.message || "Leave request approved successfully." });
          fetchLeaveRequests();
          fetchPendingRequests();
        } catch (err) {
          const message = err.response?.status === 403
            ? "You are not authorized to approve this leave request."
            : err.response?.data?.message || "Failed to approve leave request.";
          setAlert({ title: "Error", message });
        } finally {
          setConfirmBox(null);
        }
      },
      onCancel: () => setConfirmBox(null),
    });
  };

  // Reject leave request
  const handleRejectRequest = (leaveId) => {
    if (!isAdmin) {
      setAlert({ title: "Error", message: "Only admins can reject leave requests." });
      return;
    }
    if (!changedByEmpId || !token) {
      setAlert({ title: "Error", message: "User session expired. Please log in again." });
      return;
    }
    setConfirmBox({
      title: "Confirm Reject",
      message: "Are you sure you want to reject this leave request?",
      onConfirm: async () => {
        try {
          const response = await axios.put(
            `${baseUrl}employees-leave/leaves/${leaveId}/reject?changedByEmpId=${changedByEmpId}`,
            {},
            {
              headers: { Authorization: `Bearer ${token}` },
            }
          );
          setAlert({ title: "Success", message: response.data.message || "Leave request rejected successfully." });
          fetchLeaveRequests();
          fetchPendingRequests();
        } catch (err) {
          const message = err.response?.status === 403
            ? "You are not authorized to reject this leave request."
            : err.response?.data?.message || "Failed to reject leave request.";
          setAlert({ title: "Error", message });
        } finally {
          setConfirmBox(null);
        }
      },
      onCancel: () => setConfirmBox(null),
    });
  };

  // Handle balance form changes
  const handleBalanceFormChange = (e) => {
    const { name, value } = e.target;
    setBalanceFormData((prev) => ({ ...prev, [name]: value }));
    setErrors((prev) => ({ ...prev, form: null }));
  };

  // Handle request form changes
  const handleRequestFormChange = (e) => {
    const { name, value } = e.target;
    setRequestFormData((prev) => ({ ...prev, [name]: value }));
    setErrors((prev) => ({ ...prev, form: null }));
  };

  // Pagination
  const indexOfLastLeaveRequest = leaveRequestsPage * entriesPerPage;
  const indexOfFirstLeaveRequest = indexOfLastLeaveRequest - entriesPerPage;
  const currentLeaveRequests = leaveRequests.slice(indexOfFirstLeaveRequest, indexOfLastLeaveRequest);
  const totalLeaveRequestPages = Math.ceil(leaveRequests.length / entriesPerPage);

  const indexOfLastPendingRequest = pendingRequestsPage * entriesPerPage;
  const indexOfFirstPendingRequest = indexOfLastPendingRequest - entriesPerPage;
  const currentPendingRequests = pendingRequests.slice(indexOfFirstPendingRequest, indexOfLastPendingRequest);
  const totalPendingRequestPages = Math.ceil(pendingRequests.length / entriesPerPage);

  // Map leaveTypeId to leaveTypeName
  const getLeaveTypeName = (leaveTypeId) => {
    const leaveType = leaveTypes.find((lt) => lt.leaveTypeId === Number(leaveTypeId));
    return leaveType ? leaveType.leaveTypeName : "N/A";
  };

  useEffect(() => {
    if (!companyId || !empId || !token) {
      setErrors((prev) => ({ ...prev, leaveTypes: "Missing required session data.", balances: "Missing required session data.", requests: "Missing required session data." }));
      return;
    }
    fetchLeaveTypes();
    fetchLeaveBalances();
    fetchLeaveRequests();
    if (isAdmin) fetchPendingRequests();
  }, [empId, companyId, leaveBalanceYear, leaveRequestFilters, isAdmin, token]);

  return (
    <div className="kpi-360-leavemanagement-section">
      <h2>Leave Management</h2>

      {/* Leave Balances */}
      <div className="kpi-360-leavemanagement-subsection">
        <div className="kpi-360-leavemanagement-header">
          <h3>Leave Balances</h3>
          {isAdmin && (
            <button
              className="kpi-360-leavemanagement-action-btn"
              onClick={() => setShowBalanceForm(true)}
              disabled={loading.form}
            >
              Update Balance
            </button>
          )}
        </div>
        <div className="kpi-360-leavemanagement-filters">
          <input
            type="number"
            value={leaveBalanceYear}
            onChange={(e) => setLeaveBalanceYear(Number(e.target.value))}
            placeholder="Year"
            min="2000"
            max="2099"
            disabled={loading.balances}
          />
        </div>
        {loading.balances ? (
          <p>Loading leave balances...</p>
        ) : errors.balances ? (
          <p className="kpi-360-leavemanagement-error">{errors.balances}</p>
        ) : leaveBalances.length === 0 ? (
          <p>No leave balances found for {leaveBalanceYear}.</p>
        ) : (
          <table className="kpi-360-leavemanagement-table">
            <thead>
              <tr>
                <th>Leave Type</th>
                <th>Year</th>
                <th>Accrued</th>
                <th>Used</th>
                <th>Remaining</th>
              </tr>
            </thead>
            <tbody>
              {leaveBalances.map((lb) => (
                <tr key={lb.leaveBalanceId}>
                  <td>{getLeaveTypeName(lb.leaveTypeId)}</td>
                  <td>{lb.year}</td>
                  <td>{lb.accrued.toFixed(1)}</td>
                  <td>{lb.used.toFixed(1)}</td>
                  <td>{lb.balance.toFixed(1)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      {/* Leave Requests */}
      <div className="kpi-360-leavemanagement-subsection">
        <div className="kpi-360-leavemanagement-header">
          <h3>Leave Requests</h3>
          <button
            className="kpi-360-leavemanagement-action-btn"
            onClick={() => setShowRequestForm(true)}
            disabled={loading.form}
          >
            Add Leave Request
          </button>
        </div>
        <div className="kpi-360-leavemanagement-filters">
          <input
            type="date"
            value={leaveRequestFilters.startDate}
            onChange={(e) => setLeaveRequestFilters((prev) => ({ ...prev, startDate: e.target.value }))}
            placeholder="Start Date"
            disabled={loading.requests}
          />
          <input
            type="date"
            value={leaveRequestFilters.endDate}
            onChange={(e) => setLeaveRequestFilters((prev) => ({ ...prev, endDate: e.target.value }))}
            placeholder="End Date"
            disabled={loading.requests}
          />
        </div>
        {loading.requests ? (
          <p>Loading leave requests...</p>
        ) : errors.requests ? (
          <p className="kpi-360-leavemanagement-error">{errors.requests}</p>
        ) : leaveRequests.length === 0 ? (
          <p>No leave requests found.</p>
        ) : (
          <>
            <table className="kpi-360-leavemanagement-table">
              <thead>
                <tr>
                  <th>Leave Type</th>
                  <th>Start Date</th>
                  <th>End Date</th>
                  <th>Status</th>
                  <th>Applied On</th>
                  <th>Reason</th>
                  <th>Approved By</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {currentLeaveRequests.map((lr) => (
                  <tr key={lr.leaveId}>
                    <td>{getLeaveTypeName(lr.leaveTypeId)}</td>
                    <td>{new Date(lr.startDate).toLocaleDateString("en-CA")}</td>
                    <td>{new Date(lr.endDate).toLocaleDateString("en-CA")}</td>
                    <td className={`kpi-360-leavemanagement-status ${lr.status.toLowerCase()}`}>
                      {lr.status}
                    </td>
                    <td>{new Date(lr.appliedOn).toLocaleDateString("en-CA")}</td>
                    <td>{lr.reason || "N/A"}</td>
                    <td>{lr.approvedByName || lr.approvedById || "N/A"}</td>
                    <td>
                      {lr.status === "PENDING" && (
                        <>
                          {isAdmin && (
                            <>
                              <button
                                title="Approve"
                                onClick={() => handleApproveRequest(lr.leaveId)}
                                className="kpi-360-leavemanagement-approve-btn"
                                disabled={loading.form}
                              >
                                ✅
                              </button>
                              <button
                                title="Reject"
                                onClick={() => handleRejectRequest(lr.leaveId)}
                                className="kpi-360-leavemanagement-reject-btn"
                                disabled={loading.form}
                              >
                                ❌
                              </button>
                            </>
                          )}
                          {(isAdmin || changedByEmpId === lr.employeeId.toString()) && (
                            <button
                              title="Cancel"
                              onClick={() => handleCancelRequest(lr.leaveId)}
                              className="kpi-360-leavemanagement-cancel-btn"
                              disabled={loading.form}
                            >
                              🚫
                            </button>
                          )}
                        </>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
            <div className="kpi-360-leavemanagement-footer">
              <div className="kpi-360-leavemanagement-entries-wrapper">
                <label>Show</label>
                <select
                  value={entriesPerPage}
                  onChange={(e) => {
                    setEntriesPerPage(Number(e.target.value));
                    setLeaveRequestsPage(1);
                  }}
                  className="kpi-360-leavemanagement-entries"
                >
                  <option value={5}>5</option>
                  <option value={10}>10</option>
                  <option value={20}>20</option>
                </select>
                <span>entries</span>
              </div>
              <div className="kpi-360-leavemanagement-pagination">
                {[...Array(totalLeaveRequestPages)].map((_, i) => (
                  <button
                    key={i}
                    onClick={() => setLeaveRequestsPage(i + 1)}
                    className={`kpi-360-leavemanagement-page-btn ${leaveRequestsPage === i + 1 ? "active" : ""}`}
                  >
                    {i + 1}
                  </button>
                ))}
              </div>
            </div>
          </>
        )}
      </div>

      {/* Admin: Pending Leave Requests */}
      {isAdmin && (
        <div className="kpi-360-leavemanagement-subsection">
          <div className="kpi-360-leavemanagement-header">
            <h3>Pending Leave Requests (Company-Wide)</h3>
          </div>
          {loading.pending ? (
            <p>Loading pending leave requests...</p>
          ) : errors.pending ? (
            <p className="kpi-360-leavemanagement-error">{errors.pending}</p>
          ) : pendingRequests.length === 0 ? (
            <p>No pending leave requests found.</p>
          ) : (
            <>
              <table className="kpi-360-leavemanagement-table">
                <thead>
                  <tr>
                    <th>Employee</th>
                    <th>Leave Type</th>
                    <th>Start Date</th>
                    <th>End Date</th>
                    <th>Reason</th>
                    <th>Applied On</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {currentPendingRequests.map((pr) => (
                    <tr key={pr.leaveId}>
                      <td>{pr.employeeName || `Employee ${pr.employeeId}`}</td>
                      <td>{getLeaveTypeName(pr.leaveTypeId)}</td>
                      <td>{new Date(pr.startDate).toLocaleDateString("en-CA")}</td>
                      <td>{new Date(pr.endDate).toLocaleDateString("en-CA")}</td>
                      <td>{pr.reason || "N/A"}</td>
                      <td>{new Date(pr.appliedOn).toLocaleDateString("en-CA")}</td>
                      <td>
                        <button
                          title="Approve"
                          onClick={() => handleApproveRequest(pr.leaveId)}
                          className="kpi-360-leavemanagement-approve-btn"
                          disabled={loading.form}
                        >
                          ✅
                        </button>
                        <button
                          title="Reject"
                          onClick={() => handleRejectRequest(pr.leaveId)}
                          className="kpi-360-leavemanagement-reject-btn"
                          disabled={loading.form}
                        >
                          ❌
                        </button>
                        <button
                          title="Cancel"
                          onClick={() => handleCancelRequest(pr.leaveId)}
                          className="kpi-360-leavemanagement-cancel-btn"
                          disabled={loading.form}
                        >
                          🚫
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
              <div className="kpi-360-leavemanagement-footer">
                <div className="kpi-360-leavemanagement-entries-wrapper">
                  <label>Show</label>
                  <select
                    value={entriesPerPage}
                    onChange={(e) => {
                      setEntriesPerPage(Number(e.target.value));
                      setPendingRequestsPage(1);
                    }}
                    className="kpi-360-leavemanagement-entries"
                  >
                    <option value={5}>5</option>
                    <option value={10}>10</option>
                    <option value={20}>20</option>
                  </select>
                  <span>entries</span>
                </div>
                <div className="kpi-360-leavemanagement-pagination">
                  {[...Array(totalPendingRequestPages)].map((_, i) => (
                    <button
                      key={i}
                      onClick={() => setPendingRequestsPage(i + 1)}
                      className={`kpi-360-leavemanagement-page-btn ${pendingRequestsPage === i + 1 ? "active" : ""}`}
                    >
                      {i + 1}
                    </button>
                  ))}
                </div>
              </div>
            </>
          )}
        </div>
      )}

      {/* Update Balance Form */}
      {showBalanceForm && isAdmin && (
        <div className="kpi-360-leavemanagement-form-overlay">
          <div className="kpi-360-leavemanagement-form-box">
            <h2>Update Leave Balance</h2>
            {errors.form && <p className="kpi-360-leavemanagement-error">{errors.form}</p>}
            <form onSubmit={handleUpdateBalance}>
              <div className="kpi-360-leavemanagement-field">
                <label>Leave Type</label>
                <select
                  name="leaveTypeId"
                  value={balanceFormData.leaveTypeId}
                  onChange={handleBalanceFormChange}
                  required
                  disabled={loading.form || loading.leaveTypes}
                >
                  <option value="">Select Leave Type</option>
                  {leaveTypes.map((lt) => (
                    <option key={lt.leaveTypeId} value={lt.leaveTypeId}>
                      {lt.leaveTypeName}
                    </option>
                  ))}
                </select>
              </div>
              <div className="kpi-360-leavemanagement-field">
                <label>Year</label>
                <input
                  type="number"
                  name="year"
                  value={balanceFormData.year}
                  onChange={handleBalanceFormChange}
                  min="2000"
                  max="2099"
                  required
                  disabled={loading.form}
                />
              </div>
              <div className="kpi-360-leavemanagement-field">
                <label>Balance (days)</label>
                <input
                  type="number"
                  name="balance"
                  value={balanceFormData.balance}
                  onChange={handleBalanceFormChange}
                  step="0.5"
                  min="0"
                  required
                  disabled={loading.form}
                />
              </div>
              <div className="kpi-360-leavemanagement-field">
                <label>Accrued (days)</label>
                <input
                  type="number"
                  name="accrued"
                  value={balanceFormData.accrued}
                  onChange={handleBalanceFormChange}
                  step="0.5"
                  min="0"
                  required
                  disabled={loading.form}
                />
              </div>
              <div className="kpi-360-leavemanagement-field">
                <label>Used (days)</label>
                <input
                  type="number"
                  name="used"
                  value={balanceFormData.used}
                  onChange={handleBalanceFormChange}
                  step="0.5"
                  min="0"
                  required
                  disabled={loading.form}
                />
              </div>
              <div className="kpi-360-leavemanagement-actions">
                <button
                  type="button"
                  onClick={() => {
                    setShowBalanceForm(false);
                    setBalanceFormData({
                      leaveTypeId: "",
                      year: new Date().getFullYear(),
                      balance: "",
                      accrued: "",
                      used: "",
                    });
                    setErrors((prev) => ({ ...prev, form: null }));
                  }}
                  className="kpi-360-leavemanagement-cancel-btn"
                  disabled={loading.form}
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="kpi-360-leavemanagement-save-btn"
                  disabled={loading.form}
                >
                  {loading.form ? "Saving..." : "Save"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Add Leave Request Form */}
      {showRequestForm && (
        <div className="kpi-360-leavemanagement-form-overlay">
          <div className="kpi-360-leavemanagement-form-box">
            <h2>Add Leave Request</h2>
            {errors.form && <p className="kpi-360-leavemanagement-error">{errors.form}</p>}
            <form onSubmit={handleAddRequest}>
              <div className="kpi-360-leavemanagement-field">
                <label>Leave Type</label>
                <select
                  name="leaveTypeId"
                  value={requestFormData.leaveTypeId}
                  onChange={handleRequestFormChange}
                  required
                  disabled={loading.form || loading.leaveTypes}
                >
                  <option value="">Select Leave Type</option>
                  {leaveTypes.map((lt) => (
                    <option key={lt.leaveTypeId} value={lt.leaveTypeId}>
                      {lt.leaveTypeName}
                    </option>
                  ))}
                </select>
              </div>
              <div className="kpi-360-leavemanagement-field">
                <label>Start Date</label>
                <input
                  type="date"
                  name="startDate"
                  value={requestFormData.startDate}
                  onChange={handleRequestFormChange}
                  required
                  disabled={loading.form}
                />
              </div>
              <div className="kpi-360-leavemanagement-field">
                <label>End Date</label>
                <input
                  type="date"
                  name="endDate"
                  value={requestFormData.endDate}
                  onChange={handleRequestFormChange}
                  required
                  disabled={loading.form}
                />
              </div>
              <div className="kpi-360-leavemanagement-field">
                <label>Reason</label>
                <textarea
                  name="reason"
                  value={requestFormData.reason}
                  onChange={handleRequestFormChange}
                  rows="4"
                  disabled={loading.form}
                />
              </div>
              <div className="kpi-360-leavemanagement-actions">
                <button
                  type="button"
                  onClick={() => {
                    setShowRequestForm(false);
                    setRequestFormData({
                      leaveTypeId: "",
                      startDate: "",
                      endDate: "",
                      reason: "",
                    });
                    setErrors((prev) => ({ ...prev, form: null }));
                  }}
                  className="kpi-360-leavemanagement-cancel-btn"
                  disabled={loading.form}
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="kpi-360-leavemanagement-save-btn"
                  disabled={loading.form}
                >
                  {loading.form ? "Submitting..." : "Submit"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default LeaveManagement;