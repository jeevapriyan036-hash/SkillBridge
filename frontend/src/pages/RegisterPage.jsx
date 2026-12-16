import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { extractErrorMessage, rolesApi } from '../api/client';

export default function RegisterPage() {
  const { register } = useAuth();
  const navigate = useNavigate();

  const [roles, setRoles] = useState([]);
  const [form, setForm] = useState({
    name: '',
    email: '',
    password: '',
    college: '',
    degree: '',
    yearOfStudy: '3rd Year',
    targetCareerRoleId: ''
  });
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    rolesApi
      .getAllRoles()
      .then((data) => {
        setRoles(data);
        if (data.length > 0) {
          setForm((prev) => ({ ...prev, targetCareerRoleId: String(data[0].id) }));
        }
      })
      .catch(() => {});
  }, []);

  const updateField = (key, value) => {
    setForm((prev) => ({ ...prev, [key]: value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      await register({
        ...form,
        targetCareerRoleId: form.targetCareerRoleId ? Number(form.targetCareerRoleId) : null
      });
      navigate('/dashboard', { replace: true });
    } catch (err) {
      setError(extractErrorMessage(err, 'Could not complete registration.'));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="auth-page">
      <section className="auth-hero">
        <div>
          <div className="sidebar-brand" style={{ borderBottomColor: 'rgba(255,255,255,0.16)', paddingLeft: 0 }}>
            <div className="brand-mark">SB</div>
            <div>
              <div className="brand-title" style={{ color: '#fff' }}>SkillBridge</div>
              <div className="brand-subtitle" style={{ color: 'rgba(255,255,255,0.7)' }}>
                Student Skill Gap Analyzer &amp; Career Roadmap
              </div>
            </div>
          </div>

          <h1 className="auth-hero-title">
            Build your personalized engineering readiness plan in minutes.
          </h1>
          <p className="auth-hero-copy">
            Create your private student workspace, choose a target career role, and get an instant
            gap score with step-by-step learning resources.
          </p>
        </div>

        <div style={{ fontSize: '13.5px', color: 'rgba(255,255,255,0.75)' }}>
          Your account is protected with BCrypt password hashing and JWT authentication.
        </div>
      </section>

      <section className="auth-panel">
        <div className="auth-card" style={{ maxWidth: '520px' }}>
          <h2>Create student account</h2>
          <p className="auth-card-subtitle">Set up your academic profile and target career goal.</p>

          {error && <div className="alert alert-error">{error}</div>}

          <form onSubmit={handleSubmit} className="form-grid">
            <div className="form-field form-field-full">
              <label htmlFor="reg-name" className="form-label">Full Name *</label>
              <input
                id="reg-name"
                type="text"
                className="form-input"
                placeholder="e.g., Asha Verma"
                value={form.name}
                onChange={(e) => updateField('name', e.target.value)}
                required
                minLength={2}
              />
            </div>

            <div className="form-field form-field-full">
              <label htmlFor="reg-email" className="form-label">Email Address *</label>
              <input
                id="reg-email"
                type="email"
                className="form-input"
                placeholder="you@university.edu"
                value={form.email}
                onChange={(e) => updateField('email', e.target.value)}
                required
              />
            </div>

            <div className="form-field form-field-full">
              <label htmlFor="reg-password" className="form-label">Password * (min 6 characters)</label>
              <input
                id="reg-password"
                type="password"
                className="form-input"
                placeholder="Create a strong password"
                value={form.password}
                onChange={(e) => updateField('password', e.target.value)}
                required
                minLength={6}
              />
            </div>

            <div className="form-field">
              <label htmlFor="reg-college" className="form-label">College / University</label>
              <input
                id="reg-college"
                type="text"
                className="form-input"
                placeholder="e.g., NIT Trichy"
                value={form.college}
                onChange={(e) => updateField('college', e.target.value)}
              />
            </div>

            <div className="form-field">
              <label htmlFor="reg-degree" className="form-label">Degree / Major</label>
              <input
                id="reg-degree"
                type="text"
                className="form-input"
                placeholder="e.g., B.Tech CSE"
                value={form.degree}
                onChange={(e) => updateField('degree', e.target.value)}
              />
            </div>

            <div className="form-field">
              <label htmlFor="reg-year" className="form-label">Year of Study</label>
              <select
                id="reg-year"
                className="form-select"
                value={form.yearOfStudy}
                onChange={(e) => updateField('yearOfStudy', e.target.value)}
              >
                <option value="1st Year">1st Year</option>
                <option value="2nd Year">2nd Year</option>
                <option value="3rd Year">3rd Year</option>
                <option value="4th Year">4th Year</option>
                <option value="Postgraduate">Postgraduate</option>
                <option value="Recent Graduate">Recent Graduate</option>
              </select>
            </div>

            <div className="form-field">
              <label htmlFor="reg-role" className="form-label">Target Career Role</label>
              <select
                id="reg-role"
                className="form-select"
                value={form.targetCareerRoleId}
                onChange={(e) => updateField('targetCareerRoleId', e.target.value)}
              >
                <option value="">Choose later</option>
                {roles.map((r) => (
                  <option key={r.id} value={r.id}>
                    {r.name}
                  </option>
                ))}
              </select>
            </div>

            <div className="form-field form-field-full">
              <button type="submit" className="btn btn-primary btn-block" disabled={submitting}>
                {submitting ? 'Creating account...' : 'Create Account'}
              </button>
            </div>
          </form>

          <div className="auth-footer">
            Already registered? <Link to="/login">Sign in here</Link>
          </div>
        </div>
      </section>
    </div>
  );
}
