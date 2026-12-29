import React, { useEffect, useState } from 'react';
import api from '../api/axiosClient';

const emptyDept = { name: '', code: '', location: '', description: '' };

export default function DepartmentsPage() {
  const [departments, setDepartments] = useState([]);
  const [modalOpen, setModalOpen] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [form, setForm] = useState(emptyDept);
  const [error, setError] = useState('');

  const loadDepartments = async () => {
    const { data } = await api.get('/departments');
    setDepartments(data);
  };

  useEffect(() => {
    loadDepartments().catch(() => setError('Failed to fetch departments.'));
  }, []);

  const openCreate = () => {
    setEditingId(null);
    setForm(emptyDept);
    setError('');
    setModalOpen(true);
  };

  const openEdit = (dept) => {
    setEditingId(dept.id);
    setForm({ name: dept.name, code: dept.code, location: dept.location, description: dept.description || '' });
    setError('');
    setModalOpen(true);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    try {
      if (editingId) {
        await api.put(`/departments/${editingId}`, form);
      } else {
        await api.post('/departments', form);
      }
      setModalOpen(false);
      await loadDepartments();
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to save department.');
    }
  };

  const handleDelete = async (dept) => {
    if (!window.confirm(`Delete department "${dept.name}"?`)) return;
    setError('');
    try {
      await api.delete(`/departments/${dept.id}`);
      await loadDepartments();
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to delete department.');
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1>Departments</h1>
          <p>Organize teams, office locations, and employee assignments</p>
        </div>
        <button className="btn btn-primary" onClick={openCreate}>+ Add Department</button>
      </div>

      {error && !modalOpen && <div className="alert-error">{error}</div>}

      <div className="dept-grid">
        {departments.map((dept) => (
          <div className="card" key={dept.id}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 8 }}>
              <span className="badge badge-code">{dept.code}</span>
              <span style={{ fontSize: 12, color: '#64748b' }}>{dept.location}</span>
            </div>
            <h3 style={{ fontSize: 17, marginBottom: 6 }}>{dept.name}</h3>
            <p style={{ fontSize: 13, color: '#64748b', minHeight: 40, marginBottom: 14 }}>
              {dept.description || 'No description provided.'}
            </p>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', paddingTop: 12, borderTop: '1px solid #e2e8f0' }}>
              <span style={{ fontSize: 13, fontWeight: 600 }}>{dept.employeeCount} employee(s)</span>
              <div className="actions-cell">
                <button className="btn btn-secondary btn-sm" onClick={() => openEdit(dept)}>Edit</button>
                <button className="btn btn-danger btn-sm" onClick={() => handleDelete(dept)}>Delete</button>
              </div>
            </div>
          </div>
        ))}
      </div>

      {modalOpen && (
        <div className="modal-backdrop">
          <div className="modal">
            <h2>{editingId ? 'Edit Department' : 'Add Department'}</h2>
            {error && <div className="alert-error">{error}</div>}
            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label>Department Name</label>
                <input className="input" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} required />
              </div>
              <div className="form-grid">
                <div className="form-group">
                  <label>Code (e.g. ENG)</label>
                  <input className="input" value={form.code} onChange={(e) => setForm({ ...form, code: e.target.value })} required />
                </div>
                <div className="form-group">
                  <label>Location</label>
                  <input className="input" value={form.location} onChange={(e) => setForm({ ...form, location: e.target.value })} required />
                </div>
              </div>
              <div className="form-group">
                <label>Description</label>
                <textarea className="textarea" rows={3} value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
              </div>
              <div className="modal-actions">
                <button type="button" className="btn btn-secondary" onClick={() => setModalOpen(false)}>Cancel</button>
                <button type="submit" className="btn btn-primary">{editingId ? 'Save Changes' : 'Create Department'}</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
