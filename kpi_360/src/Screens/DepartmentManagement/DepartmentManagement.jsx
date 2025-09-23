import axios from "axios";
import { useEffect, useState } from "react";
import AlertBox from "../../Components/Alertbox/Alertbox";
import ConformationBox from "../../Components/Confirmationbox/ConformationBox";
import { baseUrl } from "../../Components/StringConstants/CommonScript";
import "./DepartmentManagement.css";

const DepartmentManagement = () => {
  const [departments, setDepartments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  // search + pagination
  const [search, setSearch] = useState("");
  const [currentPage, setCurrentPage] = useState(1);
  const [entriesPerPage, setEntriesPerPage] = useState(5);

  // modal + form
  const [showForm, setShowForm] = useState(false);
  const [formMode, setFormMode] = useState("add"); // add | edit
  const [formData, setFormData] = useState({
    deptName: "",
    deptHeadId: "",
    deptdescription: "",
  });
  const [editDeptId, setEditDeptId] = useState(null);

  // alert + confirm
  const [alert, setAlert] = useState(null);
  const [confirmBox, setConfirmBox] = useState(null);

  const companyId = sessionStorage.getItem("companyId");
  const token = sessionStorage.getItem("accessToken");
  const changedByEmpId = sessionStorage.getItem("empId");

  const fetchDepartments = async () => {
    setLoading(true);
    setError(null);

    if (!companyId || !token) {
      setError("Missing session data. Please log in again.");
      setLoading(false);
      return;
    }

    try {
      const response = await axios.get(
        `${baseUrl}department?companyId=${companyId}`,
        {
          headers: { Authorization: `Bearer ${token}` },
        }
      );
      setDepartments(response.data.departments || []);
    } catch (err) {
      console.error(err);
      setError("Failed to load departments.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchDepartments();
  }, []);

  // form change handler
  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  // Add/Edit Department
  const handleSave = async (e) => {
    e.preventDefault();
    try {
      if (formMode === "add") {
        const payload = {
          deptcompanyId: Number(companyId),
          deptName: formData.deptName,
          deptHeadId: Number(formData.deptHeadId),
          deptdescription: formData.deptdescription,
        };

        await axios.post(
          `${baseUrl}department?changedByEmpId=${changedByEmpId}`,
          payload,
          {
            headers: { Authorization: `Bearer ${token}` },
          }
        );
        setAlert({ title: "Success", message: "Department created successfully." });
      } else if (formMode === "edit" && editDeptId) {
        const deptToEdit = departments.find((d) => d.deptId === editDeptId);

        const payload = {
          deptHeadId: Number(formData.deptHeadId),
          deptName: formData.deptName,
          deptcreatedOn: deptToEdit.deptcreatedOn,
          deptcompanyId: Number(companyId),
          deptdescription: formData.deptdescription,
        };

        await axios.put(
          `${baseUrl}department/${editDeptId}?changedByEmpId=${changedByEmpId}`,
          payload,
          {
            headers: { Authorization: `Bearer ${token}` },
          }
        );
        setAlert({ title: "Success", message: "Department updated successfully." });
      }

      setShowForm(false);
      fetchDepartments();
    } catch (err) {
      console.error(err);
      setAlert({ title: "Error", message: "Failed to save department." });
    }
  };

  // Delete Department
  const handleDelete = (deptId) => {
    setConfirmBox({
      title: "Delete Department",
      message: "Are you sure you want to delete this department?",
      onConfirm: async () => {
        try {
          await axios.delete(
            `${baseUrl}department/${deptId}?changedByEmpId=${changedByEmpId}`,
            {
              headers: { Authorization: `Bearer ${token}` },
            }
          );
          setAlert({ title: "Deleted", message: "Department deleted successfully." });
          fetchDepartments();
        } catch (err) {
          console.error(err);
          setAlert({ title: "Error", message: "Failed to delete department." });
        }
        setConfirmBox(null);
      },
      onCancel: () => setConfirmBox(null),
    });
  };

  // Pagination + Search
  const filteredDepartments = departments.filter((dept) =>
    dept.deptName.toLowerCase().includes(search.toLowerCase())
  );
  const indexOfLast = currentPage * entriesPerPage;
  const indexOfFirst = indexOfLast - entriesPerPage;
  const currentDepartments = filteredDepartments.slice(
    indexOfFirst,
    indexOfLast
  );
  const totalPages = Math.ceil(filteredDepartments.length / entriesPerPage);

  if (loading) {
    return <p className="kpi-360-depart-crud-loading">Loading...</p>;
  }

  if (error) {
    return <p className="kpi-360-depart-crud-error">{error}</p>;
  }

  return (
    <div className="kpi-360-depart-crud-container">
      <div className="kpi-360-depart-crud-header">
        <h1 className="kpi-360-depart-crud-title">Department Management</h1>
        <button
          className="kpi-360-depart-crud-create-btn"
          onClick={() => {
            setFormMode("add");
            setFormData({ deptName: "", deptHeadId: "", deptdescription: "" });
            setShowForm(true);
          }}
        >
          + Create Department
        </button>
      </div>

      {/* Search */}
      <div className="kpi-360-depart-crud-search-wrapper">
        <input
          type="text"
          placeholder="Search Department"
          value={search}
          onChange={(e) => {
            setSearch(e.target.value);
            setCurrentPage(1);
          }}
          className="kpi-360-depart-crud-search"
        />
      </div>

      {/* Table */}
      <div className="kpi-360-depart-crud-table-wrapper">
        <table className="kpi-360-depart-crud-table">
          <thead>
            <tr>
              <th>Department Name</th>
              <th>Description</th>
              <th>Head</th>
              <th>Created On</th>
              <th>Updated On</th>
              <th>Action(s)</th>
            </tr>
          </thead>
          <tbody>
            {currentDepartments.map((dept) => (
              <tr key={dept.deptId}>
                <td>{dept.deptName}</td>
                <td>{dept.deptdescription}</td>
                <td>
                  {dept.deptHead ? (
                    <div className="kpi-360-depart-crud-head">
                      {dept.deptHead.empphoto ? (
                        <img
                          src={baseUrl+dept.deptHead.empphoto}
                          alt={dept.deptHead.empName}
                          className="kpi-360-depart-crud-head-photo"
                        />
                      ) : (
                        <div className="kpi-360-depart-crud-head-placeholder">👤</div>
                      )}
                      <div>
                        <div className="kpi-360-depart-crud-head-name">
                          {dept.deptHead.empName}
                        </div>
                        <div className="kpi-360-depart-crud-head-email">
                          {dept.deptHead.empemail}
                        </div>
                      </div>
                    </div>
                  ) : (
                    <span className="kpi-360-depart-crud-na">N/A</span>
                  )}
                </td>

                <td>{new Date(dept.deptcreatedOn).toLocaleDateString()}</td>
                <td>{new Date(dept.deptupdatedOn).toLocaleDateString()}</td>
                <td className="kpi-360-depart-crud-actions">
                  <button
                    title="Edit"
                    onClick={() => {
                      setFormMode("edit");
                      setEditDeptId(dept.deptId);
                      setFormData({
                        deptName: dept.deptName,
                        deptHeadId: dept.deptHead?.empId || "",
                        deptdescription: dept.deptdescription,
                      });
                      setShowForm(true);
                    }}
                  >
                    ✏️
                  </button>
                  <button
                    title="Delete"
                    onClick={() => handleDelete(dept.deptId)}
                  >
                    🗑️
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {/* Pagination */}
      <div className="kpi-360-depart-crud-footer">
        <div className="kpi-360-depart-crud-entries-wrapper">
          <label>Show</label>
          <select
            value={entriesPerPage}
            onChange={(e) => {
              setEntriesPerPage(Number(e.target.value));
              setCurrentPage(1);
            }}
            className="kpi-360-depart-crud-entries"
          >
            <option value={5}>5</option>
            <option value={10}>10</option>
            <option value={20}>20</option>
          </select>
          <span>entries</span>
        </div>
        <div className="kpi-360-depart-crud-pagination">
          {[...Array(totalPages)].map((_, index) => (
            <button
              key={index}
              onClick={() => setCurrentPage(index + 1)}
              className={`kpi-360-depart-crud-page-btn ${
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
        <div className="kpi-360-depart-crud-form-overlay">
          <div className="kpi-360-depart-crud-form-box">
            <h2>{formMode === "add" ? "Add Department" : "Edit Department"}</h2>
            <form onSubmit={handleSave}>
              <div className="kpi-360-depart-crud-field">
                <label>Department Name</label>
                <input
                  type="text"
                  name="deptName"
                  value={formData.deptName}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="kpi-360-depart-crud-field">
                <label>Head ID</label>
                <input
                  type="number"
                  name="deptHeadId"
                  value={formData.deptHeadId}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="kpi-360-depart-crud-field">
                <label>Description</label>
                <textarea
                  name="deptdescription"
                  value={formData.deptdescription}
                  onChange={handleChange}
                />
              </div>
              <div className="kpi-360-depart-crud-actions">
                <button
                  type="button"
                  onClick={() => setShowForm(false)}
                  className="kpi-360-depart-crud-cancel-btn"
                >
                  Cancel
                </button>
                <button type="submit" className="kpi-360-depart-crud-save-btn">
                  Save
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

export default DepartmentManagement;
