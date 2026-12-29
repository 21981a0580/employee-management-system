import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function LoginPage() {
  const { login, loading } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState('admin@ems.com');
  const [password, setPassword] = useState('Admin@123');
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await login(email, password);
      navigate('/dashboard');
    } catch (err) {
      setError(err.response?.data?.message || 'Login failed. Please check credentials.');
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-card">
        <h1>Sign in to PeopleHub</h1>
        <p className="subtitle">Employee &amp; Department Management System</p>

        {error && <div className="alert-error">{error}</div>}

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label>Email Address</label>
            <input className="input" type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
          </div>
          <div className="form-group">
            <label>Password</label>
            <input className="input" type="password" value={password} onChange={(e) => setPassword(e.target.value)} required />
          </div>
          <button className="btn btn-primary btn-full" type="submit" disabled={loading}>
            {loading ? 'Signing in...' : 'Sign In'}
          </button>
        </form>

        <div className="demo-box">
          <strong>Demo Credentials:</strong><br />
          Admin: <code>admin@ems.com</code> / <code>Admin@123</code><br />
          User: <code>hr@ems.com</code> / <code>User@123</code>
        </div>

        <p style={{ marginTop: 16, fontSize: 13, textAlign: 'center', color: '#64748b' }}>
          Need a new account? <Link to="/register" style={{ color: '#1d4ed8', fontWeight: 600 }}>Register</Link>
        </p>
      </div>
    </div>
  );
}
