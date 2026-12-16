import React, { useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { extractErrorMessage, rolesApi, studentSkillsApi } from '../api/client';
import { SKILL_LEVELS, levelBadgeClass } from '../utils/skillLevels';

export default function SkillAssessmentPage() {
  const [catalogSkills, setCatalogSkills] = useState([]);
  const [mySkills, setMySkills] = useState([]);
  const [selectedSkillId, setSelectedSkillId] = useState('');
  const [selectedLevel, setSelectedLevel] = useState('BEGINNER');
  const [activeCategory, setActiveCategory] = useState('All');
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [busyId, setBusyId] = useState(null);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const loadData = async () => {
    try {
      const [catalog, assessed] = await Promise.all([
        rolesApi.getAllSkills(),
        studentSkillsApi.getAll()
      ]);
      setCatalogSkills(catalog);
      setMySkills(assessed);
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to load skill assessment data.'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const assessedIds = useMemo(() => new Set(mySkills.map((s) => s.skillId)), [mySkills]);

  const availableSkills = useMemo(
    () => catalogSkills.filter((s) => !assessedIds.has(s.id)),
    [catalogSkills, assessedIds]
  );

  useEffect(() => {
    if (availableSkills.length > 0 && !availableSkills.some((s) => String(s.id) === selectedSkillId)) {
      setSelectedSkillId(String(availableSkills[0].id));
    } else if (availableSkills.length === 0) {
      setSelectedSkillId('');
    }
  }, [availableSkills, selectedSkillId]);

  const categories = useMemo(() => {
    const unique = Array.from(new Set(mySkills.map((s) => s.skillCategory)));
    return ['All', ...unique];
  }, [mySkills]);

  const visibleSkills = useMemo(() => {
    if (activeCategory === 'All') return mySkills;
    return mySkills.filter((s) => s.skillCategory === activeCategory);
  }, [mySkills, activeCategory]);

  const handleAddSkill = async (e) => {
    e.preventDefault();
    if (!selectedSkillId) return;
    setError('');
    setSuccess('');
    setSubmitting(true);
    try {
      const added = await studentSkillsApi.add({
        skillId: Number(selectedSkillId),
        level: selectedLevel
      });
      setMySkills((prev) => [...prev, added].sort((a, b) => a.skillName.localeCompare(b.skillName)));
      setSuccess(`Added ${added.skillName} (${added.level}).`);
    } catch (err) {
      setError(extractErrorMessage(err, 'Could not add skill.'));
    } finally {
      setSubmitting(false);
    }
  };

  const handleLevelChange = async (entry, newLevel) => {
    if (entry.level === newLevel) return;
    setBusyId(entry.id);
    setError('');
    setSuccess('');
    try {
      const updated = await studentSkillsApi.update(entry.id, { level: newLevel });
      setMySkills((prev) => prev.map((s) => (s.id === entry.id ? updated : s)));
      setSuccess(`Updated ${updated.skillName} to ${updated.level}.`);
    } catch (err) {
      setError(extractErrorMessage(err, 'Could not update skill level.'));
    } finally {
      setBusyId(null);
    }
  };

  const handleDelete = async (entry) => {
    setBusyId(entry.id);
    setError('');
    setSuccess('');
    try {
      await studentSkillsApi.remove(entry.id);
      setMySkills((prev) => prev.filter((s) => s.id !== entry.id));
      setSuccess(`Removed ${entry.skillName} from your assessment.`);
    } catch (err) {
      setError(extractErrorMessage(err, 'Could not remove skill.'));
    } finally {
      setBusyId(null);
    }
  };

  if (loading) {
    return (
      <div className="page-loader">
        <div className="spinner" />
        <p>Loading skill catalog...</p>
      </div>
    );
  }

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Skill Assessment</h1>
          <p className="page-subtitle">
            Rate your current proficiency across predefined skills. Missing skills automatically count as 0 in gap analysis.
          </p>
        </div>
        <div className="header-actions">
          <Link to="/gap-analysis" className="btn btn-primary">
            View Skill Gap Analysis
          </Link>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      <div className="card" style={{ marginBottom: '22px' }}>
        <div className="card-title">Add a Skill to Your Profile</div>
        <div className="card-subtitle">
          Choose from {availableSkills.length} remaining skills in the SkillBridge catalog (duplicates prevented).
        </div>

        {availableSkills.length === 0 ? (
          <div className="alert alert-info" style={{ marginBottom: 0 }}>
            You have assessed all {catalogSkills.length} skills in the catalog! Update or delete any entry below.
          </div>
        ) : (
          <form onSubmit={handleAddSkill} className="add-skill-bar">
            <div className="form-field">
              <label htmlFor="skill-select" className="form-label">Skill</label>
              <select
                id="skill-select"
                className="form-select"
                value={selectedSkillId}
                onChange={(e) => setSelectedSkillId(e.target.value)}
              >
                {availableSkills.map((s) => (
                  <option key={s.id} value={s.id}>
                    {s.name} ({s.category})
                  </option>
                ))}
              </select>
            </div>

            <div className="form-field">
              <label htmlFor="level-select" className="form-label">Proficiency Level</label>
              <select
                id="level-select"
                className="form-select"
                value={selectedLevel}
                onChange={(e) => setSelectedLevel(e.target.value)}
              >
                {SKILL_LEVELS.map((lvl) => (
                  <option key={lvl.value} value={lvl.value}>
                    {lvl.label} ({lvl.numeric})
                  </option>
                ))}
              </select>
            </div>

            <button type="submit" className="btn btn-primary" disabled={submitting}>
              {submitting ? 'Adding...' : '+ Add Skill'}
            </button>
          </form>
        )}
      </div>

      <div className="card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '12px', marginBottom: '14px' }}>
          <div>
            <div className="card-title">Your Assessed Skills ({mySkills.length})</div>
            <div className="card-subtitle" style={{ marginBottom: 0 }}>
              Click Beginner, Intermediate, or Advanced to adjust any skill in real time.
            </div>
          </div>
        </div>

        {mySkills.length > 0 && (
          <div className="tab-strip">
            {categories.map((cat) => (
              <button
                key={cat}
                type="button"
                className={`tab-btn ${activeCategory === cat ? 'tab-btn-active' : ''}`}
                onClick={() => setActiveCategory(cat)}
              >
                {cat}
              </button>
            ))}
          </div>
        )}

        {visibleSkills.length === 0 ? (
          <div className="empty-state">
            <p>No skills added yet. Use the form above to record your current skills.</p>
          </div>
        ) : (
          <div className="table-wrap">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Skill</th>
                  <th>Category</th>
                  <th>Current Badge</th>
                  <th>Update Proficiency</th>
                  <th style={{ textAlign: 'right' }}>Action</th>
                </tr>
              </thead>
              <tbody>
                {visibleSkills.map((entry) => (
                  <tr key={entry.id}>
                    <td>
                      <strong>{entry.skillName}</strong>
                      <div style={{ fontSize: '12.5px', color: 'var(--text-muted)' }}>
                        {entry.skillDescription}
                      </div>
                    </td>
                    <td>
                      <span className="badge badge-neutral">{entry.skillCategory}</span>
                    </td>
                    <td>
                      <span className={levelBadgeClass(entry.level)}>
                        {entry.level} ({entry.levelValue})
                      </span>
                    </td>
                    <td>
                      <div className="skill-level-segment" role="group" aria-label={`Set level for ${entry.skillName}`}>
                        {SKILL_LEVELS.map((lvl) => (
                          <button
                            key={lvl.value}
                            type="button"
                            disabled={busyId === entry.id}
                            className={`level-btn ${entry.level === lvl.value ? 'level-btn-active' : ''}`}
                            onClick={() => handleLevelChange(entry, lvl.value)}
                          >
                            {lvl.label}
                          </button>
                        ))}
                      </div>
                    </td>
                    <td style={{ textAlign: 'right' }}>
                      <button
                        type="button"
                        className="btn btn-danger-ghost btn-sm"
                        disabled={busyId === entry.id}
                        onClick={() => handleDelete(entry)}
                      >
                        Remove
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
