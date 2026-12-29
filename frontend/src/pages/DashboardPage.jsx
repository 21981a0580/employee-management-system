import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../api/axiosClient';

export default function DashboardPage() {
  const [stats, setStats] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    api.get('/dashboard/stats')
      .then((res) => setStats(res.data))
      .catch(() => setError('Unable to load dashboard metrics.'));
  }, []);

  const formatCurrency = (val) =>
    new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 }).format(val || 0);

  return (
    <div>
      <div className="page-header">
        <div>
          <h1>Workforce Overview</h1>
          <p>Real-time employee and department metrics backed by Spring Boot &amp; JPA</p>
        </div>
        <Link to="/employees" className="btn btn-primary">Manage Employees</Link>
      </div>

      {error && <div className="alert-error">{error}</div>}

      {stats && (
        <>
          <div className="kpi-grid">
            <div className="card">
              <div className="kpi-label">Total Employees</div>
              <div className="kpi-value">{stats.totalEmployees}</div>
            </div>
            <div className="card">
              <div className="kpi-label">Active Employees</div>
              <div className="kpi-value" style={{ color: '#16a34a' }}>{stats.activeEmployees}</div>
            </div>
            <div className="card">
              <div className="kpi-label">Departments</div>
              <div className="kpi-value" style={{ color: '#1d4ed8' }}>{stats.totalDepartments}</div>
            </div>
            <div className="card">
              <div className="kpi-label">Average Compensation</div>
              <div className="kpi-value">{formatCurrency(stats.averageSalary)}</div>
            </div>
          </div>

          <div className="card">
            <h2 style={{ fontSize: 17, marginBottom: 16 }}>Headcount by Department</h2>
            {stats.departmentBreakdown.map((dept) => {
              const pct = stats.totalEmployees > 0 ? Math.round((dept.count / stats.totalEmployees) * 100) : 0;
              return (
                <div className="bar-row" key={dept.code}>
                  <div className="bar-meta">
                    <span>{dept.departmentName} ({dept.code})</span>
                    <span>{dept.count} employees ({pct}%)</span>
                  </div>
                  <div className="bar-track">
                    <div className="bar-fill" style={{ width: `${pct}%` }} />
                  </div>
                </div>
              );
            })}
          </div>
        </>
      )}
    </div>
  );
}
