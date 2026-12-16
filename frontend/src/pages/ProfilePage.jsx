import React, { useEffect, useState } from 'react';
import { extractErrorMessage, profileApi, rolesApi } from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function ProfilePage() {
  const { refreshUser } = useAuth();
  const [roles, setRoles] = useState([]);
  const [form, setForm] = useState({
    name: '',
    email: '',
    college: '',
    degree: '',
    yearOfStudy: '',
    technicalInterests: '',
    targetCareerRoleId: ''
  });
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    Promise.all([profileApi.getProfile(), rolesApi.getAllRoles()])
      .then(([profile, roleList]) => {
        setRoles(roleList);
        setForm({
          name: profile.name || '',
          email: profile.email || '',
          college: profile.college || '',
          degree: profile.degree || '',
          yearOfStudy: profile.yearOfStudy || '3rd Year',
          technicalInterests: profile.technicalInterests || '',
          targetCareerRoleId: profile.targetCareerRoleId ? String(profile.targetCareerRoleId) : ''
        });
      })
      .catch((err) => setError(extractErrorMessage(err, 'Failed to load student profile.')))
      .finally(() => setLoading(false));
  }, []);

  const updateField = (key, value) => {
    setForm((prev) => ({ ...prev, [key]: value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSaving(true);
    setError('');
    setSuccess('');
    try {
      await profileApi.updateProfile({
        name: form.name,
        college: form.college,
        degree: form.degree,
        yearOfStudy: form.yearOfStudy,
        technicalInterests: form.technicalInterests,
        targetCareerRoleId: form.targetCareerRoleId ? Number(form.targetCareerRoleId) : null
      });
      await refreshUser();
      setSuccess('Student profile saved successfully.');
    } catch (err) {
      setError(extractErrorMessage(err, 'Could not update profile.'));
    } finally {
      setSaving(false);
    }
  };

  if (loading) {
    return (
      <div className="page-loader">
        <div className="spinner" />
        <p>Loading student profile...</p>
      </div>
    );
  }

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Student Profile</h1>
          <p className="page-subtitle">
            Keep your academic details, technical interests, and target career role up to date.
          </p>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      <div className="card" style={{ maxWidth: '820px' }}>
        <form onSubmit={handleSubmit} className="form-grid">
          <div className="form-field">
            <label htmlFor="prof-name" className="form-label">Full Name *</label>
            <input
              id="prof-name"
              type="text"
              className="form-input"
              value={form.name}
              onChange={(e) => updateField('name', e.target.value)}
              required
              minLength={2}
            />
          </div>

          <div className="form-field">
            <label htmlFor="prof-email" className="form-label">Account Email</label>
            <input
              id="prof-email"
              type="email"
              className="form-input"
              value={form.email}
              disabled
              style={{ background: 'var(--bg-subtle)', color: 'var(--text-muted)' }}
            />
          </div>

          <div className="form-field">
            <label htmlFor="prof-college" className="form-label">College / University</label>
            <input
              id="prof-college"
              type="text"
              className="form-input"
              placeholder="e.g., Anna University"
              value={form.college}
              onChange={(e) => updateField('college', e.target.value)}
            />
          </div>

          <div className="form-field">
            <label htmlFor="prof-degree" className="form-label">Degree &amp; Branch</label>
            <input
              id="prof-degree"
              type="text"
              className="form-input"
              placeholder="e.g., B.E. Computer Science"
              value={form.degree}
              onChange={(e) => updateField('degree', e.target.value)}
            />
          </div>

          <div className="form-field">
            <label htmlFor="prof-year" className="form-label">Year of Study</label>
            <select
              id="prof-year"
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
            <label htmlFor="prof-role" className="form-label">Target Career Role</label>
            <select
              id="prof-role"
              className="form-select"
              value={form.targetCareerRoleId}
              onChange={(e) => updateField('targetCareerRoleId', e.target.value)}
            >
              <option value="">None selected</option>
              {roles.map((r) => (
                <option key={r.id} value={r.id}>
                  {r.name}
                </option>
              ))}
            </select>
          </div>

          <div className="form-field form-field-full">
            <label htmlFor="prof-interests" className="form-label">Technical Interests</label>
            <textarea
              id="prof-interests"
              className="form-textarea"
              placeholder="e.g., Backend microservices, REST API design, cloud deployment, data storytelling..."
              value={form.technicalInterests}
              onChange={(e) => updateField('technicalInterests', e.target.value)}
            />
          </div>

          <div className="form-field form-field-full" style={{ flexDirection: 'row', justifyContent: 'flex-end' }}>
            <button type="submit" className="btn btn-primary" disabled={saving}>
              {saving ? 'Saving changes...' : 'Save Profile'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
