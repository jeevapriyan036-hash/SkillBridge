import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { extractErrorMessage, profileApi, rolesApi } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { LEVEL_SHORT, levelBadgeClass } from '../utils/skillLevels';

export default function CareerRolesPage() {
  const { refreshUser } = useAuth();
  const navigate = useNavigate();

  const [roles, setRoles] = useState([]);
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [savingRoleId, setSavingRoleId] = useState(null);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  useEffect(() => {
    Promise.all([rolesApi.getAllRoles(), profileApi.getProfile()])
      .then(([roleList, prof]) => {
        setRoles(roleList);
        setProfile(prof);
      })
      .catch((err) => setError(extractErrorMessage(err, 'Failed to load career roles.')))
      .finally(() => setLoading(false));
  }, []);

  const handleSetTargetRole = async (role) => {
    if (!profile) return;
    setSavingRoleId(role.id);
    setError('');
    setMessage('');
    try {
      const updated = await profileApi.updateProfile({
        name: profile.name,
        college: profile.college || '',
        degree: profile.degree || '',
        yearOfStudy: profile.yearOfStudy || '',
        technicalInterests: profile.technicalInterests || '',
        targetCareerRoleId: role.id
      });
      setProfile(updated);
      await refreshUser();
      setMessage(`Target career role updated to ${role.name}.`);
    } catch (err) {
      setError(extractErrorMessage(err, 'Could not update target career role.'));
    } finally {
      setSavingRoleId(null);
    }
  };

  if (loading) {
    return (
      <div className="page-loader">
        <div className="spinner" />
        <p>Loading career tracks...</p>
      </div>
    );
  }

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Career Roles Catalog</h1>
          <p className="page-subtitle">
            Explore required skills and target proficiency levels across 6 industry tracks.
          </p>
        </div>
      </div>

      {message && <div className="alert alert-success">{message}</div>}
      {error && <div className="alert alert-error">{error}</div>}

      <div className="grid-3">
        {roles.map((role) => {
          const isTarget = profile?.targetCareerRoleId === role.id;
          return (
            <article key={role.id} className={`card role-card ${isTarget ? 'role-card-target' : ''}`}>
              <div>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: '8px', marginBottom: '10px' }}>
                  <span className="badge badge-indigo">{role.demandTag || 'Career Track'}</span>
                  {isTarget && <span className="badge badge-primary">Active Target</span>}
                </div>

                <h2 style={{ fontSize: '19px', fontWeight: 800, marginBottom: '6px' }}>{role.name}</h2>
                <p style={{ fontSize: '13.5px', color: 'var(--text-secondary)', marginBottom: '14px' }}>
                  {role.shortDescription}
                </p>

                <div style={{ fontSize: '12px', fontWeight: 700, textTransform: 'uppercase', letterSpacing: '0.04em', color: 'var(--text-muted)', marginBottom: '8px' }}>
                  Required Skills ({role.requiredSkillCount})
                </div>

                <div className="role-req-list">
                  {role.requiredSkills.map((req) => (
                    <div key={req.skillId} className="role-req-row">
                      <span>{req.skillName}</span>
                      <span className={levelBadgeClass(req.requiredLevel)}>
                        {LEVEL_SHORT[req.requiredLevel]}
                      </span>
                    </div>
                  ))}
                </div>
              </div>

              <div style={{ display: 'flex', gap: '8px', flexWrap: 'wrap', paddingTop: '6px' }}>
                <button
                  type="button"
                  className={`btn ${isTarget ? 'btn-secondary' : 'btn-primary'} btn-sm`}
                  style={{ flex: 1 }}
                  disabled={isTarget || savingRoleId === role.id}
                  onClick={() => handleSetTargetRole(role)}
                >
                  {isTarget
                    ? 'Current Target'
                    : savingRoleId === role.id
                      ? 'Saving...'
                      : 'Set as Target'}
                </button>
                <button
                  type="button"
                  className="btn btn-ghost btn-sm"
                  onClick={() => navigate(`/gap-analysis?roleId=${role.id}`)}
                >
                  Check Gap
                </button>
              </div>
            </article>
          );
        })}
      </div>
    </div>
  );
}
