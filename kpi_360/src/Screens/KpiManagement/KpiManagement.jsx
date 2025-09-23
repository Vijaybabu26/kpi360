import axios from "axios";
import { useEffect, useState } from "react";
import AlertBox from "../../Components/Alertbox/Alertbox";
import ConformationBox from "../../Components/Confirmationbox/ConformationBox";
import { baseUrl } from "../../Components/StringConstants/CommonScript";
import "./KpiManagement.css";

const KpiManagement = () => {
  const [kpis, setKpis] = useState([]);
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
    kpiName: "",
    kpicategory: "",
    kpidescription: "",
    kpiformula: "",
    kpiweightage: "",
    kpiisActive: true,
    kpicompanyId: "",
  });
  const [editKpiId, setEditKpiId] = useState(null);

  // alert + confirm
  const [alert, setAlert] = useState(null);
  const [confirmBox, setConfirmBox] = useState(null);

  const companyId = sessionStorage.getItem("companyId");
  const token = sessionStorage.getItem("accessToken");
  const changedByEmpId = sessionStorage.getItem("empId");

  const fetchKpis = async () => {
    setLoading(true);
    setError(null);

    if (!companyId || !token) {
      setError("Missing session data. Please log in again.");
      setLoading(false);
      return;
    }

    try {
      const response = await axios.get(`${baseUrl}kpi?companyId=${companyId}`, {
        headers: { Authorization: `Bearer ${token}` },
      });
      setKpis(response.data.kpis || []);
    } catch (err) {
      console.error(err);
      setError("Failed to load KPIs.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchKpis();
  }, []);

  // form change handler
  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]: type === "checkbox" ? checked : value,
    }));
  };

  // Add/Edit KPI
  const handleSave = async (e) => {
    e.preventDefault();
    try {
      const payload = {
        kpicompany: { companyId: Number(companyId) },
        kpiName: formData.kpiName,
        kpicategory: formData.kpicategory,
        kpidescription: formData.kpidescription,
        kpiformula: formData.kpiformula,
        kpiweightage: Number(formData.kpiweightage),
        kpiisActive: formData.kpiisActive,
      };

      if (formMode === "add") {
        await axios.post(`${baseUrl}kpi?changedByEmpId=${changedByEmpId}`, payload, {
          headers: { Authorization: `Bearer ${token}` },
        });
        setAlert({ title: "Success", message: "KPI created successfully." });
      } else if (formMode === "edit" && editKpiId) {
        const kpiToEdit = kpis.find((k) => k.kpiId === editKpiId);
        payload.kpiupdatedOn = kpiToEdit.kpiupdatedOn;

        await axios.put(`${baseUrl}kpi/${editKpiId}?changedByEmpId=${changedByEmpId}`, payload, {
          headers: { Authorization: `Bearer ${token}` },
        });
        setAlert({ title: "Success", message: "KPI updated successfully." });
      }

      setShowForm(false);
      fetchKpis();
    } catch (err) {
      console.error(err);
      setAlert({ title: "Error", message: "Failed to save KPI." });
    }
  };

  // Delete KPI
  const handleDelete = (kpiId) => {
    setConfirmBox({
      title: "Delete KPI",
      message: "Are you sure you want to delete this KPI?",
      onConfirm: async () => {
        try {
          await axios.delete(`${baseUrl}kpi/${kpiId}?changedByEmpId=${changedByEmpId}`, {
            headers: { Authorization: `Bearer ${token}` },
          });
          setAlert({ title: "Deleted", message: "KPI deleted successfully." });
          fetchKpis();
        } catch (err) {
          console.error(err);
          setAlert({ title: "Error", message: "Failed to delete KPI." });
        }
        setConfirmBox(null);
      },
      onCancel: () => setConfirmBox(null),
    });
  };

  // Pagination + Search
  const filteredKpis = kpis.filter((kpi) =>
    kpi.kpiName.toLowerCase().includes(search.toLowerCase())
  );
  const indexOfLast = currentPage * entriesPerPage;
  const indexOfFirst = indexOfLast - entriesPerPage;
  const currentKpis = filteredKpis.slice(indexOfFirst, indexOfLast);
  const totalPages = Math.ceil(filteredKpis.length / entriesPerPage);

  if (loading) return <p className="kpi-360-kpimaster-loading">Loading...</p>;
  if (error) return <p className="kpi-360-kpimaster-error">{error}</p>;

  return (
    <div className="kpi-360-kpimaster-container">
      <div className="kpi-360-kpimaster-header">
        <h1 className="kpi-360-kpimaster-title">KPI Management</h1>
        <button
          className="kpi-360-kpimaster-create-btn"
          onClick={() => {
            setFormMode("add");
            setFormData({
              kpiName: "",
              kpicategory: "",
              kpidescription: "",
              kpiformula: "",
              kpiweightage: "",
              kpiisActive: true,
            });
            setShowForm(true);
          }}
        >
          + Create KPI
        </button>
      </div>

      {/* Search */}
      <div className="kpi-360-kpimaster-search-wrapper">
        <input
          type="text"
          placeholder="Search KPI"
          value={search}
          onChange={(e) => {
            setSearch(e.target.value);
            setCurrentPage(1);
          }}
          className="kpi-360-kpimaster-search"
        />
      </div>

      {/* Table */}
      <div className="kpi-360-kpimaster-table-wrapper">
        <table className="kpi-360-kpimaster-table">
          <thead>
            <tr>
              <th>KPI Name</th>
              <th>Category</th>
              <th>Description</th>
              <th>Formula</th>
              <th>Weightage</th>
              <th>Active</th>
              <th>Created On</th>
              <th>Updated On</th>
              <th>Action(s)</th>
            </tr>
          </thead>
          <tbody>
            {currentKpis.map((kpi) => (
              <tr key={kpi.kpiId}>
                <td>{kpi.kpiName}</td>
                <td>{kpi.kpicategory}</td>
                <td>{kpi.kpidescription}</td>
                <td>{kpi.kpiformula}</td>
                <td>{kpi.kpiweightage}</td>
                <td>{kpi.kpiisActive ? "Yes" : "No"}</td>
                <td>{new Date(kpi.kpicreatedOn).toLocaleDateString()}</td>
                <td>{new Date(kpi.kpiupdatedOn).toLocaleDateString()}</td>
                <td className="kpi-360-kpimaster-actions">
                  <button
                    title="Edit"
                    onClick={() => {
                      setFormMode("edit");
                      setEditKpiId(kpi.kpiId);
                      setFormData({
                        kpiName: kpi.kpiName,
                        kpicategory: kpi.kpicategory,
                        kpidescription: kpi.kpidescription,
                        kpiformula: kpi.kpiformula,
                        kpiweightage: kpi.kpiweightage,
                        kpiisActive: kpi.kpiisActive,
                      });
                      setShowForm(true);
                    }}
                  >
                    ✏️
                  </button>
                  <button title="Delete" onClick={() => handleDelete(kpi.kpiId)}>
                    🗑️
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {/* Pagination */}
      <div className="kpi-360-kpimaster-footer">
        <div className="kpi-360-kpimaster-entries-wrapper">
          <label>Show</label>
          <select
            value={entriesPerPage}
            onChange={(e) => {
              setEntriesPerPage(Number(e.target.value));
              setCurrentPage(1);
            }}
            className="kpi-360-kpimaster-entries"
          >
            <option value={5}>5</option>
            <option value={10}>10</option>
            <option value={20}>20</option>
          </select>
          <span>entries</span>
        </div>
        <div className="kpi-360-kpimaster-pagination">
          {[...Array(totalPages)].map((_, index) => (
            <button
              key={index}
              onClick={() => setCurrentPage(index + 1)}
              className={`kpi-360-kpimaster-page-btn ${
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
        <div className="kpi-360-kpimaster-form-overlay">
          <div className="kpi-360-kpimaster-form-box">
            <h2>{formMode === "add" ? "Add KPI" : "Edit KPI"}</h2>
            <form onSubmit={handleSave}>
              <div className="kpi-360-kpimaster-field">
                <label>KPI Name</label>
                <input
                  type="text"
                  name="kpiName"
                  value={formData.kpiName}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="kpi-360-kpimaster-field">
                <label>Category</label>
                <input
                  type="text"
                  name="kpicategory"
                  value={formData.kpicategory}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="kpi-360-kpimaster-field">
                <label>Description</label>
                <textarea
                  name="kpidescription"
                  value={formData.kpidescription}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="kpi-360-kpimaster-field">
                <label>Formula</label>
                <input
                  type="text"
                  name="kpiformula"
                  value={formData.kpiformula}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="kpi-360-kpimaster-field">
                <label>Weightage</label>
                <input
                  type="number"
                  name="kpiweightage"
                  value={formData.kpiweightage}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="kpi-360-kpimaster-field">
                <label>
                  <input
                    type="checkbox"
                    name="kpiisActive"
                    checked={formData.kpiisActive}
                    onChange={handleChange}
                  />
                  Active
                </label>
              </div>
              <div className="kpi-360-kpimaster-actions">
                <button
                  type="button"
                  onClick={() => setShowForm(false)}
                  className="kpi-360-kpimaster-cancel-btn"
                >
                  Cancel
                </button>
                <button type="submit" className="kpi-360-kpimaster-save-btn">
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

export default KpiManagement;
