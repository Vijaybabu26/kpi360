import axios from "axios";
import { useEffect, useState } from "react";
import AlertBox from "../../Components/Alertbox/Alertbox";
import ConformationBox from "../../Components/Confirmationbox/ConformationBox";
import { baseUrl } from "../../Components/StringConstants/CommonScript";
import "./LeaveTypeManagement.css";

const LeaveTypeManagement = () => {
  const [leaveTypes, setLeaveTypes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  // Search + Pagination
  const [search, setSearch] = useState("");
  const [currentPage, setCurrentPage] = useState(1);
  const [entriesPerPage, setEntriesPerPage] = useState(5);
  const [includeInactive, setIncludeInactive] = useState(false);

  // Modal + Form
  const [showForm, setShowForm] = useState(false);
  const [formMode, setFormMode] = useState("add"); // add | edit
  const [formData, setFormData] = useState({
    leaveTypeName: "",
    description: "",
    active: true,
  });
  const [editLeaveTypeId, setEditLeaveTypeId] = useState(null);

  // Alert + Confirm
  const [alert, setAlert] = useState(null);
  const [confirmBox, setConfirmBox] = useState(null);

  const companyId = sessionStorage.getItem("companyId");
  const token = sessionStorage.getItem("accessToken");
  const changedByEmpId = sessionStorage.getItem("empId");

  const fetchLeaveTypes = async () => {
    setLoading(true);
    setError(null);

    if (!companyId || !token || !changedByEmpId) {
      setError("Missing session data. Please log in again.");
      setLoading(false);
      return;
    }

    try {
      const response = await axios.get(
        `${baseUrl}leave-types/company/${companyId}`,
        {
          headers: { Authorization: `Bearer ${token}` },
        }
      );
      setLeaveTypes(response.data || []);
    } catch (err) {
      console.error("Error fetching leave types:", err);
      setError(
        err.response?.data?.message || "Failed to load leave types. Please try again."
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchLeaveTypes();
  }, [includeInactive]);

  // Form change handler
  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]: type === "checkbox" ? checked : value,
    }));
  };

  // Add/Edit Leave Type
  const handleSave = async (e) => {
    e.preventDefault();
    try {
      if (formMode === "add") {
        const payload = {
          leaveTypeName: formData.leaveTypeName,
          description: formData.description,
        };

        await axios.post(
          `${baseUrl}leave-types/company/${companyId}?changedByEmpId=${changedByEmpId}`,
          payload,
          {
            headers: { Authorization: `Bearer ${token}` },
          }
        );
        setAlert({ title: "Success", message: "Leave type created successfully." });
      } else if (formMode === "edit" && editLeaveTypeId) {
        const payload = {
          leaveTypeName: formData.leaveTypeName,
          description: formData.description,
          active: formData.active,
        };

        await axios.put(
          `${baseUrl}leave-types/${editLeaveTypeId}/company/${companyId}?changedByEmpId=${changedByEmpId}`,
          payload,
          {
            headers: { Authorization: `Bearer ${token}` },
          }
        );
        setAlert({ title: "Success", message: "Leave type updated successfully." });
      }

      setShowForm(false);
      fetchLeaveTypes();
    } catch (err) {
      console.error("Error saving leave type:", err);
      setAlert({
        title: "Error",
        message:
          err.response?.data?.message ||
          "Failed to save leave type. Please check your permissions or input data.",
      });
    }
  };

  // Delete Leave Type
  const handleDelete = (leaveTypeId) => {
    setConfirmBox({
      title: "Delete Leave Type",
      message: "Are you sure you want to delete this leave type? This action cannot be undone.",
      onConfirm: async () => {
        try {
          await axios.delete(
            `${baseUrl}leave-types/${leaveTypeId}/company/${companyId}?changedByEmpId=${changedByEmpId}`,
            {
              headers: { Authorization: `Bearer ${token}` },
            }
          );
          setAlert({ title: "Success", message: "Leave type deleted successfully." });
          fetchLeaveTypes();
        } catch (err) {
          console.error("Error deleting leave type:", err);
          setAlert({
            title: "Error",
            message:
              err.response?.data?.message || "Failed to delete leave type. Please try again.",
          });
        }
        setConfirmBox(null);
      },
      onCancel: () => setConfirmBox(null),
    });
  };

  // Toggle Include Inactive
  const toggleIncludeInactive = () => {
    setIncludeInactive(!includeInactive);
    setCurrentPage(1);
  };

  // Pagination + Search
  const filteredLeaveTypes = leaveTypes.filter(
    (leaveType) =>
      leaveType.leaveTypeName.toLowerCase().includes(search.toLowerCase()) ||
      (leaveType.description &&
        leaveType.description.toLowerCase().includes(search.toLowerCase()))
  );
  const indexOfLast = currentPage * entriesPerPage;
  const indexOfFirst = indexOfLast - entriesPerPage;
  const currentLeaveTypes = filteredLeaveTypes.slice(indexOfFirst, indexOfLast);
  const totalPages = Math.ceil(filteredLeaveTypes.length / entriesPerPage);

  if (loading) {
    return <p className="kpi-360-leave-crud-loading">Loading...</p>;
  }

  if (error) {
    return <p className="kpi-360-leave-crud-error">{error}</p>;
  }

  return (
    <div className="kpi-360-leave-crud-container">
      <div className="kpi-360-leave-crud-header">
        <h1 className="kpi-360-leave-crud-title">Leave Type Management</h1>
        <button
          className="kpi-360-leave-crud-create-btn"
          onClick={() => {
            setFormMode("add");
            setFormData({
              leaveTypeName: "",
              description: "",
              active: true,
            });
            setShowForm(true);
          }}
        >
          + Create Leave Type
        </button>
      </div>

      {/* Search & Filter */}
      <div className="kpi-360-leave-crud-search-filter-wrapper">
        <input
          type="text"
          placeholder="Search Leave Type..."
          value={search}
          onChange={(e) => {
            setSearch(e.target.value);
            setCurrentPage(1);
          }}
          className="kpi-360-leave-crud-search"
        />
        <label className="kpi-360-leave-crud-toggle-label">
          <input
            type="checkbox"
            checked={includeInactive}
            onChange={toggleIncludeInactive}
            className="kpi-360-leave-crud-toggle"
          />
          <span className="kpi-360-leave-crud-toggle-slider"></span>
          Include Inactive
        </label>
      </div>

      {/* Table */}
      <div className="kpi-360-leave-crud-table-wrapper">
        <table className="kpi-360-leave-crud-table">
          <thead>
            <tr>
              <th>Leave Type Name</th>
              <th>Description</th>
              <th>Status</th>
              <th>Created On</th>
              <th>Updated On</th>
              <th>Action(s)</th>
            </tr>
          </thead>
          <tbody>
            {currentLeaveTypes.map((leaveType) => (
              <tr
                key={leaveType.leaveTypeId}
                className={leaveType.active ? "" : "kpi-360-leave-crud-inactive-row"}
              >
                <td>{leaveType.leaveTypeName}</td>
                <td>{leaveType.description || "N/A"}</td>
                <td>
                  <span
                    className={`kpi-360-leave-crud-status ${
                      leaveType.active ? "active" : "inactive"
                    }`}
                  >
                    {leaveType.active ? "Active" : "Inactive"}
                  </span>
                </td>
                <td>{new Date(leaveType.createdOn).toLocaleDateString()}</td>
                <td>{new Date(leaveType.updatedOn).toLocaleDateString()}</td>
                <td className="kpi-360-leave-crud-actions">
                  <button
                    title="Edit"
                    onClick={() => {
                      setFormMode("edit");
                      setEditLeaveTypeId(leaveType.leaveTypeId);
                      setFormData({
                        leaveTypeName: leaveType.leaveTypeName,
                        description: leaveType.description || "",
                        active: leaveType.active,
                      });
                      setShowForm(true);
                    }}
                    className="kpi-360-leave-crud-edit-btn"
                  >
                    ✏️
                  </button>
                  <button
                    title="Delete"
                    onClick={() => handleDelete(leaveType.leaveTypeId)}
                    className="kpi-360-leave-crud-delete-btn"
                    disabled={!leaveType.active}
                  >
                    🗑️
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {currentLeaveTypes.length === 0 && (
          <div className="kpi-360-leave-crud-empty-state">
            <p>
              No leave types found. {search && "Try adjusting your search or filter."}
            </p>
          </div>
        )}
      </div>

      {/* Pagination */}
      <div className="kpi-360-leave-crud-footer">
        <div className="kpi-360-leave-crud-entries-wrapper">
          <label>Show</label>
          <select
            value={entriesPerPage}
            onChange={(e) => {
              setEntriesPerPage(Number(e.target.value));
              setCurrentPage(1);
            }}
            className="kpi-360-leave-crud-entries"
          >
            <option value={5}>5</option>
            <option value={10}>10</option>
            <option value={20}>20</option>
          </select>
          <span>entries</span>
        </div>
        <div className="kpi-360-leave-crud-pagination">
          {[...Array(totalPages)].map((_, index) => (
            <button
              key={index}
              onClick={() => setCurrentPage(index + 1)}
              className={`kpi-360-leave-crud-page-btn ${
                currentPage === index + 1 ? "active" : ""
              }`}
            >
              {index + 1}
            </button>
          ))}
        </div>
      </div>

      {/* Add/Edit Form */}
      {showForm && (
        <div className="kpi-360-leave-crud-form-overlay">
          <div className="kpi-360-leave-crud-form-box">
            <h2>{formMode === "add" ? "Add Leave Type" : "Edit Leave Type"}</h2>
            <form onSubmit={handleSave}>
              <div className="kpi-360-leave-crud-field">
                <label htmlFor="leaveTypeName">Leave Type Name *</label>
                <input
                  id="leaveTypeName"
                  type="text"
                  name="leaveTypeName"
                  value={formData.leaveTypeName}
                  onChange={handleChange}
                  placeholder="e.g., Annual Leave"
                  required
                  maxLength={100}
                />
              </div>
              <div className="kpi-360-leave-crud-field">
                <label htmlFor="description">Description</label>
                <textarea
                  id="description"
                  name="description"
                  value={formData.description}
                  onChange={handleChange}
                  placeholder="Brief description of the leave type..."
                  maxLength={300}
                  rows={3}
                />
              </div>
              {formMode === "edit" && (
                <div className="kpi-360-leave-crud-field">
                  <label className="kpi-360-leave-crud-checkbox-label">
                    <input
                      type="checkbox"
                      name="active"
                      checked={formData.active}
                      onChange={handleChange}
                    />
                    <span className="kpi-360-leave-crud-checkbox-custom"></span>
                    Active
                  </label>
                </div>
              )}
              <div className="kpi-360-leave-crud-actions">
                <button
                  type="button"
                  onClick={() => setShowForm(false)}
                  className="kpi-360-leave-crud-cancel-btn"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="kpi-360-leave-crud-save-btn"
                >
                  {formMode === "add" ? "Create" : "Update"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Alert + Confirmation */}
      {alert && (
        <AlertBox
          title={alert.title}
          message={alert.message}
          onClose={() => setAlert(null)}
        />
      )}
      {confirmBox && (
        <ConformationBox
          title={confirmBox.title}
          message={confirmBox.message}
          onConfirm={confirmBox.onConfirm}
          onCancel={confirmBox.onCancel}
        />
      )}
    </div>
  );
};

export default LeaveTypeManagement;