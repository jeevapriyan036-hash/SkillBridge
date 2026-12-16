import React, { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { extractErrorMessage, profileApi, roadmapApi, rolesApi } from '../api/client';
import { LEVEL_SHORT, statusBadgeClass } from '../utils/skillLevels';

const STATUS_OPTIONS = [
  { value: 'NOT_STARTED', label: 'Not Started' },
  { value: 'IN_PROGRESS', label: 'In Progress' },
  { value: 'COMPLETED', label: 'Completed' }
];

export default function RoadmapPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const queryRoleId = searchParams.get('roleId');

  const [roles, setRoles] = useState([]);
  const [selectedRoleId, setSelectedRoleId] = useState(queryRoleId || '');
  const [roadmap, setRoadmap] = useState(null);
  const [loading, setLoading] = useState(true);
  const [savingStepId, setSavingStepId] = useState(null);
  const [noteDrafts, setNoteDrafts] = useState({});
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');

  useEffect(() => {
    let active = true;
    Promise.all([rolesApi.getAllRoles(), profileApi.getProfile()])
      .then(([roleList, profile]) => {
        if (!active) return;
        setRoles(roleList);
        const initialId =
          queryRoleId ||
          (profile.targetCareerRoleId ? String(profile.targetCareerRoleId) : '') ||
          (roleList[0] ? String(roleList[0].id) : '');
        setSelectedRoleId(initialId);
      })
      .catch((err) => {
        if (active) setError(extractErrorMessage(err, 'Failed to load career roles.'));
      });
    return () => {
      active = false;
    };
  }, [queryRoleId]);

  const fetchRoadmap = async (roleId) => {
    if (!roleId) {
      setLoading(false);
      return;
    }
    setLoading(true);
    setError('');
    try {
      const data = await roadmapApi.getRoadmap(Number(roleId));
      setRoadmap(data);
      const drafts = {};
      data.skillGroups.forEach((g) =>
        g.steps.forEach((s) => {
          drafts[s.stepId] = s.notes || '';
        })
      );
      setNoteDrafts(drafts);
    } catch (err) {
      setError(extractErrorMessage(err, 'Could not load personalized roadmap.'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchRoadmap(selectedRoleId);
  }, [selectedRoleId]);

  const handleRoleChange = (roleId) => {
    setSelectedRoleId(roleId);
    setSearchParams({ roleId });
  };

  const handleUpdateStep = async (step, statusOverride) => {
    const newStatus = statusOverride || step.status;
    const notes = noteDrafts[step.stepId] ?? '';
    setSavingStepId(step.stepId);
    setError('');
    setMessage('');
    try {
      await roadmapApi.updateStepStatus(step.stepId, { status: newStatus, notes });
      await fetchRoadmap(selectedRoleId);
      setMessage(`Saved progress for "${step.title}".`);
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to save step progress.'));
    } finally {
      setSavingStepId(null);
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Personalized Learning Roadmap</h1>
          <p className="page-subtitle">
            Ordered by your biggest skill gaps first — missing core foundations followed by level-up milestones.
          </p>
        </div>

        <div className="header-actions" style={{ alignItems: 'center' }}>
          <select
            aria-label="Select role for roadmap"
            className="form-select"
            style={{ minWidth: '220px' }}
            value={selectedRoleId}
            onChange={(e) => handleRoleChange(e.target.value)}
          >
            {roles.map((r) => (
              <option key={r.id} value={r.id}>
                {r.name}
              </option>
            ))}
          </select>
          <Link to="/skills" className="btn btn-secondary">
            Update My Skills
          </Link>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {message && <div className="alert alert-success">{message}</div>}

      {loading ? (
        <div className="page-loader">
          <div className="spinner" />
          <p>Building your personalized roadmap...</p>
        </div>
      ) : roadmap ? (
        <>
          <div className="kpi-grid">
            <div className="kpi-card">
              <div className="kpi-label">Roadmap Completion</div>
              <div className="kpi-value" style={{ color: 'var(--primary)' }}>
                {roadmap.roadmapCompletionPercent}%
              </div>
              <div className="progress-track" style={{ marginTop: '8px' }}>
                <div
                  className="progress-fill progress-fill-success"
                  style={{ width: `${roadmap.roadmapCompletionPercent}%` }}
                />
              </div>
            </div>

            <div className="kpi-card">
              <div className="kpi-label">Role Readiness</div>
              <div className="kpi-value">{roadmap.readinessPercent}%</div>
              <div className="kpi-hint">{roadmap.roleName}</div>
            </div>

            <div className="kpi-card">
              <div className="kpi-label">Milestones Done</div>
              <div className="kpi-value" style={{ color: 'var(--success)' }}>
                {roadmap.completedStepsCount} / {roadmap.totalStepsCount}
              </div>
              <div className="kpi-hint">{roadmap.inProgressStepsCount} currently in progress</div>
            </div>

            <div className="kpi-card">
              <div className="kpi-label">Remaining Study Time</div>
              <div className="kpi-value">{roadmap.remainingEstimatedHours}h</div>
              <div className="kpi-hint">of {roadmap.totalEstimatedHours}h estimated total</div>
            </div>
          </div>

          {roadmap.skillGroups.length === 0 ? (
            <div className="card empty-state">
              <h2 style={{ color: 'var(--success)', marginBottom: '8px' }}>
                100% Ready for {roadmap.roleName}!
              </h2>
              <p style={{ maxWidth: '520px', margin: '0 auto 18px' }}>
                You already meet or exceed every required skill for this role. Try exploring another career track or building capstone projects!
              </p>
              <Link to="/roles" className="btn btn-primary">Explore Other Roles</Link>
            </div>
          ) : (
            roadmap.skillGroups.map((group) => (
              <section key={group.skillId} className="card roadmap-group">
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', flexWrap: 'wrap', gap: '12px' }}>
                  <div>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '8px', flexWrap: 'wrap', marginBottom: '6px' }}>
                      <span className="badge badge-indigo">{group.phaseTitle}</span>
                      <span className={statusBadgeClass(group.priority)}>{group.priority} PRIORITY</span>
                      <span className="badge badge-neutral">{group.totalHours}h total</span>
                    </div>
                    <h2 style={{ fontSize: '20px', fontWeight: 800, marginBottom: '4px' }}>
                      {group.skillName}
                    </h2>
                    <p style={{ fontSize: '13.5px', color: 'var(--text-secondary)', margin: 0 }}>
                      Current: <strong>{LEVEL_SHORT[group.currentLevel]}</strong> → Target:{' '}
                      <strong>{LEVEL_SHORT[group.requiredLevel]}</strong> ({group.completedStepsCount} / {group.totalStepsCount} milestones completed)
                    </p>
                  </div>
                </div>

                <div className="roadmap-step-list">
                  {group.steps.map((step) => {
                    const isCompleted = step.status === 'COMPLETED';
                    return (
                      <div
                        key={step.stepId}
                        className={`roadmap-step-card ${isCompleted ? 'roadmap-step-completed' : ''}`}
                      >
                        <div className="roadmap-step-top">
                          <div style={{ flex: 1, minWidth: '240px' }}>
                            <div style={{ display: 'flex', alignItems: 'center', gap: '8px', flexWrap: 'wrap', marginBottom: '4px' }}>
                              <span className="badge badge-primary">{step.resourceType}</span>
                              <span className="badge badge-neutral">Target: {LEVEL_SHORT[step.targetLevel]}</span>
                              <span style={{ fontSize: '12.5px', color: 'var(--text-muted)' }}>
                                {step.provider} · ~{step.estimatedHours}h
                              </span>
                            </div>
                            <div style={{ fontWeight: 700, fontSize: '15.5px', marginBottom: '4px' }}>
                              {step.title}
                            </div>
                            <div style={{ fontSize: '13.5px', color: 'var(--text-secondary)' }}>
                              {step.description}
                            </div>
                          </div>

                          <div className="roadmap-step-controls">
                            <a
                              href={step.resourceUrl}
                              target="_blank"
                              rel="noreferrer"
                              className="btn btn-secondary btn-sm"
                            >
                              Open Resource ↗
                            </a>
                            <select
                              aria-label={`Status for ${step.title}`}
                              className="form-select"
                              style={{ width: 'auto', padding: '6px 10px', fontSize: '13px' }}
                              value={step.status}
                              disabled={savingStepId === step.stepId}
                              onChange={(e) => handleUpdateStep(step, e.target.value)}
                            >
                              {STATUS_OPTIONS.map((opt) => (
                                <option key={opt.value} value={opt.value}>
                                  {opt.label}
                                </option>
                              ))}
                            </select>
                          </div>
                        </div>

                        <div style={{ display: 'flex', gap: '8px', alignItems: 'center' }}>
                          <input
                            type="text"
                            className="form-input"
                            style={{ padding: '7px 10px', fontSize: '13px' }}
                            placeholder="Add personal study notes or project link..."
                            value={noteDrafts[step.stepId] ?? ''}
                            onChange={(e) =>
                              setNoteDrafts((prev) => ({ ...prev, [step.stepId]: e.target.value }))
                            }
                          />
                          <button
                            type="button"
                            className="btn btn-ghost btn-sm"
                            disabled={savingStepId === step.stepId}
                            onClick={() => handleUpdateStep(step)}
                          >
                            Save Note
                          </button>
                        </div>
                      </div>
                    );
                  })}
                </div>
              </section>
            ))
          )}
        </>
      ) : null}
    </div>
  );
}
