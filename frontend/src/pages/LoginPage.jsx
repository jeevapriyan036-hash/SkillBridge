import React, { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { extractErrorMessage } from '../api/client';

const FEATURED_ROLES = [
  'Java Developer',
  'Python Developer',
  'Frontend Developer',
  'Full Stack Developer',
  'Data Analyst',
  'AI/ML Engineer'
];

export default function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const from = location.state?.from?.pathname || '/dashboard';

  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      await login({ email, password });
      navigate(from, { replace: true });
    } catch (err) {
      setError(extractErrorMessage(err, 'Invalid email or password.'));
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
            Bridge the gap between university coursework and your dream tech role.
          </h1>
          <p className="auth-hero-copy">
            Benchmark your current proficiency against industry role requirements, visualize exact gaps,
            and follow a structured learning roadmap tailored to your target career.
          </p>

          <ul className="auth-feature-list">
            <li>
              <span className="auth-check">✓</span>
              <span>Assess your current level across 20+ core engineering and data skills.</span>
            </li>
            <li>
              <span className="auth-check">✓</span>
              <span>Compare readiness scores across 6 curated university career tracks.</span>
            </li>
            <li>
              <span className="auth-check">✓</span>
              <span>Track phased learning milestones, study hours, and personal notes.</span>
            </li>
          </ul>
        </div>

        <div>
          <div style={{ fontSize: '12px', textTransform: 'uppercase', letterSpacing: '0.06em', opacity: 0.72 }}>
            Supported Career Tracks
          </div>
          <div className="auth-role-pills">
            {FEATURED_ROLES.map((role) => (
              <span key={role} className="auth-role-pill">
                {role}
              </span>
            ))}
          </div>
        </div>
      </section>

      <section className="auth-panel">
        <div className="auth-card">
          <h2>Welcome back</h2>
          <p className="auth-card-subtitle">Sign in with your student account to continue.</p>

          {error && <div className="alert alert-error">{error}</div>}

          <form onSubmit={handleSubmit} className="form-grid">
            <div className="form-field form-field-full">
              <label htmlFor="login-email" className="form-label">Email Address</label>
              <input
                id="login-email"
                type="email"
                className="form-input"
                placeholder="you@university.edu"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
              />
            </div>

            <div className="form-field form-field-full">
              <label htmlFor="login-password" className="form-label">Password</label>
              <input
                id="login-password"
                type="password"
                className="form-input"
                placeholder="Enter your password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
              />
            </div>

            <div className="form-field form-field-full">
              <button type="submit" className="btn btn-primary btn-block" disabled={submitting}>
                {submitting ? 'Signing in...' : 'Sign In'}
              </button>
            </div>
          </form>

          <div className="auth-footer">
            New to SkillBridge? <Link to="/register">Create a student account</Link>
          </div>
        </div>
      </section>
    </div>
  );
}
