import React, { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import {
  Bar,
  BarChart,
  CartesianGrid,
  Legend,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis
} from 'recharts';
import { extractErrorMessage, gapApi, profileApi, rolesApi } from '../api/client';
import { LEVEL_SHORT, levelBadgeClass, statusBadgeClass } from '../utils/skillLevels';

export default function SkillGapPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const queryRoleId = searchParams.get('roleId');

  const [roles, setRoles] = useState([]);
  const [selectedRoleId, setSelectedRoleId] = useState(queryRoleId || '');
  const [analysis, setAnalysis] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    async function init() {
      try {
        const [roleList, profile] = await Promise.all([
          rolesApi.getAllRoles(),
          profileApi.getProfile()
        ]);
        if (!active) return;
        setRoles(roleList);

        const initialRoleId =
          queryRoleId ||
          (profile.targetCareerRoleId ? String(profile.targetCareerRoleId) : '') ||
          (roleList[0] ? String(roleList[0].id) : '');

        setSelectedRoleId(initialRoleId);
      } catch (err) {
        if (active) setError(extractErrorMessage(err, 'Failed to load roles.'));
      }
    }
    init();
    return () => {
      active = false;
    };
  }, [queryRoleId]);

  useEffect(() => {
    if (!selectedRoleId) {
      setLoading(false);
      return;
    }
    let active = true;
    setLoading(true);
    setError('');
    gapApi
      .analyze(Number(selectedRoleId))
      .then((res) => {
        if (active) setAnalysis(res);
      })
      .catch((err) => {
        if (active) setError(extractErrorMessage(err, 'Unable to compute skill gap analysis.'));
      })
      .finally(() => {
        if (active) setLoading(false);
      });

    return () => {
      active = false;
    };
  }, [selectedRoleId]);

  const handleRoleSwitch = (roleId) => {
    setSelectedRoleId(roleId);
    setSearchParams({ roleId });
  };

  const chartData = (analysis?.items || []).map((item) => ({
    skill: item.skillName,
    Current: item.currentValue,
    Required: item.requiredValue
  }));

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Skill Gap Analysis</h1>
          <p className="page-subtitle">
            Level scoring: Missing = 0, Beginner = 1, Intermediate = 2, Advanced = 3.
          </p>
        </div>

        <div className="header-actions" style={{ alignItems: 'center' }}>
          <select
            aria-label="Select career role to analyze"
            className="form-select"
            style={{ minWidth: '220px' }}
            value={selectedRoleId}
            onChange={(e) => handleRoleSwitch(e.target.value)}
          >
            {roles.map((r) => (
              <option key={r.id} value={r.id}>
                {r.name}
              </option>
            ))}
          </select>
          <Link
            to={selectedRoleId ? `/roadmap?roleId=${selectedRoleId}` : '/roadmap'}
            className="btn btn-primary"
          >
            Generate Roadmap
          </Link>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      {loading ? (
        <div className="page-loader">
          <div className="spinner" />
          <p>Calculating skill gaps...</p>
        </div>
      ) : analysis ? (
        <>
          <div className="kpi-grid">
            <div className="kpi-card">
              <div className="kpi-label">Overall Readiness</div>
              <div className="kpi-value" style={{ color: 'var(--primary)' }}>
                {analysis.overallReadinessPercent}%
              </div>
              <div className="progress-track" style={{ marginTop: '8px' }}>
                <div
                  className={`progress-fill ${analysis.overallReadinessPercent >= 80 ? 'progress-fill-success' : ''}`}
                  style={{ width: `${analysis.overallReadinessPercent}%` }}
                />
              </div>
            </div>

            <div className="kpi-card">
              <div className="kpi-label">Skill Points Earned</div>
              <div className="kpi-value">
                {analysis.earnedPoints} / {analysis.totalRequiredPoints}
              </div>
              <div className="kpi-hint">Capped at role requirement per skill</div>
            </div>

            <div className="kpi-card">
              <div className="kpi-label">Skills Ready</div>
              <div className="kpi-value" style={{ color: 'var(--success)' }}>
                {analysis.skillsMetCount} / {analysis.totalRequiredSkills}
              </div>
              <div className="kpi-hint">{analysis.skillsPartialCount} partially met</div>
            </div>

            <div className="kpi-card">
              <div className="kpi-label">Missing Skills</div>
              <div className="kpi-value" style={{ color: analysis.skillsMissingCount > 0 ? 'var(--danger)' : 'var(--success)' }}>
                {analysis.skillsMissingCount}
              </div>
              <div className="kpi-hint">Requires foundational learning</div>
            </div>
          </div>

          <div className="card" style={{ marginBottom: '22px' }}>
            <div className="card-title">Current vs. Required Proficiency ({analysis.roleName})</div>
            <div className="card-subtitle">{analysis.roleDescription}</div>

            <div style={{ width: '100%', height: 300 }}>
              <ResponsiveContainer>
                <BarChart data={chartData} margin={{ top: 10, right: 16, left: -12, bottom: 10 }}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                  <XAxis dataKey="skill" tick={{ fill: '#334155', fontSize: 12 }} />
                  <YAxis domain={[0, 3]} ticks={[0, 1, 2, 3]} tick={{ fontSize: 12 }} />
                  <Tooltip />
                  <Legend />
                  <Bar dataKey="Current" name="Your Level" fill="#2563eb" radius={[5, 5, 0, 0]} />
                  <Bar dataKey="Required" name="Required Level" fill="#cbd5e1" radius={[5, 5, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          </div>

          <div className="card">
            <div className="card-title">Detailed Skill-by-Skill Scorecard</div>
            <div className="card-subtitle">
              Per-skill readiness score = min(Current, Required) / Required × 100%
            </div>

            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Skill</th>
                    <th>Your Level</th>
                    <th>Required</th>
                    <th>Gap</th>
                    <th>Skill Score</th>
                    <th>Status</th>
                    <th>Why It Matters</th>
                  </tr>
                </thead>
                <tbody>
                  {analysis.items.map((item) => (
                    <tr key={item.skillId}>
                      <td>
                        <strong>{item.skillName}</strong>
                        <div style={{ fontSize: '12px', color: 'var(--text-muted)' }}>{item.skillCategory}</div>
                      </td>
                      <td>
                        <span className={levelBadgeClass(item.currentLevel)}>
                          {LEVEL_SHORT[item.currentLevel]} ({item.currentValue})
                        </span>
                      </td>
                      <td>
                        <span className="badge badge-neutral">
                          {LEVEL_SHORT[item.requiredLevel]} ({item.requiredValue})
                        </span>
                      </td>
                      <td>
                        <strong style={{ color: item.gap > 0 ? 'var(--danger)' : 'var(--success)' }}>
                          {item.gap > 0 ? `-${item.gap}` : '0'}
                        </strong>
                      </td>
                      <td style={{ minWidth: '120px' }}>
                        <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                          <div className="progress-track" style={{ flex: 1 }}>
                            <div
                              className={`progress-fill ${item.gap === 0 ? 'progress-fill-success' : ''}`}
                              style={{ width: `${item.skillScorePercent}%` }}
                            />
                          </div>
                          <span style={{ fontSize: '12.5px', fontWeight: 700, minWidth: '40px' }}>
                            {item.skillScorePercent}%
                          </span>
                        </div>
                      </td>
                      <td>
                        <span className={statusBadgeClass(item.status)}>{item.status}</span>
                      </td>
                      <td style={{ fontSize: '13px', color: 'var(--text-secondary)', maxWidth: '280px' }}>
                        {item.rationale}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </>
      ) : null}
    </div>
  );
}
