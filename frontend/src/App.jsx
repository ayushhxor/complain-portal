import { useEffect, useMemo, useState } from 'react';
import axios from 'axios';

const API_BASE = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

const statusOptions = ['OPEN', 'IN_PROGRESS', 'RESOLVED'];

function formatDate(isoString) {
  return new Date(isoString).toLocaleString();
}

function App() {
  const [activeTab, setActiveTab] = useState('student');

  const [studentForm, setStudentForm] = useState({
    studentId: '',
    name: '',
    room: '',
    password: ''
  });
  const [studentSession, setStudentSession] = useState(null);
  const [studentComplaints, setStudentComplaints] = useState([]);
  const [studentError, setStudentError] = useState('');
  const [studentSubmitting, setStudentSubmitting] = useState(false);

  const [complaintForm, setComplaintForm] = useState({
    category: 'Electrical',
    title: '',
    description: ''
  });

  const [adminForm, setAdminForm] = useState({ username: '', password: '' });
  const [adminLoggedIn, setAdminLoggedIn] = useState(false);
  const [adminComplaints, setAdminComplaints] = useState([]);
  const [adminError, setAdminError] = useState('');
  const [adminFilters, setAdminFilters] = useState({ status: 'All', search: '' });
  const [adminLoading, setAdminLoading] = useState(false);

  const filteredAdminComplaints = useMemo(() => {
    return adminComplaints.filter((c) => {
      const matchesStatus =
        adminFilters.status === 'All' ? true : c.status === adminFilters.status;
      const q = adminFilters.search.trim().toLowerCase();
      if (!matchesStatus) return false;
      if (q.length === 0) return true;
      return (
        String(c.id).includes(q) ||
        c.title.toLowerCase().includes(q) ||
        c.studentName.toLowerCase().includes(q) ||
        c.studentId.toLowerCase().includes(q) ||
        c.room.toLowerCase().includes(q)
      );
    });
  }, [adminComplaints, adminFilters]);

  const loadStudentComplaints = async (studentId) => {
    try {
      const res = await axios.get(`${API_BASE}/api/complaints`, {
        params: { studentId }
      });
      setStudentComplaints(res.data);
    } catch (err) {
      console.error(err);
      setStudentError('Unable to load complaints. Please try again.');
    }
  };

  const loadAdminComplaints = async () => {
    setAdminLoading(true);
    try {
      const res = await axios.get(`${API_BASE}/api/complaints`);
      setAdminComplaints(res.data);
      setAdminError('');
    } catch (err) {
      console.error(err);
      setAdminError('Failed to load complaints.');
    } finally {
      setAdminLoading(false);
    }
  };

  const handleStudentLogin = async (e) => {
    e.preventDefault();
    setStudentError('');
    try {
      const res = await axios.post(`${API_BASE}/api/auth/student`, studentForm);
      setStudentSession(res.data);
      await loadStudentComplaints(studentForm.studentId);
    } catch (err) {
      console.error(err);
      setStudentSession(null);
      setStudentComplaints([]);
      setStudentError(
        err.response?.data?.message || 'Login failed. Password must be "student".'
      );
    }
  };

  const handleStudentLogout = () => {
    setStudentSession(null);
    setStudentComplaints([]);
    setStudentForm({
      studentId: '',
      name: '',
      room: '',
      password: ''
    });
  };

  const handleComplaintSubmit = async (e) => {
    e.preventDefault();
    if (!studentSession) return;

    if (!complaintForm.title.trim() || !complaintForm.description.trim()) {
      setStudentError('Please fill the complaint title and description.');
      return;
    }
    setStudentSubmitting(true);
    try {
      await axios.post(`${API_BASE}/api/complaints`, {
        studentId: studentSession.studentId,
        studentName: studentSession.name,
        room: studentSession.room,
        category: complaintForm.category,
        title: complaintForm.title.trim(),
        description: complaintForm.description.trim()
      });
      setComplaintForm({
        category: complaintForm.category,
        title: '',
        description: ''
      });
      await loadStudentComplaints(studentSession.studentId);
      setStudentError('');
    } catch (err) {
      console.error(err);
      setStudentError('Failed to submit complaint. Please try again.');
    } finally {
      setStudentSubmitting(false);
    }
  };

  const handleAdminLogin = async (e) => {
    e.preventDefault();
    setAdminError('');
    try {
      await axios.post(`${API_BASE}/api/auth/admin`, adminForm);
      setAdminLoggedIn(true);
      await loadAdminComplaints();
    } catch (err) {
      console.error(err);
      setAdminLoggedIn(false);
      setAdminComplaints([]);
      setAdminError(
        err.response?.data?.message || 'Login failed. Use admin / admin.'
      );
    }
  };

  const handleAdminLogout = () => {
    setAdminLoggedIn(false);
    setAdminComplaints([]);
    setAdminForm({ username: '', password: '' });
  };

  const handleStatusChange = async (complaintId, status) => {
    try {
      await axios.patch(`${API_BASE}/api/complaints/${complaintId}/status`, {
        status
      });
      await loadAdminComplaints();
    } catch (err) {
      console.error(err);
      setAdminError('Failed to update complaint status.');
    }
  };

  useEffect(() => {
    if (adminLoggedIn) {
      loadAdminComplaints();
    }
  }, [adminLoggedIn]);

  return (
    <div className="app-shell">
      <header className="card">
        <h1>Hostel Complaint Portal &mdash; DES Pune University</h1>
        <p style={{ marginBottom: 0, color: '#4b5563' }}>
          Submit and manage hostel complaint tickets.
        </p>
      </header>

      <div className="tabs">
        <button
          className={`tab-button ${activeTab === 'student' ? 'active' : ''}`}
          onClick={() => setActiveTab('student')}
        >
          Student Portal
        </button>
        <button
          className={`tab-button ${activeTab === 'admin' ? 'active' : ''}`}
          onClick={() => setActiveTab('admin')}
        >
          Admin Dashboard
        </button>
      </div>

      {activeTab === 'student' ? (
        <div className="card">
          {!studentSession ? (
            <form onSubmit={handleStudentLogin}>
              <h2>Student Login</h2>
              {studentError && <div className="alert">{studentError}</div>}
              <div className="input-group">
                <label htmlFor="studentId">Student ID</label>
                <input
                  id="studentId"
                  value={studentForm.studentId}
                  onChange={(e) =>
                    setStudentForm({ ...studentForm, studentId: e.target.value })
                  }
                  required
                />
              </div>
              <div className="input-group">
                <label htmlFor="studentName">Name</label>
                <input
                  id="studentName"
                  value={studentForm.name}
                  onChange={(e) =>
                    setStudentForm({ ...studentForm, name: e.target.value })
                  }
                  required
                />
              </div>
              <div className="input-group">
                <label htmlFor="room">Room</label>
                <input
                  id="room"
                  value={studentForm.room}
                  onChange={(e) =>
                    setStudentForm({ ...studentForm, room: e.target.value })
                  }
                  required
                />
              </div>
              <div className="input-group">
                <label htmlFor="password">Password</label>
                <input
                  id="password"
                  type="password"
                  value={studentForm.password}
                  onChange={(e) =>
                    setStudentForm({ ...studentForm, password: e.target.value })
                  }
                  required
                />
              </div>
              <button className="button" type="submit">
                Login
              </button>
            </form>
          ) : (
            <>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                <div>
                  <h2 style={{ marginBottom: 4 }}>Welcome, {studentSession.name}</h2>
                  <div style={{ color: '#4b5563', fontSize: 14 }}>
                    ID: {studentSession.studentId} &bull; Room: {studentSession.room}
                  </div>
                </div>
                <button className="button secondary" onClick={handleStudentLogout}>
                  Logout
                </button>
              </div>
              <div className="spacer" />
              {studentError && <div className="alert">{studentError}</div>}
              <form onSubmit={handleComplaintSubmit} className="card" style={{ padding: 0, border: 'none', boxShadow: 'none' }}>
                <div style={{ padding: '0 0 16px 0' }}>
                  <h3 style={{ marginTop: 0 }}>New Complaint</h3>
                </div>
                <div className="input-group">
                  <label htmlFor="category">Category</label>
                  <select
                    id="category"
                    value={complaintForm.category}
                    onChange={(e) =>
                      setComplaintForm({ ...complaintForm, category: e.target.value })
                    }
                  >
                    <option>Electrical</option>
                    <option>Plumbing</option>
                    <option>Internet/WiFi</option>
                    <option>Mess</option>
                    <option>Cleanliness</option>
                    <option>Other</option>
                  </select>
                </div>
                <div className="input-group">
                  <label htmlFor="title">Title</label>
                  <input
                    id="title"
                    value={complaintForm.title}
                    onChange={(e) =>
                      setComplaintForm({ ...complaintForm, title: e.target.value })
                    }
                    required
                  />
                </div>
                <div className="input-group">
                  <label htmlFor="description">Description</label>
                  <textarea
                    id="description"
                    value={complaintForm.description}
                    onChange={(e) =>
                      setComplaintForm({ ...complaintForm, description: e.target.value })
                    }
                    required
                  />
                </div>
                <button className="button" type="submit" disabled={studentSubmitting}>
                  {studentSubmitting ? 'Submitting...' : 'Submit Complaint'}
                </button>
              </form>

              <div className="card" style={{ marginBottom: 0 }}>
                <h3 style={{ marginTop: 0 }}>Your Complaints</h3>
                {studentComplaints.length === 0 ? (
                  <p style={{ color: '#6b7280' }}>No complaints yet. Submit one above.</p>
                ) : (
                  <div style={{ overflowX: 'auto' }}>
                    <table className="table">
                      <thead>
                        <tr>
                          <th>ID</th>
                          <th>Created</th>
                          <th>Category</th>
                          <th>Title</th>
                          <th>Status</th>
                        </tr>
                      </thead>
                      <tbody>
                        {studentComplaints.map((c) => (
                          <tr key={c.id}>
                            <td>{c.id}</td>
                            <td>{formatDate(c.createdAt)}</td>
                            <td>{c.category}</td>
                            <td>{c.title}</td>
                            <td>
                              <span className={`status-badge ${c.status}`}>{c.status}</span>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </div>
            </>
          )}
        </div>
      ) : (
        <div className="card">
          {!adminLoggedIn ? (
            <form onSubmit={handleAdminLogin}>
              <h2>Admin Login</h2>
              {adminError && <div className="alert">{adminError}</div>}
              <div className="input-group">
                <label htmlFor="adminUser">Username</label>
                <input
                  id="adminUser"
                  value={adminForm.username}
                  onChange={(e) =>
                    setAdminForm({ ...adminForm, username: e.target.value })
                  }
                  required
                />
              </div>
              <div className="input-group">
                <label htmlFor="adminPass">Password</label>
                <input
                  id="adminPass"
                  type="password"
                  value={adminForm.password}
                  onChange={(e) =>
                    setAdminForm({ ...adminForm, password: e.target.value })
                  }
                  required
                />
              </div>
              <button className="button" type="submit">
                Login
              </button>
            </form>
          ) : (
            <>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                <h2 style={{ margin: 0 }}>Admin Dashboard</h2>
                <button className="button secondary" onClick={handleAdminLogout}>
                  Logout
                </button>
              </div>
              <div className="spacer" />
              {adminError && <div className="alert">{adminError}</div>}

              <div className="card" style={{ padding: 0, border: 'none', boxShadow: 'none' }}>
                <div className="layout-columns">
                  <div>
                    <div className="input-group">
                      <label>Status Filter</label>
                      <select
                        value={adminFilters.status}
                        onChange={(e) =>
                          setAdminFilters({ ...adminFilters, status: e.target.value })
                        }
                      >
                        <option>All</option>
                        {statusOptions.map((status) => (
                          <option key={status}>{status}</option>
                        ))}
                      </select>
                    </div>
                    <div className="input-group">
                      <label>Search</label>
                      <input
                        placeholder="Title, student, room, ID..."
                        value={adminFilters.search}
                        onChange={(e) =>
                          setAdminFilters({ ...adminFilters, search: e.target.value })
                        }
                      />
                    </div>
                    <button
                      className="button"
                      type="button"
                      onClick={loadAdminComplaints}
                      disabled={adminLoading}
                    >
                      {adminLoading ? 'Refreshing...' : 'Refresh'}
                    </button>
                  </div>
                  <div style={{ overflowX: 'auto' }}>
                    <table className="table">
                      <thead>
                        <tr>
                          <th>ID</th>
                          <th>Created</th>
                          <th>Student</th>
                          <th>Room</th>
                          <th>Category</th>
                          <th>Title</th>
                          <th>Status</th>
                          <th>Actions</th>
                        </tr>
                      </thead>
                      <tbody>
                        {filteredAdminComplaints.length === 0 ? (
                          <tr>
                            <td colSpan="8" style={{ textAlign: 'center', padding: '24px', color: '#6b7280' }}>
                              No complaints match the filters.
                            </td>
                          </tr>
                        ) : (
                          filteredAdminComplaints.map((c) => (
                            <tr key={c.id}>
                              <td>{c.id}</td>
                              <td>{formatDate(c.createdAt)}</td>
                              <td>
                                <div>{c.studentName}</div>
                                <div style={{ fontSize: 12, color: '#6b7280' }}>{c.studentId}</div>
                              </td>
                              <td>{c.room}</td>
                              <td>{c.category}</td>
                              <td>{c.title}</td>
                              <td>
                                <span className={`status-badge ${c.status}`}>{c.status}</span>
                              </td>
                              <td>
                                <div className="table-actions">
                                  {statusOptions.map((status) => (
                                    <button
                                      key={status}
                                      className="button secondary"
                                      type="button"
                                      onClick={() => handleStatusChange(c.id, status)}
                                      disabled={c.status === status}
                                    >
                                      {status}
                                    </button>
                                  ))}
                                </div>
                              </td>
                            </tr>
                          ))
                        )}
                      </tbody>
                    </table>
                  </div>
                </div>
              </div>
            </>
          )}
        </div>
      )}
    </div>
  );
}

export default App;


