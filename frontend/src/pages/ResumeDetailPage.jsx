import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import axiosInstance from '../api/axios';
import { FullPageSpinner } from '../components/LoadingSpinner';
import LoadingSpinner from '../components/LoadingSpinner';
import ScoreGauge from '../components/ScoreGauge';
import {
  ArrowLeft, Download, BarChart3, Sparkles, MessageSquare, Clock,
  RefreshCw, Copy, Check, ChevronDown, ChevronRight, Lightbulb,
  AlertTriangle, Zap, Target,
} from 'lucide-react';
import { Radar } from 'react-chartjs-2';
import {
  Chart as ChartJS, RadialLinearScale, PointElement, LineElement, Filler, Tooltip,
} from 'chart.js';
import toast from 'react-hot-toast';

ChartJS.register(RadialLinearScale, PointElement, LineElement, Filler, Tooltip);

const TABS = [
  { id: 'analysis', label: 'Analysis', icon: BarChart3 },
  { id: 'enhancements', label: 'Enhancements', icon: Sparkles },
  { id: 'interview', label: 'Interview Prep', icon: MessageSquare },
];

export default function ResumeDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [resume, setResume] = useState(null);
  const [loading, setLoading] = useState(true);
  const [activeTab, setActiveTab] = useState('analysis');

  useEffect(() => {
    const fetchDetail = async () => {
      try { const res = await axiosInstance.get(`/resumes/${id}`); setResume(res.data.data); }
      catch { toast.error('Failed to load resume'); navigate('/resumes'); }
      finally { setLoading(false); }
    };
    fetchDetail();
  }, [id, navigate]);

  const handleDownloadReport = async () => {
    try {
      const res = await axiosInstance.get(`/resumes/${id}/report`, { responseType: 'blob' });
      const url = window.URL.createObjectURL(new Blob([res.data]));
      const a = document.createElement('a');
      a.href = url; a.download = `ResumeIQ_Report_${id}.pdf`; a.click();
      window.URL.revokeObjectURL(url);
      toast.success('Report downloaded!');
    } catch { toast.error('Failed to download report. Make sure analysis is complete.'); }
  };

  if (loading) return <FullPageSpinner />;
  if (!resume) return null;

  const getStatusBadge = (status) => {
    const map = { UPLOADED: 'badge-info', ANALYZED: 'badge-success', PROCESSING: 'badge-warning', FAILED: 'badge-danger' };
    return map[status] || 'badge-neutral';
  };

  return (
    <div className="page-container animate-fade-in">
      <div style={{ marginBottom: '20px' }}>
        <button className="btn btn-ghost btn-sm" onClick={() => navigate('/resumes')} style={{ marginBottom: '12px' }}>
          <ArrowLeft size={15} /> Back to Resumes
        </button>
        <div className="page-header">
          <div>
            <h1 className="page-title">{resume.resumeTitle}</h1>
            <div style={{ display: 'flex', gap: '10px', alignItems: 'center', flexWrap: 'wrap', marginTop: '6px' }}>
              <span className={`badge ${getStatusBadge(resume.status)}`}>{resume.status}</span>
              <span style={{ fontSize: '13px', color: '#64748b' }}>{resume.originalFilename} · {resume.fileType?.toUpperCase()}</span>
              <span style={{ fontSize: '13px', color: '#94a3b8', display: 'flex', alignItems: 'center', gap: '4px' }}>
                <Clock size={12} /> {new Date(resume.createdAt).toLocaleDateString()}
              </span>
            </div>
          </div>
          <button className="btn btn-primary" onClick={handleDownloadReport}>
            <Download size={15} /> PDF Report
          </button>
        </div>
      </div>

      <div className="tabs">
        {TABS.map(({ id: tabId, label, icon: Icon }) => (
          <button key={tabId} className={`tab ${activeTab === tabId ? 'tab-active' : ''}`} onClick={() => setActiveTab(tabId)}>
            <Icon size={15} /> {label}
          </button>
        ))}
      </div>

      <div style={{ marginTop: '20px' }}>
        {activeTab === 'analysis' && <AnalysisTab resumeId={id} />}
        {activeTab === 'enhancements' && <EnhancementsTab resumeId={id} />}
        {activeTab === 'interview' && <InterviewPrepTab resumeId={id} />}
      </div>
    </div>
  );
}

