import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Bar,
  BarChart,
  CartesianGrid,
  Legend,
  PolarAngleAxis,
  PolarGrid,
  PolarRadiusAxis,
  Radar,
  RadarChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis
} from 'recharts';
import { gapApi, profileApi, roadmapApi, studentSkillsApi, extractErrorMessage } from '../api/client';
import { LEVEL_SHORT, statusBadgeClass } from '../utils/skillLevels';

export default function DashboardPage() {
  const [profile, setProfile] = useState(null);
  const [skills, setSkills] = useState([]);
  const [rolesOverview, setRolesOverview] = useState([]);
  const [gapAnalysis, setGapAnalysis] = useState(null);
  const [roadmap, setRoadmap] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;

    async function loadDashboard() {
      setLoading(true);
      setError('');
      try {
        const [prof, mySkills, overview] = await Promise.all([
          profileApi.getProfile(),
          studentSkillsApi.getAll(),
          gapApi.overview()
        ]);
        if (!active) return;

        setProfile(prof);
        setSkills(mySkills);
        setRolesOverview(overview);

        if (prof.targetCareerRoleId) {
          const [gap, map] = await Promise.all([
            gapApi.analyze(prof.targetCareerRoleId),
            roadmapApi.getRoadmap(prof.targetCareerRoleId)
          ]);
          if (!active) return;
          setGapAnalysis(gap);
          setRoadmap(map);
        }
      } catch (err) {
        if (active) {
          setError(extractErrorMessage(err, 'Unable to load dashboard data.'));
        }
      } finally {
        if (active) setLoading(false);
      }
    }

    loadDashboard();
    return () => {
      active = false;
    };
  }, []);

  if (loading) {
    return (
      <div className="page-loader">
        <div className="spinner" />
        <p>Analyzing your skills and career readiness...</p>
      </div>
    );
  }

  const radarData = (gapAnalysis?.items || []).map((item) => ({
    skill: item.skillName,
    Current: item.currentValue,
    Required: item.requiredValue
  }));

  const roleBarData = rolesOverview.map((r) => ({
    name: r.roleName.replace(' Developer', '').replace(' Engineer', ''),
    fullName: r.roleName,
    Readiness: r.readinessPercent
  }));

  const topGaps = (gapAnalysis?.items || [])
    .filter((i) => i.gap > 0)
    .sort((a, b) => b.gap - a.gap || a.currentValue - b.currentValue)
    .slice(0, 4);

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Welcome back, {profile?.name}</h1>
          <p className="page-subtitle">
            {profile?.college ? `${profile.college}` : 'Student Workspace'}
            {profile?.degree ? ` · ${profile.degree}` : ''}
            {profile?.yearOfStudy ? ` (${profile.yearOfStudy})` : ''}
          </p>
        </div>
        <div className="header-actions">
          <Link to="/skills" className="btn btn-secondary">
            Manage Skills ({skills.length})
          </Link>
          <Link to="/roadmap" className="btn btn-primary">
            Open Learning Roadmap
          </Link>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      {!profile?.targetCareerRoleId && (
        <div className="alert alert-info" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '12px' }}>
          <span>
            You haven&apos;t chosen a target career role yet. Pick one to unlock personalized skill gap scoring and your roadmap.
          </span>
          <Link to="/roles" className="btn btn-primary btn-sm">
            Choose Career Role
          </Link>
        </div>
      )}

      <div className="kpi-grid">
        <div className="kpi-card">
          <div className="kpi-label">Target Role Readiness</div>
          <div className="kpi-value" style={{ color: 'var(--primary)' }}>
            {gapAnalysis ? `${gapAnalysis.overallReadinessPercent}%` : '—'}
          </div>
          <div className="kpi-hint">
            {gapAnalysis ? gapAnalysis.roleName : 'Select a role to score'}
          </div>
        </div>

        <div className="kpi-card">
          <div className="kpi-label">Skills Meeting Target</div>
          <div className="kpi-value" style={{ color: 'var(--success)' }}>
            {gapAnalysis ? `${gapAnalysis.skillsMetCount} / ${gapAnalysis.totalRequiredSkills}` : `${skills.length}`}
          </div>
          <div className="kpi-hint">
            {gapAnalysis
              ? `${gapAnalysis.skillsPartialCount} partial · ${gapAnalysis.skillsMissingCount} missing`
              : 'Assessed skills saved'}
          </div>
        </div>

        <div className="kpi-card">
          <div className="kpi-label">Roadmap Progress</div>
          <div className="kpi-value" style={{ color: 'var(--indigo)' }}>
            {roadmap ? `${roadmap.roadmapCompletionPercent}%` : '—'}
          </div>
          <div className="kpi-hint">
            {roadmap
              ? `${roadmap.completedStepsCount} of ${roadmap.totalStepsCount} steps done`
              : 'Waiting for target role'}
          </div>
        </div>

        <div className="kpi-card">
          <div className="kpi-label">Remaining Study Effort</div>
          <div className="kpi-value">
            {roadmap ? `${roadmap.remainingEstimatedHours}h` : '—'}
          </div>
          <div className="kpi-hint">
            {roadmap ? `${roadmap.totalEstimatedHours}h total roadmap` : 'Based on gap milestones'}
          </div>
        </div>
      </div>

      <div className="grid-2">
        <div className="card">
          <div className="card-title">Skill Readiness Radar</div>
          <div className="card-subtitle">
            {gapAnalysis
              ? `Your current proficiency vs. ${gapAnalysis.roleName} requirements (0–3 scale)`
              : 'Select a target role to compare your skill profile'}
          </div>

          {radarData.length > 0 ? (
            <div style={{ width: '100%', height: 310 }}>
              <ResponsiveContainer>
                <RadarChart data={radarData}>
                  <PolarGrid stroke="#e2e8f0" />
                  <PolarAngleAxis dataKey="skill" tick={{ fill: '#334155', fontSize: 12 }} />
                  <PolarRadiusAxis domain={[0, 3]} tickCount={4} tick={{ fontSize: 11 }} />
                  <Radar
                    name="Required"
                    dataKey="Required"
                    stroke="#94a3b8"
                    fill="#94a3b8"
                    fillOpacity={0.22}
                  />
                  <Radar
                    name="Your Level"
                    dataKey="Current"
                    stroke="#2563eb"
                    fill="#2563eb"
                    fillOpacity={0.42}
                  />
                  <Legend />
                  <Tooltip />
                </RadarChart>
              </ResponsiveContainer>
            </div>
          ) : (
            <div className="empty-state">
              <p>Pick a target role in Career Roles to see your radar breakdown.</p>
              <Link to="/roles" className="btn btn-primary btn-sm">Explore Career Roles</Link>
            </div>
          )}
        </div>

        <div className="card">
          <div className="card-title">Readiness Across All 6 Career Roles</div>
          <div className="card-subtitle">
            Discover how well your current skills align with each seeded role
          </div>

          <div style={{ width: '100%', height: 310 }}>
            <ResponsiveContainer>
              <BarChart data={roleBarData} margin={{ top: 10, right: 16, left: -12, bottom: 10 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                <XAxis dataKey="name" tick={{ fill: '#334155', fontSize: 12 }} />
                <YAxis domain={[0, 100]} unit="%" tick={{ fontSize: 12 }} />
                <Tooltip
                  formatter={(val) => [`${val}%`, 'Readiness']}
                  labelFormatter={(_, payload) => payload?.[0]?.payload?.fullName || ''}
                />
                <Bar dataKey="Readiness" fill="#4f46e5" radius={[6, 6, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      {gapAnalysis && (
        <div className="card">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '12px', marginBottom: '12px' }}>
            <div>
              <div className="card-title">Top Priority Gaps for {gapAnalysis.roleName}</div>
              <div className="card-subtitle" style={{ marginBottom: 0 }}>
                Focus on these skills first to raise your readiness score fastest.
              </div>
            </div>
            <Link to="/gap-analysis" className="btn btn-secondary btn-sm">
              Full Gap Report
            </Link>
          </div>

          {topGaps.length === 0 ? (
            <div className="alert alert-success" style={{ marginBottom: 0 }}>
              Congratulations! You meet or exceed every required skill for <strong>{gapAnalysis.roleName}</strong>.
            </div>
          ) : (
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Skill</th>
                    <th>Current Level</th>
                    <th>Required Level</th>
                    <th>Gap</th>
                    <th>Score</th>
                    <th>Priority</th>
                  </tr>
                </thead>
                <tbody>
                  {topGaps.map((item) => (
                    <tr key={item.skillId}>
                      <td>
                        <strong>{item.skillName}</strong>
                        <div style={{ fontSize: '12px', color: 'var(--text-muted)' }}>{item.skillCategory}</div>
                      </td>
                      <td>{LEVEL_SHORT[item.currentLevel]} ({item.currentValue})</td>
                      <td>{LEVEL_SHORT[item.requiredLevel]} ({item.requiredValue})</td>
                      <td><strong>-{item.gap}</strong></td>
                      <td>{item.skillScorePercent}%</td>
                      <td>
                        <span className={statusBadgeClass(item.priority)}>{item.priority}</span>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}
    </div>
  );
}
