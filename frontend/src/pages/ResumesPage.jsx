import { useEffect, useState, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import axiosInstance from '../api/axios';
import { FullPageSpinner } from '../components/LoadingSpinner';
import LoadingSpinner from '../components/LoadingSpinner';
import EmptyState from '../components/EmptyState';
import Modal from '../components/Modal';
import {
  Upload, Search, FileText, Download, Trash2, Eye,
  ChevronLeft, ChevronRight, CloudUpload, X,
} from 'lucide-react';
import toast from 'react-hot-toast';

export default function ResumesPage() {
  const navigate = useNavigate();
  const [resumes, setResumes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [showUpload, setShowUpload] = useState(false);

  const fetchResumes = useCallback(async () => {
    try {
      const params = { page, size: 10 };
      if (search.trim()) params.search = search.trim();
      const res = await axiosInstance.get('/resumes', { params });
      setResumes(res.data.data.content || []);
      setTotalPages(res.data.data.totalPages || 0);
    } catch {
      toast.error('Failed to load resumes');
    } finally {
      setLoading(false);
    }
  }, [page, search]);

  useEffect(() => {
    setLoading(true);
    fetchResumes();
  }, [fetchResumes]);

  const handleDelete = async (id, title) => {
    if (!confirm(`Delete "${title}"? This action cannot be undone.`)) return;
    try {
      await axiosInstance.delete(`/resumes/${id}`);
      toast.success('Resume deleted');
      fetchResumes();
    } catch {
      toast.error('Failed to delete resume');
    }
  };

  const handleDownload = async (id) => {
    try {
      const res = await axiosInstance.get(`/resumes/${id}/download`, { responseType: 'blob' });
      const contentDisposition = res.headers['content-disposition'];
      let filename = 'resume';
      if (contentDisposition) {
        const match = contentDisposition.match(/filename="?(.+?)"?$/);
        if (match) filename = match[1];
      }
      const url = window.URL.createObjectURL(new Blob([res.data]));
      const a = document.createElement('a');
      a.href = url;
      a.download = filename;
      a.click();
      window.URL.revokeObjectURL(url);
    } catch {
      toast.error('Failed to download resume');
    }
  };

  const handleSearch = (e) => {
    e.preventDefault();
    setPage(0);
    fetchResumes();
  };

  const formatFileSize = (bytes) => {
    if (!bytes) return '—';
    if (bytes < 1024) return bytes + ' B';
    if (bytes < 1048576) return (bytes / 1024).toFixed(1) + ' KB';
    return (bytes / 1048576).toFixed(1) + ' MB';
  };

  const formatDate = (dateStr) => {
    if (!dateStr) return '—';
    return new Date(dateStr).toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' });
  };

  const getStatusBadge = (status) => {
    const map = { UPLOADED: 'badge-info', ANALYZED: 'badge-success', PROCESSING: 'badge-warning', FAILED: 'badge-danger' };
    return map[status] || 'badge-neutral';
  };

  if (loading && resumes.length === 0) return <FullPageSpinner />;

  return (
    <div className="page-container animate-fade-in">
      <div className="page-header">
        <div>
          <h1 className="page-title">My Resumes</h1>
          <p className="page-subtitle">Upload, manage, and analyze your resumes</p>
        </div>
        <button className="btn btn-primary" onClick={() => setShowUpload(true)}>
          <Upload size={15} /> Upload Resume
        </button>
      </div>

      <form onSubmit={handleSearch} className="card-flat" style={{ padding: '10px 14px', marginBottom: '20px', display: 'flex', gap: '10px' }}>
        <div className="input-wrapper" style={{ flex: 1 }}>
          <Search size={15} className="input-icon" />
          <input type="text" className="input-field input-with-icon" placeholder="Search resumes by title..." value={search} onChange={(e) => setSearch(e.target.value)} />
        </div>
        <button type="submit" className="btn btn-secondary btn-sm">Search</button>
      </form>

      {resumes.length === 0 ? (
        <EmptyState icon={FileText} title="No resumes yet" description="Upload your first resume to get started with analysis." action={() => setShowUpload(true)} actionLabel="Upload Resume" />
      ) : (
        <>
          <div className="resume-table-wrapper">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Title</th>
                  <th>File</th>
                  <th>Status</th>
                  <th>Date</th>
                  <th style={{ textAlign: 'right' }}>Actions</th>
                </tr>
              </thead>
              <tbody>
                {resumes.map((r) => (
                  <tr key={r.id}>
                    <td>
                      <div style={{ fontWeight: 600, color: '#0f172a' }}>{r.resumeTitle}</div>
                      {r.version > 1 && <span style={{ fontSize: '11px', color: '#94a3b8' }}>v{r.version}</span>}
                    </td>
                    <td>
                      <div style={{ fontSize: '13px', color: '#475569' }}>{r.originalFilename}</div>
                      <div style={{ fontSize: '11px', color: '#94a3b8' }}>{r.fileType?.toUpperCase()} · {formatFileSize(r.fileSize)}</div>
                    </td>
                    <td><span className={`badge ${getStatusBadge(r.status)}`}>{r.status}</span></td>
                    <td style={{ fontSize: '13px', color: '#64748b' }}>{formatDate(r.createdAt)}</td>
                    <td>
                      <div className="table-actions">
                        <button className="btn btn-ghost btn-sm" onClick={() => navigate(`/resumes/${r.id}`)} title="View details"><Eye size={15} /></button>
                        <button className="btn btn-ghost btn-sm" onClick={() => handleDownload(r.id)} title="Download"><Download size={15} /></button>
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

      <UploadModal isOpen={showUpload} onClose={() => setShowUpload(false)} onSuccess={() => { setShowUpload(false); setPage(0); fetchResumes(); }} />
    </div>
  );
}

function UploadModal({ isOpen, onClose, onSuccess }) {
  const [file, setFile] = useState(null);
  const [title, setTitle] = useState('');
  const [uploading, setUploading] = useState(false);
  const [dragOver, setDragOver] = useState(false);

  const handleDrop = (e) => { e.preventDefault(); setDragOver(false); const dropped = e.dataTransfer.files[0]; if (dropped) validateAndSetFile(dropped); };

  const validateAndSetFile = (f) => {
    const validTypes = ['application/pdf', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document'];
    if (!validTypes.includes(f.type)) { toast.error('Only PDF and DOCX files are supported'); return; }
    if (f.size > 10 * 1024 * 1024) { toast.error('File must be under 10MB'); return; }
    setFile(f);
    if (!title) setTitle(f.name.replace(/\.(pdf|docx?)$/i, ''));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!file || !title.trim()) { toast.error('Please provide a file and title'); return; }
    setUploading(true);
    try {
      const formData = new FormData();
      formData.append('file', file);
      formData.append('resumeTitle', title.trim());
      await axiosInstance.post('/resumes/upload', formData, { headers: { 'Content-Type': 'multipart/form-data' } });
      toast.success('Resume uploaded successfully!');
      setFile(null); setTitle(''); onSuccess();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Upload failed. Please try again.');
    } finally { setUploading(false); }
  };

  const handleClose = () => { if (!uploading) { setFile(null); setTitle(''); onClose(); } };

  return (
    <Modal isOpen={isOpen} onClose={handleClose} title="Upload Resume" maxWidth="500px">
      <form onSubmit={handleSubmit}>
        <div
          className={`drop-zone ${dragOver ? 'drop-zone-active' : ''} ${file ? 'drop-zone-has-file' : ''}`}
          onDragOver={(e) => { e.preventDefault(); setDragOver(true); }}
          onDragLeave={() => setDragOver(false)}
          onDrop={handleDrop}
          onClick={() => !file && document.getElementById('file-input').click()}
        >
          <input id="file-input" type="file" accept=".pdf,.docx" style={{ display: 'none' }} onChange={(e) => e.target.files[0] && validateAndSetFile(e.target.files[0])} />
          {file ? (
            <div style={{ display: 'flex', alignItems: 'center', gap: '10px', width: '100%' }}>
              <FileText size={22} style={{ color: '#2563eb', flexShrink: 0 }} />
              <div style={{ flex: 1, minWidth: 0 }}>
                <div style={{ fontWeight: 600, color: '#0f172a', fontSize: '14px', whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>{file.name}</div>
                <div style={{ fontSize: '12px', color: '#94a3b8' }}>{(file.size / 1024).toFixed(1)} KB</div>
              </div>
              <button type="button" className="btn btn-ghost btn-sm" onClick={(e) => { e.stopPropagation(); setFile(null); }}><X size={15} /></button>
            </div>
          ) : (
            <>
              <CloudUpload size={32} style={{ color: '#2563eb', marginBottom: '10px' }} />
              <div style={{ fontSize: '14px', color: '#475569', fontWeight: 500 }}>Drag & drop your resume here</div>
              <div style={{ fontSize: '12px', color: '#94a3b8', marginTop: '4px' }}>or click to browse — PDF or DOCX, max 10MB</div>
            </>
          )}
        </div>

        <div className="form-group" style={{ marginTop: '16px' }}>
          <label className="input-label" htmlFor="resume-title">Resume Title</label>
          <input id="resume-title" type="text" className="input-field" placeholder="e.g., Software Engineer Resume v2" value={title} onChange={(e) => setTitle(e.target.value)} required />
        </div>

        <div style={{ display: 'flex', gap: '10px', marginTop: '16px' }}>
          <button type="button" className="btn btn-secondary" style={{ flex: 1 }} onClick={handleClose} disabled={uploading}>Cancel</button>
          <button type="submit" className="btn btn-primary" style={{ flex: 1 }} disabled={uploading || !file}>
            {uploading ? <LoadingSpinner size={16} /> : <><Upload size={15} /> Upload</>}
          </button>
        </div>
      </form>
    </Modal>
  );
}