/* ============= Analysis Tab ============= */
function AnalysisTab({ resumeId }) {
  const [analysis, setAnalysis] = useState(null);
  const [loading, setLoading] = useState(true);
  const [analyzing, setAnalyzing] = useState(false);

  const fetchAnalysis = async () => {
    try { const res = await axiosInstance.get(`/resumes/${resumeId}/analysis`); setAnalysis(res.data.data); }
    catch { setAnalysis(null); }
    finally { setLoading(false); }
  };

  useEffect(() => { fetchAnalysis(); }, [resumeId]);

  const handleAnalyze = async (reanalyze = false) => {
    setAnalyzing(true);
    try {
      const endpoint = reanalyze ? `/resumes/${resumeId}/reanalyze` : `/resumes/${resumeId}/analyze`;
      const res = await axiosInstance.post(endpoint);
      setAnalysis(res.data.data);
      toast.success(reanalyze ? 'Resume reanalyzed!' : 'Resume analyzed!');
    } catch (err) { toast.error(err.response?.data?.message || 'Analysis failed'); }
    finally { setAnalyzing(false); }
  };

  if (loading) return <FullPageSpinner />;

  if (!analysis) {
    return (
      <div className="card" style={{ padding: '40px', textAlign: 'center' }}>
        <BarChart3 size={40} style={{ color: '#94a3b8', margin: '0 auto 12px', display: 'block' }} />
        <h3 style={{ fontSize: '16px', fontWeight: 600, color: '#0f172a', marginBottom: '6px' }}>No analysis yet</h3>
        <p style={{ fontSize: '14px', color: '#64748b', marginBottom: '20px' }}>
          Run an analysis to get your ATS score, feedback, and improvement suggestions.
        </p>
        <button className="btn btn-primary" onClick={() => handleAnalyze(false)} disabled={analyzing}>
          {analyzing ? <LoadingSpinner size={16} /> : <><Zap size={15} /> Analyze Resume</>}
        </button>
      </div>
    );
  }

  const breakdownLabels = analysis.scoreBreakdown ? Object.keys(analysis.scoreBreakdown) : [];
  const breakdownValues = analysis.scoreBreakdown ? Object.values(analysis.scoreBreakdown) : [];

  const radarData = {
    labels: breakdownLabels.map((l) => l.charAt(0).toUpperCase() + l.slice(1).replace(/_/g, ' ')),
    datasets: [{
      label: 'Score',
      data: breakdownValues,
      backgroundColor: 'rgba(37, 99, 235, 0.08)',
      borderColor: '#2563eb',
      pointBackgroundColor: '#2563eb',
      pointBorderColor: '#fff',
      pointRadius: 3,
      borderWidth: 2,
    }],
  };

  const radarOptions = {
    responsive: true,
    maintainAspectRatio: false,
    scales: {
      r: {
        beginAtZero: true, max: 100,
        ticks: { stepSize: 20, color: '#94a3b8', backdropColor: 'transparent', font: { size: 10 } },
        grid: { color: '#e2e8f0' },
        angleLines: { color: '#e2e8f0' },
        pointLabels: { color: '#475569', font: { size: 11, family: 'Inter' } },
      },
    },
    plugins: { legend: { display: false } },
  };

  return (
    <div>
      <div className="analysis-top-grid">
        <div className="card" style={{ padding: '24px', display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center' }}>
          <ScoreGauge score={analysis.atsScore || 0} size={160} />
          <button className="btn btn-secondary btn-sm" style={{ marginTop: '16px' }} onClick={() => handleAnalyze(true)} disabled={analyzing}>
            {analyzing ? <LoadingSpinner size={14} /> : <><RefreshCw size={13} /> Re-analyze</>}
          </button>
        </div>

        {breakdownLabels.length > 0 && (
          <div className="card" style={{ padding: '24px' }}>
            <h3 className="card-title" style={{ marginBottom: '12px' }}>Score Breakdown</h3>
            <div style={{ height: '240px' }}>
              <Radar data={radarData} options={radarOptions} />
            </div>
          </div>
        )}
      </div>

      {analysis.summary && (
        <div className="card" style={{ padding: '20px', marginTop: '16px' }}>
          <h3 className="card-title" style={{ marginBottom: '8px' }}>Summary</h3>
          <p style={{ fontSize: '14px', color: '#475569', lineHeight: 1.7, margin: 0 }}>{analysis.summary}</p>
        </div>
      )}

      <div className="analysis-two-col" style={{ marginTop: '16px' }}>
        {analysis.strengths?.length > 0 && (
          <div className="card" style={{ padding: '20px' }}>
            <h3 className="card-title" style={{ marginBottom: '10px', display: 'flex', alignItems: 'center', gap: '6px' }}>
              <Check size={15} style={{ color: '#059669' }} /> Strengths
            </h3>
            <ul className="analysis-list success-list">
              {analysis.strengths.map((s, i) => <li key={i}>{s}</li>)}
            </ul>
          </div>
        )}
        {analysis.weaknesses?.length > 0 && (
          <div className="card" style={{ padding: '20px' }}>
            <h3 className="card-title" style={{ marginBottom: '10px', display: 'flex', alignItems: 'center', gap: '6px' }}>
              <AlertTriangle size={15} style={{ color: '#d97706' }} /> Weaknesses
            </h3>
            <ul className="analysis-list warning-list">
              {analysis.weaknesses.map((w, i) => <li key={i}>{w}</li>)}
            </ul>
          </div>
        )}
      </div>

      <div className="analysis-two-col" style={{ marginTop: '16px' }}>
        {analysis.missingSkills?.length > 0 && (
          <div className="card" style={{ padding: '20px' }}>
            <h3 className="card-title" style={{ marginBottom: '10px', display: 'flex', alignItems: 'center', gap: '6px' }}>
              <Target size={15} style={{ color: '#dc2626' }} /> Missing Skills
            </h3>
            <div className="tag-list">{analysis.missingSkills.map((s, i) => <span key={i} className="badge badge-danger">{s}</span>)}</div>
          </div>
        )}
        {analysis.keywords?.length > 0 && (
          <div className="card" style={{ padding: '20px' }}>
            <h3 className="card-title" style={{ marginBottom: '10px', display: 'flex', alignItems: 'center', gap: '6px' }}>
              <Zap size={15} style={{ color: '#2563eb' }} /> Keywords Found
            </h3>
            <div className="tag-list">{analysis.keywords.map((k, i) => <span key={i} className="badge badge-info">{k}</span>)}</div>
          </div>
        )}
      </div>

      {analysis.grammarIssues?.length > 0 && (
        <div className="card" style={{ padding: '20px', marginTop: '16px' }}>
          <h3 className="card-title" style={{ marginBottom: '10px' }}>Grammar Issues</h3>
          <ul className="analysis-list warning-list">{analysis.grammarIssues.map((g, i) => <li key={i}>{g}</li>)}</ul>
        </div>
      )}

      {analysis.formattingFeedback && (
        <div className="card" style={{ padding: '20px', marginTop: '16px' }}>
          <h3 className="card-title" style={{ marginBottom: '8px' }}>Formatting Feedback</h3>
          <p style={{ fontSize: '14px', color: '#475569', lineHeight: 1.7, margin: 0 }}>{analysis.formattingFeedback}</p>
        </div>
      )}

      {analysis.suggestions?.length > 0 && (
        <div className="card" style={{ padding: '20px', marginTop: '16px' }}>
          <h3 className="card-title" style={{ marginBottom: '10px', display: 'flex', alignItems: 'center', gap: '6px' }}>
            <Lightbulb size={15} style={{ color: '#d97706' }} /> Suggestions
          </h3>
          <ul className="analysis-list">{analysis.suggestions.map((s, i) => <li key={i}>{s}</li>)}</ul>
        </div>
      )}
    </div>
  );
}

/* ============= Enhancements Tab ============= */
function EnhancementsTab({ resumeId }) {
  const [enhancements, setEnhancements] = useState([]);
  const [loading, setLoading] = useState(true);
  const [generating, setGenerating] = useState(null);
  const [copiedId, setCopiedId] = useState(null);

  useEffect(() => {
    const fetch = async () => {
      try { const res = await axiosInstance.get(`/resumes/${resumeId}/enhancements`); setEnhancements(res.data.data || []); }
      catch { setEnhancements([]); }
      finally { setLoading(false); }
    };
    fetch();
  }, [resumeId]);

  const handleGenerate = async (type) => {
    setGenerating(type);
    try {
      const res = await axiosInstance.post(`/resumes/${resumeId}/enhance`, { type });
      const newEnhancement = res.data.data;
      setEnhancements((prev) => {
        const idx = prev.findIndex((e) => e.enhancementType === type);
        if (idx >= 0) { const updated = [...prev]; updated[idx] = newEnhancement; return updated; }
        return [...prev, newEnhancement];
      });
      toast.success(`${type} enhanced!`);
    } catch (err) { toast.error(err.response?.data?.message || 'Enhancement failed'); }
    finally { setGenerating(null); }
  };

  const handleCopy = async (text, id) => {
    try {
      await navigator.clipboard.writeText(text);
      setCopiedId(id);
      setTimeout(() => setCopiedId(null), 2000);
      toast.success('Copied to clipboard');
    } catch { toast.error('Failed to copy'); }
  };

  if (loading) return <FullPageSpinner />;

  const types = ['SUMMARY', 'PROJECTS', 'SKILLS'];

  return (
    <div>
      <div className="card" style={{ padding: '18px', marginBottom: '20px' }}>
        <h3 className="card-title" style={{ marginBottom: '8px' }}>Generate Enhancements</h3>
        <p style={{ fontSize: '13px', color: '#64748b', marginBottom: '14px' }}>
          Rewrite sections of your resume for maximum impact.
        </p>
        <div style={{ display: 'flex', gap: '10px', flexWrap: 'wrap' }}>
          {types.map((t) => (
            <button key={t} className="btn btn-secondary" onClick={() => handleGenerate(t)} disabled={generating !== null}>
              {generating === t ? <LoadingSpinner size={14} /> : <Sparkles size={13} />}
              {t.charAt(0) + t.slice(1).toLowerCase()}
            </button>
          ))}
        </div>
      </div>

      {enhancements.length === 0 ? (
        <div className="card" style={{ padding: '40px', textAlign: 'center' }}>
          <Sparkles size={36} style={{ color: '#94a3b8', marginBottom: '10px' }} />
          <p style={{ fontSize: '14px', color: '#64748b' }}>No enhancements generated yet. Click a button above to get started.</p>
        </div>
      ) : (
        enhancements.map((e) => (
          <div key={e.id} className="card" style={{ padding: '20px', marginBottom: '14px' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '14px' }}>
              <span className="badge badge-info">{e.enhancementType}</span>
              <span style={{ fontSize: '12px', color: '#94a3b8' }}>{new Date(e.generatedAt).toLocaleString()}</span>
            </div>
            <div className="enhancement-compare">
              <div className="enhancement-col">
                <h4 style={{ fontSize: '12px', color: '#64748b', textTransform: 'uppercase', letterSpacing: '0.04em', marginBottom: '6px' }}>Original</h4>
                <div className="enhancement-content">{e.originalContent || 'Content not available'}</div>
              </div>
              <div className="enhancement-col enhanced">
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '6px' }}>
                  <h4 style={{ fontSize: '12px', color: '#059669', textTransform: 'uppercase', letterSpacing: '0.04em', margin: 0 }}>Enhanced</h4>
                  <button className="btn btn-ghost btn-sm" onClick={() => handleCopy(e.enhancedContent, e.id)} title="Copy">
                    {copiedId === e.id ? <Check size={14} style={{ color: '#059669' }} /> : <Copy size={14} />}
                  </button>
                </div>
                <div className="enhancement-content">{e.enhancedContent}</div>
              </div>
            </div>
          </div>
        ))
      )}
    </div>
  );
}

