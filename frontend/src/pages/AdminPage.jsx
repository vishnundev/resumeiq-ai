import { useEffect, useState, useCallback } from 'react';
import axiosInstance from '../api/axios';
import { FullPageSpinner } from '../components/LoadingSpinner';
import EmptyState from '../components/EmptyState';
import {
  Users, FileText, BarChart3, Trash2, Search,
  ChevronLeft, ChevronRight, Shield, Activity, Cpu,
} from 'lucide-react';
import toast from 'react-hot-toast';

const TABS = [
  { id: 'users', label: 'Users', icon: Users },
  { id: 'resumes', label: 'Resumes', icon: FileText },
  { id: 'stats', label: 'Statistics', icon: BarChart3 },
];

export default function AdminPage() {
  const [activeTab, setActiveTab] = useState('users');

  return (
    <div className="page-container animate-fade-in">
      <div className="page-header">
        <div>
          <h1 className="page-title" style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
            <Shield size={22} style={{ color: '#2563eb' }} /> Admin Panel
          </h1>
          <p className="page-subtitle">Manage users, resumes, and usage statistics</p>
        </div>
      </div>

      <div className="tabs" style={{ marginBottom: '20px' }}>
        {TABS.map(({ id, label, icon: Icon }) => (
          <button key={id} className={`tab ${activeTab === id ? 'tab-active' : ''}`} onClick={() => setActiveTab(id)}>
            <Icon size={15} /> {label}
          </button>
        ))}
      </div>

      {activeTab === 'users' && <UsersTab />}
      {activeTab === 'resumes' && <ResumesTab />}
      {activeTab === 'stats' && <StatsTab />}
    </div>
  );
}

