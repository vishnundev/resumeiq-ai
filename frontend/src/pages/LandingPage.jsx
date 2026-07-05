import { useEffect, useState } from 'react';
import { FileText, BarChart3, Shield, ArrowRight, Zap, Target, CheckCircle, Users } from 'lucide-react';

function LandingPage() {
  const [isVisible, setIsVisible] = useState(false);

  useEffect(() => {
    setIsVisible(true);
  }, []);

  const features = [
    {
      icon: <BarChart3 size={22} />,
      title: 'ATS Score Analysis',
      description: 'Get a detailed ATS compatibility score with breakdowns across experience, skills, education, and keywords.',
    },
    {
      icon: <Zap size={22} />,
      title: 'Smart Enhancement',
      description: 'Receive AI-driven rewrites for your summary, projects, and skills sections to maximize recruiter impact.',
    },
    {
      icon: <Target size={22} />,
      title: 'Interview Preparation',
      description: 'Generate tailored HR, technical, and project-based interview questions from your resume content.',
    },
    {
      icon: <FileText size={22} />,
      title: 'PDF Reports',
      description: 'Download professional PDF reports with your complete analysis, scores, and improvement suggestions.',
    },
    {
      icon: <Users size={22} />,
      title: 'Multi-Resume Support',
      description: 'Upload and manage multiple resumes, track version history, and compare scores over time.',
    },
    {
      icon: <Shield size={22} />,
      title: 'Secure & Private',
      description: 'Your data is protected with enterprise-grade authentication and role-based access control.',
    },
  ];

  return (
    <div style={{ minHeight: '100vh', background: '#fff' }}>
      {/* Header */}
      <header style={{ padding: '16px 24px', display: 'flex', alignItems: 'center', justifyContent: 'space-between', maxWidth: '1100px', margin: '0 auto' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
          <div style={{ width: '32px', height: '32px', borderRadius: '8px', background: '#2563eb', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
            <Zap size={18} color="#fff" />
          </div>
          <span style={{ fontSize: '18px', fontWeight: 700, color: '#0f172a' }}>
            Resume<span style={{ color: '#2563eb' }}>IQ</span>
          </span>
        </div>
        <nav style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
          <a href="/login" className="btn btn-ghost">Sign In</a>
          <a href="/register" className="btn btn-primary">
            Get Started <ArrowRight size={14} />
          </a>
        </nav>
      </header>

      {/* Hero */}
      <main style={{ maxWidth: '1100px', margin: '0 auto', padding: '0 24px' }}>
        <section
          style={{
            textAlign: 'center',
            padding: '64px 0 48px',
            opacity: isVisible ? 1 : 0,
            transform: isVisible ? 'translateY(0)' : 'translateY(12px)',
            transition: 'all 0.5s ease',
          }}
        >
          <h1 style={{ fontSize: 'clamp(32px, 5vw, 48px)', fontWeight: 800, color: '#0f172a', lineHeight: 1.2, margin: '0 0 16px' }}>
            Analyze and improve
            <br />
            your resume with <span style={{ color: '#2563eb' }}>confidence</span>
          </h1>

          <p style={{ fontSize: '17px', color: '#64748b', maxWidth: '560px', margin: '0 auto 32px', lineHeight: 1.7 }}>
            Upload your resume and get an instant ATS score, actionable feedback,
            section-by-section enhancements, and personalized interview preparation.
          </p>

          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '12px', flexWrap: 'wrap' }}>
            <a href="/register" className="btn btn-primary btn-lg">
              Start Free Analysis <ArrowRight size={16} />
            </a>
            <a href="#features" className="btn btn-secondary btn-lg">
              See How It Works
            </a>
          </div>

          {/* Quick stats */}
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: '16px', maxWidth: '480px', margin: '48px auto 0' }}>
            {[
              { value: 'Instant', label: 'ATS Scoring' },
              { value: '10+', label: 'Analysis Categories' },
              { value: 'PDF', label: 'Downloadable Reports' },
            ].map((stat, i) => (
              <div
                key={i}
                style={{
                  padding: '16px 12px',
                  border: '1px solid #e2e8f0',
                  borderRadius: '12px',
                  textAlign: 'center',
                  opacity: isVisible ? 1 : 0,
                  transform: isVisible ? 'translateY(0)' : 'translateY(8px)',
                  transition: `all 0.4s ease ${0.3 + i * 0.1}s`,
                }}
              >
                <div style={{ fontSize: '20px', fontWeight: 700, color: '#0f172a' }}>{stat.value}</div>
                <div style={{ fontSize: '12px', color: '#64748b', marginTop: '2px' }}>{stat.label}</div>
              </div>
            ))}
          </div>
        </section>

        {/* Features */}
        <section id="features" style={{ padding: '48px 0 64px' }}>
          <h2 style={{ fontSize: '24px', fontWeight: 700, color: '#0f172a', textAlign: 'center', margin: '0 0 6px' }}>
            Everything you need
          </h2>
          <p style={{ color: '#64748b', textAlign: 'center', margin: '0 0 36px', fontSize: '15px' }}>
            A complete toolkit for resume optimization and interview readiness.
          </p>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(300px, 1fr))', gap: '16px' }}>
            {features.map((feature, i) => (
              <div
                key={i}
                style={{
                  padding: '24px',
                  border: '1px solid #e2e8f0',
                  borderRadius: '12px',
                  transition: 'border-color 0.15s, box-shadow 0.15s',
                  opacity: isVisible ? 1 : 0,
                  transform: isVisible ? 'translateY(0)' : 'translateY(8px)',
                  transition: `all 0.4s ease ${0.4 + i * 0.08}s`,
                }}
                onMouseEnter={(e) => { e.currentTarget.style.borderColor = '#cbd5e1'; e.currentTarget.style.boxShadow = '0 4px 6px rgba(0,0,0,0.04)'; }}
                onMouseLeave={(e) => { e.currentTarget.style.borderColor = '#e2e8f0'; e.currentTarget.style.boxShadow = 'none'; }}
              >
                <div style={{ width: '40px', height: '40px', borderRadius: '10px', background: '#eff6ff', display: 'flex', alignItems: 'center', justifyContent: 'center', color: '#2563eb', marginBottom: '14px' }}>
                  {feature.icon}
                </div>
                <h3 style={{ fontSize: '15px', fontWeight: 600, color: '#0f172a', margin: '0 0 6px' }}>{feature.title}</h3>
                <p style={{ fontSize: '14px', color: '#64748b', lineHeight: 1.6, margin: 0 }}>{feature.description}</p>
              </div>
            ))}
          </div>
        </section>

        {/* Footer */}
        <footer style={{ padding: '24px 0', borderTop: '1px solid #e2e8f0', textAlign: 'center' }}>
          <p style={{ fontSize: '13px', color: '#94a3b8', margin: 0 }}>
            &copy; {new Date().getFullYear()} ResumeIQ. All rights reserved.
          </p>
        </footer>
      </main>
    </div>
  );
}

export default LandingPage;
