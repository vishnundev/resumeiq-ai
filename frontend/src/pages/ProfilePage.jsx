import { useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import { useAuth } from '../context/AuthContext';
import axiosInstance from '../api/axios';
import { FullPageSpinner } from '../components/LoadingSpinner';
import LoadingSpinner from '../components/LoadingSpinner';
import { User, Mail, Shield, Calendar, Save } from 'lucide-react';
import toast from 'react-hot-toast';

export default function ProfilePage() {
  const { user, updateProfile } = useAuth();
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors, isDirty },
  } = useForm();

  useEffect(() => {
    const fetchProfile = async () => {
      try {
        const res = await axiosInstance.get('/auth/profile');
        setProfile(res.data.data);
        reset({ fullName: res.data.data.fullName, email: res.data.data.email });
      } catch {
        toast.error('Failed to load profile');
      } finally {
        setLoading(false);
      }
    };
    fetchProfile();
  }, [reset]);

  const onSubmit = async (data) => {
    setSaving(true);
    try {
      await updateProfile(data);
      toast.success('Profile updated successfully!');
    } catch (err) {
      toast.error(err.response?.data?.message || 'Update failed');
    } finally {
      setSaving(false);
    }
  };

  if (loading) return <FullPageSpinner />;
  if (!profile) return null;

  return (
    <div className="page-container animate-fade-in">
      <div className="page-header">
        <div>
          <h1 className="page-title">Profile</h1>
          <p className="page-subtitle">Manage your account settings</p>
        </div>
      </div>

      <div style={{ maxWidth: '560px' }}>
        {/* Avatar card */}
        <div className="card" style={{ padding: '24px', marginBottom: '20px', display: 'flex', alignItems: 'center', gap: '16px' }}>
          <div
            style={{
              width: '56px',
              height: '56px',
              borderRadius: '12px',
              background: '#2563eb',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              fontSize: '22px',
              fontWeight: 700,
              color: '#fff',
              flexShrink: 0,
            }}
          >
            {profile.fullName?.charAt(0)?.toUpperCase() || 'U'}
          </div>
          <div>
            <div style={{ fontSize: '17px', fontWeight: 600, color: '#0f172a' }}>
              {profile.fullName}
            </div>
            <div style={{ fontSize: '13px', color: '#64748b', display: 'flex', alignItems: 'center', gap: '5px', marginTop: '3px' }}>
              <Shield size={13} /> {profile.role}
            </div>
          </div>
        </div>

        {/* Edit form */}
        <div className="card" style={{ padding: '24px' }}>
          <h3 className="card-title" style={{ marginBottom: '16px' }}>Account Details</h3>
          <form onSubmit={handleSubmit(onSubmit)}>
            <div className="form-group">
              <label className="input-label" htmlFor="profile-name">Full Name</label>
              <input
                id="profile-name"
                type="text"
                className={`input-field ${errors.fullName ? 'error' : ''}`}
                {...register('fullName', { required: 'Name is required', minLength: { value: 2, message: 'Must be at least 2 characters' } })}
              />
              {errors.fullName && <span className="input-error">{errors.fullName.message}</span>}
            </div>

            <div className="form-group" style={{ marginTop: '12px' }}>
              <label className="input-label" htmlFor="profile-email">Email</label>
              <input
                id="profile-email"
                type="email"
                className={`input-field ${errors.email ? 'error' : ''}`}
                {...register('email', { required: 'Email is required', pattern: { value: /^\S+@\S+$/, message: 'Invalid email' } })}
              />
              {errors.email && <span className="input-error">{errors.email.message}</span>}
            </div>

            <div className="divider" />

            <div style={{ display: 'flex', gap: '20px', marginBottom: '16px', flexWrap: 'wrap' }}>
              <div>
                <div style={{ fontSize: '11px', color: '#64748b', textTransform: 'uppercase', letterSpacing: '0.04em', marginBottom: '4px' }}>Role</div>
                <span className="badge badge-info">{profile.role}</span>
              </div>
              <div>
                <div style={{ fontSize: '11px', color: '#64748b', textTransform: 'uppercase', letterSpacing: '0.04em', marginBottom: '4px' }}>Member Since</div>
                <div style={{ fontSize: '14px', color: '#475569', display: 'flex', alignItems: 'center', gap: '4px' }}>
                  <Calendar size={13} />
                  {new Date(profile.createdAt).toLocaleDateString('en-US', { month: 'long', day: 'numeric', year: 'numeric' })}
                </div>
              </div>
            </div>

            <button type="submit" className="btn btn-primary" disabled={saving || !isDirty}>
              {saving ? <LoadingSpinner size={16} /> : <><Save size={15} /> Save Changes</>}
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}
