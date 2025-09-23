import axios from "axios";
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import AlertBox from "../../Components/Alertbox/Alertbox";
import ConfirmationBox from "../../Components/Confirmationbox/ConformationBox";
import { baseUrl } from "../../Components/StringConstants/CommonScript";
import "./EmployeeList.css";

const EmployeeList = () => {
  const [employees, setEmployees] = useState([]);
  const [departments, setDepartments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  // search + pagination
  const [search, setSearch] = useState("");
  const [currentPage, setCurrentPage] = useState(1);
  const [entriesPerPage, setEntriesPerPage] = useState(5);
  const [filterDept, setFilterDept] = useState("");

  // modal + form
  const [showForm, setShowForm] = useState(false);
  const [formMode, setFormMode] = useState("add");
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

  // alert + confirm
  const [alert, setAlert] = useState(null);
  const [confirmBox, setConfirmBox] = useState(null);

  const companyId = sessionStorage.getItem("companyId");
  const token = sessionStorage.getItem("accessToken");
  const changedByEmpId = sessionStorage.getItem("empId");
  const navigate = useNavigate();

  // Fetch employees
  const fetchEmployees = async () => {
    if (!companyId || !token) return;
    setLoading(true);
    setError(null);

    try {
      let url = `${baseUrl}employee?companyId=${companyId}`;
      if (search) url += `&searchKeyword=${search}`;
      if (filterDept) url += `&departmentId=${filterDept}`;

      const response = await axios.get(url, {
        headers: { Authorization: `Bearer ${token}` },
      });

      // Filter out the employee whose empId matches the one in sessionStorage
      const employeesWithPhotoUrls = (response.data.employees || [])
        .filter(emp => emp.empId !== Number(changedByEmpId))
        .map(emp => ({
          ...emp,
          empprofilePhoto: emp.empprofilePhoto ? `${baseUrl}${emp.empprofilePhoto}` : null,
        }));

      setEmployees(employeesWithPhotoUrls);
    } catch (err) {
      setError("Failed to load employees.");
    } finally {
      setLoading(false);
    }
  };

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

  // Debounce search
  useEffect(() => {
    const timer = setTimeout(() => {
      fetchEmployees();
    }, 500);
    return () => clearTimeout(timer);
  }, [search, filterDept, companyId, token]);

  useEffect(() => {
    fetchDepartments();
    fetchEmployees();
  }, []);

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

  // Add/Edit Employee
  const handleSave = async (e) => {
    e.preventDefault();

    if (!changedByEmpId) {
      setAlert({ title: "Error", message: "User session expired. Please log in again." });
      return;
    }

    try {
      const payload = new FormData();
      let response;

      if (formMode === "add") {
        const employeeData = {
          ...formData,
          empcompanyId: Number(companyId),
          empdepartmentId: formData.empdepartmentId ? Number(formData.empdepartmentId) : null,
          emppasswordHash: "kpi360vijay",
        };
        payload.append("employeeData", JSON.stringify(employeeData));
        if (formData.empprofilePhotoFile) payload.append("empprofilePhoto", formData.empprofilePhotoFile);

        response = await axios.post(`${baseUrl}employee?changedByEmpId=${changedByEmpId}`, payload, {
          headers: { Authorization: `Bearer ${token}` },
        });
      } else if (formMode === "edit" && editEmpId) {
        const employeeData = {
          ...formData,
          empdepartmentId: formData.empdepartmentId ? Number(formData.empdepartmentId) : null,
        };
        payload.append("employeeData", JSON.stringify(employeeData));
        if (formData.empprofilePhotoFile) payload.append("empprofilePhoto", formData.empprofilePhotoFile);

        response = await axios.put(`${baseUrl}employee/${editEmpId}?changedByEmpId=${changedByEmpId}`, payload, {
          headers: { Authorization: `Bearer ${token}` },
        });
      }

      setAlert({ title: "Success", message: response.data.message || "Employee saved successfully." });
      setShowForm(false);
      setFormData({ empName: "", empdesignation: "", empemail: "", empphone: "", empdepartmentId: "", empType: "FULL_TIME", empprofilePhotoFile: null, empisActive: true });
      setPhotoPreview(null);
      fetchEmployees();
    } catch (err) {
      setAlert({ title: "Error", message: err.response?.data?.message || "Failed to save employee." });
    }
  };

  // Navigate to employee details page
  const handleRowClick = (empId) => {
    navigate(`/employee/${empId}`);
  };

  // Pagination
  const indexOfLast = currentPage * entriesPerPage;
  const indexOfFirst = indexOfLast - entriesPerPage;
  const currentEmployees = employees.slice(indexOfFirst, indexOfLast);
  const totalPages = Math.ceil(employees.length / entriesPerPage);

  if (loading) return <p className="kpi-360-employeelist-crud-loading">Loading...</p>;
  if (error) return <p className="kpi-360-employeelist-crud-error">{error}</p>;

  return (
    <div className="kpi-360-employeelist-crud-container">
      {/* Header */}
      <div className="kpi-360-employeelist-crud-header">
        <h1 className="kpi-360-employeelist-crud-title">Employee Management</h1>
        <button
          className="kpi-360-employeelist-crud-create-btn"
          onClick={() => {
            setFormMode("add");
            setFormData({ empName: "", empdesignation: "", empemail: "", empphone: "", empdepartmentId: "", empType: "FULL_TIME", empprofilePhotoFile: null, empisActive: true });
            setCurrentPhoto(null);
            setPhotoPreview(null);
            setShowForm(true);
          }}
        >
          + Create Employee
        </button>
      </div>

      {/* Controls */}
      <div className="kpi-360-employeelist-crud-controls">
        <input
          type="text"
          placeholder="Search employees..."
          value={search}
          onChange={(e) => { setSearch(e.target.value); setCurrentPage(1); }}
          className="kpi-360-employeelist-crud-search"
        />
        <select
          value={filterDept}
          onChange={(e) => { setFilterDept(e.target.value); setCurrentPage(1); }}
          className="kpi-360-employeelist-crud-filter"
        >
          <option value="">All Departments</option>
          {departments.map((dept) => (
            <option key={dept.deptId} value={dept.deptId}>{dept.deptName}</option>
          ))}
        </select>
      </div>

      {/* Table */}
      <div className="kpi-360-employeelist-crud-table-wrapper">
        <table className="kpi-360-employeelist-crud-table">
          <thead>
            <tr>
              <th>Employee</th>
              <th>Designation</th>
              <th>Email</th>
              <th>Department</th>
              <th>Joined On</th>
              <th>Status</th>
              <th>Type</th>
              {/* <th>Action(s)</th> */}
            </tr>
          </thead>
          <tbody>
            {currentEmployees.map((emp) => (
              <tr
                key={emp.empId}
                onClick={() => handleRowClick(emp.empId)}
                style={{ cursor: "pointer" }}
              >
                <td>
                  <div className="kpi-360-employeelist-crud-emp-info">
                    {emp.empprofilePhoto ? (
                      <img src={emp.empprofilePhoto} alt={emp.empName} className="kpi-360-employeelist-crud-emp-photo" />
                    ) : (
                      <div className="kpi-360-employeelist-crud-emp-photo-placeholder">
                        {emp.empName?.charAt(0) || "👤"}
                      </div>
                    )}
                    <span>{emp.empName}</span>
                  </div>
                </td>
                <td>{emp.empdesignation}</td>
                <td>{emp.empemail}</td>
                <td>{departments.find((d) => d.deptId === emp.empdepartmentId)?.deptName || "N/A"}</td>
                <td>{new Date(emp.empdateJoined).toLocaleDateString()}</td>
                <td>
                  <span className={`kpi-360-employeelist-crud-status ${emp.empisActive ? "active" : "inactive"}`}>
                    {emp.empisActive ? "Active" : "Inactive"}
                  </span>
                </td>
                <td>{emp.empType}</td>
                {/* <td className="kpi-360-employeelist-crud-actions" onClick={(e) => e.stopPropagation()}>
                  <button
                    title="Edit"
                    onClick={() => handleEdit(emp, setFormMode, setEditEmpId, setFormData, setCurrentPhoto, setPhotoPreview, setShowForm)}
                  >
                    ✏️
                  </button>
                  <button
                    title="Delete"
                    onClick={() => handleDelete(emp.empId, changedByEmpId, token, setConfirmBox, setAlert, fetchEmployees)}
                  >
                    🗑️
                  </button>
                </td> */}
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {/* Pagination */}
      <div className="kpi-360-employeelist-crud-footer">
        <div className="kpi-360-employeelist-crud-entries-wrapper">
          <label>Show</label>
          <select
            value={entriesPerPage}
            onChange={(e) => { setEntriesPerPage(Number(e.target.value)); setCurrentPage(1); }}
            className="kpi-360-employeelist-crud-entries"
          >
            <option value={5}>5</option>
            <option value={10}>10</option>
            <option value={20}>20</option>
          </select>
          <span>entries</span>
        </div>
        <div className="kpi-360-employeelist-crud-pagination">
          {[...Array(totalPages)].map((_, i) => (
            <button
              key={i}
              onClick={() => setCurrentPage(i + 1)}
              className={`kpi-360-employeelist-crud-page-btn ${currentPage === i + 1 ? "active" : ""}`}
            >
              {i + 1}
            </button>
          ))}
        </div>
      </div>

      {/* Add/Edit Form */}
      {showForm && (
        <div className="kpi-360-employeelist-crud-form-overlay">
          <div className="kpi-360-employeelist-crud-form-box">
            <h2>{formMode === "add" ? "Add Employee" : "Edit Employee"}</h2>
            <form onSubmit={handleSave}>
              <div className="kpi-360-employeelist-crud-field">
                <label>Full Name</label>
                <input type="text" name="empName" value={formData.empName} onChange={handleChange} required />
              </div>
              <div className="kpi-360-employeelist-crud-field">
                <label>Designation</label>
                <input type="text" name="empdesignation" value={formData.empdesignation} onChange={handleChange} />
              </div>
              <div className="kpi-360-employeelist-crud-field">
                <label>Email</label>
                <input type="email" name="empemail" value={formData.empemail} onChange={handleChange} required disabled={formMode === "edit"} />
              </div>
              <div className="kpi-360-employeelist-crud-field">
                <label>Phone</label>
                <input type="tel" name="empphone" value={formData.empphone} onChange={handleChange} />
              </div>
              <div className="kpi-360-employeelist-crud-field">
                <label>Department</label>
                <select name="empdepartmentId" value={formData.empdepartmentId} onChange={handleChange}>
                  <option value="">None</option>
                  {departments.map((dept) => (
                    <option key={dept.deptId} value={dept.deptId}>{dept.deptName}</option>
                  ))}
                </select>
              </div>
              <div className="kpi-360-employeelist-crud-field">
                <label>Employee Type</label>
                <select name="empType" value={formData.empType} onChange={handleChange} required>
                  <option value="FULL_TIME">FULL_TIME</option>
                  <option value="PART_TIME">PART_TIME</option>
                  <option value="CONTRACTOR">CONTRACTOR</option>
                </select>
              </div>
              {formMode === "edit" && (
                <div className="kpi-360-employeelist-crud-field">
                  <label>Status</label>
                  <select name="empisActive" value={formData.empisActive} onChange={handleChange}>
                    <option value={true}>Active</option>
                    <option value={false}>Inactive</option>
                  </select>
                </div>
              )}
              <div className="kpi-360-employeelist-crud-field">
                <label>Profile Photo</label>
                <input type="file" name="empprofilePhotoFile" onChange={handleChange} accept="image/*" className="kpi-360-employeelist-crud-file-input" />
                {photoPreview && (
                  <div className="kpi-360-employeelist-crud-photo-preview">
                    <p>Preview</p>
                    <img src={photoPreview} alt="Preview" className="kpi-360-employeelist-crud-preview-img" />
                  </div>
                )}
                {formMode === "edit" && currentPhoto && !photoPreview && (
                  <div className="kpi-360-employeelist-crud-photo-preview">
                    <p>Current Photo</p>
                    <img src={currentPhoto} alt="Current Profile" className="kpi-360-employeelist-crud-preview-img" />
                  </div>
                )}
              </div>
              <div className="kpi-360-employeelist-crud-actions">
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
                  className="kpi-360-employeelist-crud-cancel-btn"
                >
                  Cancel
                </button>
                <button type="submit" className="kpi-360-employeelist-crud-save-btn">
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

export default EmployeeList;
// import axios from "axios";
// import { useEffect, useState } from "react";
// import AlertBox from "../../Components/Alertbox/Alertbox";
// import ConfirmationBox from "../../Components/Confirmationbox/ConformationBox";
// import { baseUrl } from "../../Components/StringConstants/CommonScript";
// import "./EmployeeList.css";

// const EmployeeList = () => {
//   const [employees, setEmployees] = useState([]);
//   const [departments, setDepartments] = useState([]);
//   const [loading, setLoading] = useState(true);
//   const [error, setError] = useState(null);

//   // search + pagination
//   const [search, setSearch] = useState("");
//   const [currentPage, setCurrentPage] = useState(1);
//   const [entriesPerPage, setEntriesPerPage] = useState(5);
//   const [filterDept, setFilterDept] = useState("");

//   // modal + form
//   const [showForm, setShowForm] = useState(false);
//   const [formMode, setFormMode] = useState("add");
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

//   // alert + confirm
//   const [alert, setAlert] = useState(null);
//   const [confirmBox, setConfirmBox] = useState(null);

//   const companyId = sessionStorage.getItem("companyId");
//   const token = sessionStorage.getItem("accessToken");
//   const changedByEmpId = sessionStorage.getItem("empId");

//   // Fetch employees
//   const fetchEmployees = async () => {
//     if (!companyId || !token) return;
//     setLoading(true);
//     setError(null);

//     try {
//       let url = `${baseUrl}employee?companyId=${companyId}`;
//       if (search) url += `&searchKeyword=${search}`;
//       if (filterDept) url += `&departmentId=${filterDept}`;

//       const response = await axios.get(url, {
//         headers: { Authorization: `Bearer ${token}` },
//       });

//       // Filter out the employee whose empId matches the one in sessionStorage
//       const employeesWithPhotoUrls = (response.data.employees || [])
//         .filter(emp => emp.empId !== Number(changedByEmpId))
//         .map(emp => ({
//           ...emp,
//           empprofilePhoto: emp.empprofilePhoto ? `${baseUrl}${emp.empprofilePhoto}` : null,
//         }));

//       setEmployees(employeesWithPhotoUrls);
//     } catch (err) {
//       setError("Failed to load employees.");
//     } finally {
//       setLoading(false);
//     }
//   };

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

//   // Debounce search
//   useEffect(() => {
//     const timer = setTimeout(() => {
//       fetchEmployees();
//     }, 500);
//     return () => clearTimeout(timer);
//   }, [search, filterDept, companyId, token]);

//   useEffect(() => {
//     fetchDepartments();
//     fetchEmployees();
//   }, []);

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

//   // Add/Edit Employee
//   const handleSave = async (e) => {
//     e.preventDefault();

//     if (!changedByEmpId) {
//       setAlert({ title: "Error", message: "User session expired. Please log in again." });
//       return;
//     }

//     try {
//       const payload = new FormData();
//       let response;

//       if (formMode === "add") {
//         const employeeData = {
//           ...formData,
//           empcompanyId: Number(companyId),
//           empdepartmentId: formData.empdepartmentId ? Number(formData.empdepartmentId) : null,
//           emppasswordHash: "kpi360vijay",
//         };
//         payload.append("employeeData", JSON.stringify(employeeData));
//         if (formData.empprofilePhotoFile) payload.append("empprofilePhoto", formData.empprofilePhotoFile);

//         response = await axios.post(`${baseUrl}employee?changedByEmpId=${changedByEmpId}`, payload, {
//           headers: { Authorization: `Bearer ${token}` },
//         });
//       } else if (formMode === "edit" && editEmpId) {
//         const employeeData = {
//           ...formData,
//           empdepartmentId: formData.empdepartmentId ? Number(formData.empdepartmentId) : null,
//         };
//         payload.append("employeeData", JSON.stringify(employeeData));
//         if (formData.empprofilePhotoFile) payload.append("empprofilePhoto", formData.empprofilePhotoFile);

//         response = await axios.put(`${baseUrl}employee/${editEmpId}?changedByEmpId=${changedByEmpId}`, payload, {
//           headers: { Authorization: `Bearer ${token}` },
//         });
//       }

//       setAlert({ title: "Success", message: response.data.message || "Employee saved successfully." });
//       setShowForm(false);
//       setFormData({ empName: "", empdesignation: "", empemail: "", empphone: "", empdepartmentId: "", empType: "FULL_TIME", empprofilePhotoFile: null, empisActive: true });
//       setPhotoPreview(null);
//       fetchEmployees();
//     } catch (err) {
//       setAlert({ title: "Error", message: err.response?.data?.message || "Failed to save employee." });
//     }
//   };

//   // Delete
//   const handleDelete = (empId) => {
//     setConfirmBox({
//       title: "Delete Employee",
//       message: "Are you sure you want to delete this employee?",
//       onConfirm: async () => {
//         try {
//           const response = await axios.delete(`${baseUrl}employee/${empId}?changedByEmpId=${changedByEmpId}`, {
//             headers: { Authorization: `Bearer ${token}` },
//           });
//           setAlert({ title: "Deleted", message: response.data.message || "Employee deleted successfully." });
//           fetchEmployees();
//         } catch (err) {
//           setAlert({ title: "Error", message: err.response?.data?.message || "Failed to delete employee." });
//         }
//         setConfirmBox(null);
//       },
//       onCancel: () => setConfirmBox(null),
//     });
//   };

//   // Pagination
//   const indexOfLast = currentPage * entriesPerPage;
//   const indexOfFirst = indexOfLast - entriesPerPage;
//   const currentEmployees = employees.slice(indexOfFirst, indexOfLast);
//   const totalPages = Math.ceil(employees.length / entriesPerPage);

//   if (loading) return <p className="kpi-360-employeelist-crud-loading">Loading...</p>;
//   if (error) return <p className="kpi-360-employeelist-crud-error">{error}</p>;

//   return (
//     <div className="kpi-360-employeelist-crud-container">
//       {/* Header */}
//       <div className="kpi-360-employeelist-crud-header">
//         <h1 className="kpi-360-employeelist-crud-title">Employee Management</h1>
//         <button
//           className="kpi-360-employeelist-crud-create-btn"
//           onClick={() => {
//             setFormMode("add");
//             setFormData({ empName: "", empdesignation: "", empemail: "", empphone: "", empdepartmentId: "", empType: "FULL_TIME", empprofilePhotoFile: null, empisActive: true });
//             setCurrentPhoto(null);
//             setPhotoPreview(null);
//             setShowForm(true);
//           }}
//         >
//           + Create Employee
//         </button>
//       </div>

//       {/* Controls */}
//       <div className="kpi-360-employeelist-crud-controls">
//         <input
//           type="text"
//           placeholder="Search employees..."
//           value={search}
//           onChange={(e) => { setSearch(e.target.value); setCurrentPage(1); }}
//           className="kpi-360-employeelist-crud-search"
//         />
//         <select
//           value={filterDept}
//           onChange={(e) => { setFilterDept(e.target.value); setCurrentPage(1); }}
//           className="kpi-360-employeelist-crud-filter"
//         >
//           <option value="">All Departments</option>
//           {departments.map((dept) => (
//             <option key={dept.deptId} value={dept.deptId}>{dept.deptName}</option>
//           ))}
//         </select>
//       </div>

//       {/* Table */}
//       <div className="kpi-360-employeelist-crud-table-wrapper">
//         <table className="kpi-360-employeelist-crud-table">
//           <thead>
//             <tr>
//               <th>Employee</th>
//               <th>Designation</th>
//               <th>Email</th>
//               <th>Department</th>
//               <th>Joined On</th>
//               <th>Status</th>
//               <th>Type</th>
//               {/* <th>Action(s)</th> */}
//             </tr>
//           </thead>
//           <tbody>
//             {currentEmployees.map((emp) => (
//               <tr key={emp.empId}>
//                 <td>
//                   <div className="kpi-360-employeelist-crud-emp-info">
//                     {emp.empprofilePhoto ? (
//                       <img src={emp.empprofilePhoto} alt={emp.empName} className="kpi-360-employeelist-crud-emp-photo" />
//                     ) : (
//                       <div className="kpi-360-employeelist-crud-emp-photo-placeholder">
//                         {emp.empName?.charAt(0) || "👤"}
//                       </div>
//                     )}
//                     <span>{emp.empName}</span>
//                   </div>
//                 </td>
//                 <td>{emp.empdesignation}</td>
//                 <td>{emp.empemail}</td>
//                 <td>{departments.find((d) => d.deptId === emp.empdepartmentId)?.deptName || "N/A"}</td>
//                 <td>{new Date(emp.empdateJoined).toLocaleDateString()}</td>
//                 <td>
//                   <span className={`kpi-360-employeelist-crud-status ${emp.empisActive ? "active" : "inactive"}`}>
//                     {emp.empisActive ? "Active" : "Inactive"}
//                   </span>
//                 </td>
//                 <td>{emp.empType}</td>
//                 {/* <td className="kpi-360-employeelist-crud-actions">
//                   <button title="Edit" onClick={() => {
//                     setFormMode("edit");
//                     setEditEmpId(emp.empId);
//                     setFormData({ empName: emp.empName, empdesignation: emp.empdesignation, empphone: emp.empphone, empemail: emp.empemail, empdepartmentId: emp.empdepartmentId || "", empType: emp.empType, empisActive: emp.empisActive, empprofilePhotoFile: null });
//                     setCurrentPhoto(emp.empprofilePhoto);
//                     setPhotoPreview(null);
//                     setShowForm(true);
//                   }}>✏️</button>
//                   <button title="Delete" onClick={() => handleDelete(emp.empId)}>🗑️</button>
//                 </td> */}
//               </tr>
//             ))}
//           </tbody>
//         </table>
//       </div>

//       {/* Pagination */}
//       <div className="kpi-360-employeelist-crud-footer">
//         <div className="kpi-360-employeelist-crud-entries-wrapper">
//           <label>Show</label>
//           <select
//             value={entriesPerPage}
//             onChange={(e) => { setEntriesPerPage(Number(e.target.value)); setCurrentPage(1); }}
//             className="kpi-360-employeelist-crud-entries"
//           >
//             <option value={5}>5</option>
//             <option value={10}>10</option>
//             <option value={20}>20</option>
//           </select>
//           <span>entries</span>
//         </div>
//         <div className="kpi-360-employeelist-crud-pagination">
//           {[...Array(totalPages)].map((_, i) => (
//             <button key={i} onClick={() => setCurrentPage(i + 1)} className={`kpi-360-employeelist-crud-page-btn ${currentPage === i + 1 ? "active" : ""}`}>
//               {i + 1}
//             </button>
//           ))}
//         </div>
//       </div>

//       {/* Add/Edit Form */}
//       {showForm && (
//         <div className="kpi-360-employeelist-crud-form-overlay">
//           <div className="kpi-360-employeelist-crud-form-box">
//             <h2>{formMode === "add" ? "Add Employee" : "Edit Employee"}</h2>
//             <form onSubmit={handleSave}>
//               <div className="kpi-360-employeelist-crud-field">
//                 <label>Full Name</label>
//                 <input type="text" name="empName" value={formData.empName} onChange={handleChange} required />
//               </div>
//               <div className="kpi-360-employeelist-crud-field">
//                 <label>Designation</label>
//                 <input type="text" name="empdesignation" value={formData.empdesignation} onChange={handleChange} />
//               </div>
//               <div className="kpi-360-employeelist-crud-field">
//                 <label>Email</label>
//                 <input type="email" name="empemail" value={formData.empemail} onChange={handleChange} required disabled={formMode === "edit"} />
//               </div>
//               <div className="kpi-360-employeelist-crud-field">
//                 <label>Phone</label>
//                 <input type="tel" name="empphone" value={formData.empphone} onChange={handleChange} />
//               </div>
//               <div className="kpi-360-employeelist-crud-field">
//                 <label>Department</label>
//                 <select name="empdepartmentId" value={formData.empdepartmentId} onChange={handleChange}>
//                   <option value="">None</option>
//                   {departments.map((dept) => (
//                     <option key={dept.deptId} value={dept.deptId}>{dept.deptName}</option>
//                   ))}
//                 </select>
//               </div>
//               <div className="kpi-360-employeelist-crud-field">
//                 <label>Employee Type</label>
//                 <select name="empType" value={formData.empType} onChange={handleChange} required>
//                   <option value="FULL_TIME">FULL_TIME</option>
//                   <option value="PART_TIME">PART_TIME</option>
//                   <option value="CONTRACTOR">CONTRACTOR</option>
//                 </select>
//               </div>
//               {formMode === "edit" && (
//                 <div className="kpi-360-employeelist-crud-field">
//                   <label>Status</label>
//                   <select name="empisActive" value={formData.empisActive} onChange={handleChange}>
//                     <option value={true}>Active</option>
//                     <option value={false}>Inactive</option>
//                   </select>
//                 </div>
//               )}
//               <div className="kpi-360-employeelist-crud-field">
//                 <label>Profile Photo</label>
//                 <input type="file" name="empprofilePhotoFile" onChange={handleChange} accept="image/*" className="kpi-360-employeelist-crud-file-input" />
//                 {photoPreview && (
//                   <div className="kpi-360-employeelist-crud-photo-preview">
//                     <p>Preview</p>
//                     <img src={photoPreview} alt="Preview" className="kpi-360-employeelist-crud-preview-img" />
//                   </div>
//                 )}
//                 {formMode === "edit" && currentPhoto && !photoPreview && (
//                   <div className="kpi-360-employeelist-crud-photo-preview">
//                     <p>Current Photo</p>
//                     <img src={currentPhoto} alt="Current Profile" className="kpi-360-employeelist-crud-preview-img" />
//                   </div>
//                 )}
//               </div>
//               <div className="kpi-360-employeelist-crud-actions">
//                 <button type="button" onClick={() => { setShowForm(false); setFormData({ empName: "", empdesignation: "", empemail: "", empphone: "", empdepartmentId: "", empType: "FULL_TIME", empprofilePhotoFile: null, empisActive: true }); setPhotoPreview(null); setCurrentPhoto(null); }} className="kpi-360-employeelist-crud-cancel-btn">Cancel</button>
//                 <button type="submit" className="kpi-360-employeelist-crud-save-btn">Save</button>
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

// export default EmployeeList;