function UsersTab() {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  const fetchUsers = useCallback(async () => {
    try {
      const params = { page, size: 10 };
      if (search.trim()) params.search = search.trim();
      const res = await axiosInstance.get('/admin/users', { params });
      setUsers(res.data.data.content || []);
      setTotalPages(res.data.data.totalPages || 0);
    } catch { toast.error('Failed to load users'); }
    finally { setLoading(false); }
  }, [page, search]);

  useEffect(() => { setLoading(true); fetchUsers(); }, [fetchUsers]);

  const handleDelete = async (id, name) => {
    if (!confirm(`Delete user "${name}"? This will also remove their resumes.`)) return;
    try { await axiosInstance.delete(`/admin/users/${id}`); toast.success('User deleted'); fetchUsers(); }
    catch { toast.error('Failed to delete user'); }
  };

  if (loading && users.length === 0) return <FullPageSpinner />;

  return (
    <div>
      <form onSubmit={(e) => { e.preventDefault(); setPage(0); fetchUsers(); }} className="card-flat" style={{ padding: '10px 14px', marginBottom: '16px', display: 'flex', gap: '10px' }}>
        <div className="input-wrapper" style={{ flex: 1 }}>
          <Search size={15} className="input-icon" />
          <input type="text" className="input-field input-with-icon" placeholder="Search by name or email..." value={search} onChange={(e) => setSearch(e.target.value)} />
        </div>
        <button type="submit" className="btn btn-secondary btn-sm">Search</button>
      </form>

      {users.length === 0 ? <EmptyState icon={Users} title="No users found" /> : (
        <>
          <div className="resume-table-wrapper">
            <table className="data-table">
              <thead><tr><th>Name</th><th>Email</th><th>Role</th><th>Resumes</th><th>Joined</th><th style={{ textAlign: 'right' }}>Actions</th></tr></thead>
              <tbody>
                {users.map((u) => (
                  <tr key={u.id}>
                    <td style={{ fontWeight: 600, color: '#0f172a' }}>{u.fullName}</td>
                    <td style={{ fontSize: '13px', color: '#475569' }}>{u.email}</td>
                    <td><span className={`badge ${u.role === 'ADMIN' ? 'badge-info' : 'badge-neutral'}`}>{u.role}</span></td>
                    <td style={{ fontSize: '13px', color: '#64748b' }}>{u.resumeCount ?? '—'}</td>
                    <td style={{ fontSize: '13px', color: '#64748b' }}>{u.createdAt ? new Date(u.createdAt).toLocaleDateString() : '—'}</td>
                    <td>
                      <div className="table-actions">
                        <button className="btn btn-ghost btn-sm" onClick={() => handleDelete(u.id, u.fullName)} title="Delete user" style={{ color: '#dc2626' }}><Trash2 size={15} /></button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          {totalPages > 1 && (
            <div className="pagination">
              <button className="btn btn-secondary btn-sm" disabled={page === 0} onClick={() => setPage((p) => p - 1)}><ChevronLeft size={14} /> Previous</button>
              <span style={{ fontSize: '13px', color: '#64748b' }}>Page {page + 1} of {totalPages}</span>
              <button className="btn btn-secondary btn-sm" disabled={page >= totalPages - 1} onClick={() => setPage((p) => p + 1)}>Next <ChevronRight size={14} /></button>
            </div>
          )}
        </>
      )}
    </div>
  );
}

function ResumesTab() {
  const [resumes, setResumes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  const fetchResumes = useCallback(async () => {
    try {
      const params = { page, size: 10 };
      if (search.trim()) params.search = search.trim();
      const res = await axiosInstance.get('/admin/resumes', { params });
      setResumes(res.data.data.content || []);
      setTotalPages(res.data.data.totalPages || 0);
    } catch { toast.error('Failed to load resumes'); }
    finally { setLoading(false); }
  }, [page, search]);

  useEffect(() => { setLoading(true); fetchResumes(); }, [fetchResumes]);

  const handleDelete = async (id, title) => {
    if (!confirm(`Delete resume "${title}"?`)) return;
    try { await axiosInstance.delete(`/admin/resumes/${id}`); toast.success('Resume deleted'); fetchResumes(); }
    catch { toast.error('Failed to delete resume'); }
  };

  const getStatusBadge = (status) => {
    const map = { UPLOADED: 'badge-info', ANALYZED: 'badge-success', PROCESSING: 'badge-warning', FAILED: 'badge-danger' };
    return map[status] || 'badge-neutral';
  };

  if (loading && resumes.length === 0) return <FullPageSpinner />;

  return (
    <div>
      <form onSubmit={(e) => { e.preventDefault(); setPage(0); fetchResumes(); }} className="card-flat" style={{ padding: '10px 14px', marginBottom: '16px', display: 'flex', gap: '10px' }}>
        <div className="input-wrapper" style={{ flex: 1 }}>
          <Search size={15} className="input-icon" />
          <input type="text" className="input-field input-with-icon" placeholder="Search by title or owner..." value={search} onChange={(e) => setSearch(e.target.value)} />
        </div>
        <button type="submit" className="btn btn-secondary btn-sm">Search</button>
      </form>

      {resumes.length === 0 ? <EmptyState icon={FileText} title="No resumes found" /> : (
        <>
          <div className="resume-table-wrapper">
            <table className="data-table">
              <thead><tr><th>Title</th><th>Owner</th><th>Status</th><th>Date</th><th style={{ textAlign: 'right' }}>Actions</th></tr></thead>
              <tbody>
                {resumes.map((r) => (
                  <tr key={r.id}>
                    <td style={{ fontWeight: 600, color: '#0f172a' }}>{r.resumeTitle}</td>
                    <td style={{ fontSize: '13px', color: '#475569' }}>{r.ownerName || r.ownerEmail || '—'}</td>
                    <td><span className={`badge ${getStatusBadge(r.status)}`}>{r.status}</span></td>
                    <td style={{ fontSize: '13px', color: '#64748b' }}>{r.createdAt ? new Date(r.createdAt).toLocaleDateString() : '—'}</td>
                    <td>
                      <div className="table-actions">
                        <button className="btn btn-ghost btn-sm" onClick={() => handleDelete(r.id, r.resumeTitle)} title="Delete" style={{ color: '#dc2626' }}><Trash2 size={15} /></button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          {totalPages > 1 && (
            <div className="pagination">
              <button className="btn btn-secondary btn-sm" disabled={page === 0} onClick={() => setPage((p) => p - 1)}><ChevronLeft size={14} /> Previous</button>
              <span style={{ fontSize: '13px', color: '#64748b' }}>Page {page + 1} of {totalPages}</span>
              <button className="btn btn-secondary btn-sm" disabled={page >= totalPages - 1} onClick={() => setPage((p) => p + 1)}>Next <ChevronRight size={14} /></button>
            </div>
          )}
        </>
      )}
    </div>
  );
}

function StatsTab() {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetch = async () => {
      try { const res = await axiosInstance.get('/admin/stats'); setStats(res.data.data); }
      catch { toast.error('Failed to load statistics'); }
      finally { setLoading(false); }
    };
    fetch();
  }, []);

  if (loading) return <FullPageSpinner />;
  if (!stats) return <EmptyState icon={BarChart3} title="No statistics available" />;

  const cards = [
    { label: 'Total Users', value: stats.totalUsers ?? '—', icon: Users, color: '#2563eb', bg: '#eff6ff' },
    { label: 'Total Resumes', value: stats.totalResumes ?? '—', icon: FileText, color: '#059669', bg: '#ecfdf5' },
    { label: 'Total Analyses', value: stats.totalAnalyses ?? '—', icon: Activity, color: '#d97706', bg: '#fffbeb' },
    { label: 'API Calls', value: stats.totalApiCalls ?? stats.totalAiUsages ?? '—', icon: Cpu, color: '#7c3aed', bg: '#f5f3ff' },
  ];

  return (
    <div>
      <div className="metrics-grid">
        {cards.map((c, i) => (
          <div key={i} className="card metric-card">
            <div className="metric-icon" style={{ background: c.bg, color: c.color }}>
              <c.icon size={20} />
            </div>
            <div>
              <div className="metric-value">{c.value}</div>
              <div className="metric-label">{c.label}</div>
            </div>
          </div>
        ))}
      </div>

      {Object.entries(stats).filter(([k]) => !['totalUsers', 'totalResumes', 'totalAnalyses', 'totalApiCalls', 'totalAiUsages'].includes(k)).length > 0 && (
        <div className="card" style={{ padding: '20px', marginTop: '16px' }}>
          <h3 className="card-title" style={{ marginBottom: '14px' }}>Detailed Statistics</h3>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(180px, 1fr))', gap: '12px' }}>
            {Object.entries(stats)
              .filter(([k]) => !['totalUsers', 'totalResumes', 'totalAnalyses', 'totalApiCalls', 'totalAiUsages'].includes(k))
              .map(([key, value]) => (
                <div key={key} style={{ padding: '12px', background: '#f8fafc', borderRadius: '8px', border: '1px solid #e2e8f0' }}>
                  <div style={{ fontSize: '11px', color: '#64748b', textTransform: 'uppercase', letterSpacing: '0.04em', marginBottom: '4px' }}>
                    {key.replace(/([A-Z])/g, ' $1').trim()}
                  </div>
                  <div style={{ fontSize: '18px', fontWeight: 700, color: '#0f172a' }}>
                    {typeof value === 'number' ? value.toLocaleString() : String(value)}
                  </div>
                </div>
              ))}
          </div>
        </div>
      )}
    </div>
  );
}
