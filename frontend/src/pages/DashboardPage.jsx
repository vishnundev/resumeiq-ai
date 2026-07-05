import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import axiosInstance from '../api/axios';
import { FullPageSpinner } from '../components/LoadingSpinner';
import ScoreGauge from '../components/ScoreGauge';
import { FileText, BarChart3, TrendingUp, Clock, ArrowRight, Upload } from 'lucide-react';
import { Doughnut } from 'react-chartjs-2';
import { Chart as ChartJS, ArcElement, Tooltip, Legend } from 'chart.js';
import toast from 'react-hot-toast';

ChartJS.register(ArcElement, Tooltip, Legend);

export default function DashboardPage() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    const fetchDashboard = async () => {
      try {
        const res = await axiosInstance.get('/dashboard');
        setData(res.data.data);
      } catch {
        toast.error('Failed to load dashboard data');
      } finally {
        setLoading(false);
      }
    };
    fetchDashboard();
  }, []);

  if (loading) return <FullPageSpinner />;
  if (!data) return null;

  const statusLabels = data.resumeStatusBreakdown ? Object.keys(data.resumeStatusBreakdown) : [];
  const statusValues = data.resumeStatusBreakdown ? Object.values(data.resumeStatusBreakdown) : [];
  const statusColors = ['#2563eb', '#059669', '#d97706', '#dc2626', '#0d9488'];

  const chartData = {
    labels: statusLabels,
    datasets: [{
      data: statusValues,
      backgroundColor: statusColors.slice(0, statusLabels.length),
      borderColor: '#fff',
      borderWidth: 2,
      hoverOffset: 4,
    }],
  };

  const chartOptions = {
    responsive: true,
    maintainAspectRatio: false,
    cutout: '65%',
    plugins: {
      legend: {
        position: 'bottom',
        labels: { color: '#475569', padding: 14, usePointStyle: true, pointStyleWidth: 8, font: { size: 12, family: 'Inter' } },
      },
    },
  };

  const metrics = [
    { label: 'Total Resumes', value: data.resumeCount, icon: FileText, color: '#2563eb', bg: '#eff6ff' },
    { label: 'Analyses Done', value: data.analysisCount, icon: BarChart3, color: '#059669', bg: '#ecfdf5' },
    { label: 'Average Score', value: data.averageAtsScore ? Math.round(data.averageAtsScore) : '—', icon: TrendingUp, color: '#d97706', bg: '#fffbeb' },
  ];

  return (
    <div className="page-container animate-fade-in">
      <div className="page-header">
        <div>
          <h1 className="page-title">Dashboard</h1>
          <p className="page-subtitle">Your resume analytics at a glance</p>
        </div>
        <button className="btn btn-primary" onClick={() => navigate('/resumes')}>
          <Upload size={15} /> Upload Resume
        </button>
      </div>

      <div className="metrics-grid">
        {metrics.map((m, i) => (
          <div key={i} className="card metric-card">
            <div className="metric-icon" style={{ background: m.bg, color: m.color }}>
              <m.icon size={20} />
            </div>
            <div>
              <div className="metric-value">{m.value}</div>
              <div className="metric-label">{m.label}</div>
            </div>
          </div>
        ))}
      </div>

      <div className="dashboard-grid">
        <div className="card" style={{ padding: '24px', display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center' }}>
          <h3 className="card-title" style={{ marginBottom: '16px' }}>Latest ATS Score</h3>
          {data.latestAtsScore != null ? (
            <ScoreGauge score={data.latestAtsScore} size={160} />
          ) : (
            <p style={{ color: '#94a3b8', fontSize: '14px', textAlign: 'center', padding: '16px 0' }}>
              No analysis yet. Upload and analyze a resume to see your score.
            </p>
          )}
        </div>

        <div className="card" style={{ padding: '24px' }}>
          <h3 className="card-title" style={{ marginBottom: '12px' }}>Resume Status</h3>
          {statusLabels.length > 0 ? (
            <div style={{ height: '200px' }}>
              <Doughnut data={chartData} options={chartOptions} />
            </div>
          ) : (
            <p style={{ color: '#94a3b8', fontSize: '14px', textAlign: 'center', padding: '32px 0' }}>No resumes uploaded yet</p>
          )}
        </div>

        <div className="card" style={{ padding: '24px' }}>
          <h3 className="card-title" style={{ marginBottom: '12px' }}>Latest Resume</h3>
          {data.latestResume ? (
            <div>
              <div style={{ fontSize: '15px', fontWeight: 600, color: '#0f172a', marginBottom: '8px' }}>{data.latestResume.title}</div>
              <div style={{ display: 'flex', gap: '8px', alignItems: 'center', marginBottom: '12px', flexWrap: 'wrap' }}>
                <span className={`badge badge-${data.latestResume.status === 'ANALYZED' ? 'success' : data.latestResume.status === 'UPLOADED' ? 'info' : 'warning'}`}>
                  {data.latestResume.status}
                </span>
                <span style={{ fontSize: '12px', color: '#64748b', display: 'flex', alignItems: 'center', gap: '4px' }}>
                  <Clock size={12} />
                  {new Date(data.latestResume.uploadedAt).toLocaleDateString()}
                </span>
              </div>
              <button className="btn btn-secondary btn-sm" onClick={() => navigate(`/resumes/${data.latestResume.id}`)}>
                View Details <ArrowRight size={13} />
              </button>
            </div>
          ) : (
            <p style={{ color: '#94a3b8', fontSize: '14px' }}>No resumes uploaded yet.</p>
          )}
        </div>

        <div className="card" style={{ padding: '24px' }}>
          <h3 className="card-title" style={{ marginBottom: '12px' }}>Last Analysis</h3>
          {data.lastAnalysis ? (
            <div>
              <div style={{ fontSize: '15px', fontWeight: 600, color: '#0f172a', marginBottom: '8px' }}>{data.lastAnalysis.resumeTitle}</div>
              <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '12px' }}>
                {data.lastAnalysis.atsScore != null && (
                  <span className={`badge ${data.lastAnalysis.atsScore >= 70 ? 'badge-success' : data.lastAnalysis.atsScore >= 40 ? 'badge-warning' : 'badge-danger'}`}>
                    Score: {data.lastAnalysis.atsScore}
                  </span>
                )}
                <span style={{ fontSize: '12px', color: '#64748b', display: 'flex', alignItems: 'center', gap: '4px' }}>
                  <Clock size={12} />
                  {new Date(data.lastAnalysis.analyzedAt).toLocaleDateString()}
                </span>
              </div>
              <button className="btn btn-secondary btn-sm" onClick={() => navigate(`/resumes/${data.lastAnalysis.resumeId}`)}>
                View Analysis <ArrowRight size={13} />
              </button>
            </div>
          ) : (
            <p style={{ color: '#94a3b8', fontSize: '14px' }}>No analyses performed yet.</p>
          )}
        </div>
      </div>

      {data.overallInsights && (
        <div className="card" style={{ padding: '24px', marginTop: '16px' }}>
          <h3 className="card-title" style={{ marginBottom: '10px' }}>Insights</h3>
          <p style={{ fontSize: '14px', color: '#475569', lineHeight: 1.7, margin: 0 }}>{data.overallInsights}</p>
        </div>
      )}
    </div>
  );
}