/* ============= Interview Prep Tab ============= */
function InterviewPrepTab({ resumeId }) {
  const [preps, setPreps] = useState([]);
  const [loading, setLoading] = useState(true);
  const [generating, setGenerating] = useState(null);
  const [expanded, setExpanded] = useState({});

  useEffect(() => {
    const fetch = async () => {
      try { const res = await axiosInstance.get(`/resumes/${resumeId}/interview-prep`); setPreps(res.data.data || []); }
      catch { setPreps([]); }
      finally { setLoading(false); }
    };
    fetch();
  }, [resumeId]);

  const handleGenerate = async (difficulty) => {
    setGenerating(difficulty);
    try {
      const res = await axiosInstance.post(`/resumes/${resumeId}/interview-prep`, { difficulty });
      const newPrep = res.data.data;
      setPreps((prev) => {
        const idx = prev.findIndex((p) => p.difficulty === difficulty);
        if (idx >= 0) { const updated = [...prev]; updated[idx] = newPrep; return updated; }
        return [...prev, newPrep];
      });
      toast.success(`${difficulty} questions generated!`);
    } catch (err) { toast.error(err.response?.data?.message || 'Generation failed'); }
    finally { setGenerating(null); }
  };

  const toggleExpand = (key) => setExpanded((prev) => ({ ...prev, [key]: !prev[key] }));

  if (loading) return <FullPageSpinner />;

  const difficulties = ['EASY', 'MEDIUM', 'HARD'];
  const diffColors = { EASY: '#059669', MEDIUM: '#d97706', HARD: '#dc2626' };

  return (
    <div>
      <div className="card" style={{ padding: '18px', marginBottom: '20px' }}>
        <h3 className="card-title" style={{ marginBottom: '8px' }}>Generate Interview Questions</h3>
        <p style={{ fontSize: '13px', color: '#64748b', marginBottom: '14px' }}>
          Get tailored HR, technical, and project-based interview questions from your resume.
        </p>
        <div style={{ display: 'flex', gap: '10px', flexWrap: 'wrap' }}>
          {difficulties.map((d) => (
            <button key={d} className="btn btn-secondary" onClick={() => handleGenerate(d)} disabled={generating !== null}>
              {generating === d ? <LoadingSpinner size={14} /> : <MessageSquare size={13} />}
              {d.charAt(0) + d.slice(1).toLowerCase()}
            </button>
          ))}
        </div>
      </div>

      {preps.length === 0 ? (
        <div className="card" style={{ padding: '40px', textAlign: 'center' }}>
          <MessageSquare size={36} style={{ color: '#94a3b8', marginBottom: '10px' }} />
          <p style={{ fontSize: '14px', color: '#64748b' }}>No interview questions generated yet. Pick a difficulty level above.</p>
        </div>
      ) : (
        preps.map((prep) => (
          <div key={prep.id} className="card" style={{ padding: '20px', marginBottom: '14px' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
              <h3 className="card-title" style={{ margin: 0, display: 'flex', alignItems: 'center', gap: '6px' }}>
                <span className={`badge ${prep.difficulty === 'EASY' ? 'badge-success' : prep.difficulty === 'MEDIUM' ? 'badge-warning' : 'badge-danger'}`}>{prep.difficulty}</span>
                Interview Questions
              </h3>
              <span style={{ fontSize: '12px', color: '#94a3b8' }}>{new Date(prep.generatedAt).toLocaleString()}</span>
            </div>

            {[
              { title: 'HR Questions', data: prep.hrQuestions, icon: '👔' },
              { title: 'Technical Questions', data: prep.technicalQuestions, icon: '💻' },
              { title: 'Project Questions', data: prep.projectQuestions, icon: '🎯' },
            ].map(({ title, data: questions, icon }) => {
              if (!questions || questions.length === 0) return null;
              return (
                <div key={title} style={{ marginBottom: '14px' }}>
                  <h4 style={{ fontSize: '13px', fontWeight: 600, color: '#0f172a', marginBottom: '10px' }}>{icon} {title}</h4>
                  {questions.map((q, i) => {
                    const key = `${prep.id}-${title}-${i}`;
                    const question = q.question || q.text || (typeof q === 'string' ? q : JSON.stringify(q));
                    const answer = q.answer || q.sampleAnswer || q.hint || '';
                    return (
                      <div key={key} className="accordion-item">
                        <button className="accordion-header" onClick={() => toggleExpand(key)}>
                          <span style={{ flex: 1, textAlign: 'left' }}>
                            <span style={{ color: '#94a3b8', marginRight: '6px' }}>Q{i + 1}.</span>
                            {question}
                          </span>
                          {answer && (expanded[key]
                            ? <ChevronDown size={15} style={{ color: '#94a3b8', flexShrink: 0 }} />
                            : <ChevronRight size={15} style={{ color: '#94a3b8', flexShrink: 0 }} />
                          )}
                        </button>
                        {expanded[key] && answer && (
                          <div className="accordion-body">
                            <strong style={{ color: '#64748b', fontSize: '11px', textTransform: 'uppercase', letterSpacing: '0.04em' }}>Sample Answer:</strong>
                            <p style={{ margin: '6px 0 0', color: '#475569', lineHeight: 1.6 }}>{answer}</p>
                          </div>
                        )}
                      </div>
                    );
                  })}
                </div>
              );
            })}

            {prep.tips?.length > 0 && (
              <div style={{ marginTop: '14px', padding: '14px', background: '#eff6ff', borderRadius: '10px', border: '1px solid #dbeafe' }}>
                <h4 style={{ fontSize: '12px', fontWeight: 600, color: '#2563eb', marginBottom: '8px', display: 'flex', alignItems: 'center', gap: '5px' }}>
                  <Lightbulb size={13} /> Tips
                </h4>
                <ul style={{ margin: 0, paddingLeft: '18px' }}>
                  {prep.tips.map((t, i) => (
                    <li key={i} style={{ fontSize: '13px', color: '#475569', lineHeight: 1.6, marginBottom: '3px' }}>{t}</li>
                  ))}
                </ul>
              </div>
            )}
          </div>
        ))
      )}
    </div>
  );
}
