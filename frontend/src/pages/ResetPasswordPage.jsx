import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { Link, useSearchParams, useNavigate } from 'react-router-dom';
import axiosInstance from '../api/axios';
import { Zap, Lock, ArrowRight, Eye, EyeOff, CheckCircle } from 'lucide-react';
import toast from 'react-hot-toast';
import LoadingSpinner from '../components/LoadingSpinner';

export default function ResetPasswordPage() {
  const [searchParams] = useSearchParams();
  const token = searchParams.get('token');
  const navigate = useNavigate();
  const [showPassword, setShowPassword] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [success, setSuccess] = useState(false);

  const {
    register,
    handleSubmit,
    watch,
    formState: { errors },
  } = useForm();

  const password = watch('newPassword');

  const onSubmit = async (data) => {
    setSubmitting(true);
    try {
      await axiosInstance.post('/auth/reset-password', {
        token,
        newPassword: data.newPassword,
        confirmPassword: data.confirmPassword,
      });
      setSuccess(true);
      toast.success('Password reset successfully!');
    } catch (err) {
      const msg = err.response?.data?.message || 'Reset failed. The link may have expired.';
      toast.error(msg);
    } finally {
      setSubmitting(false);
    }
  };

  if (!token) {
    return (
      <div className="auth-page">
        <div className="auth-card animate-fade-in" style={{ textAlign: 'center' }}>
          <h1 style={{ fontSize: '22px', fontWeight: 700, color: '#0f172a', margin: '0 0 8px' }}>
            Invalid Link
          </h1>
          <p style={{ fontSize: '14px', color: '#64748b', marginBottom: '20px' }}>
            This password reset link is invalid or missing a token.
          </p>
          <Link to="/forgot-password" className="btn btn-primary">Request a New Link</Link>
        </div>
      </div>
    );
  }

  return (
    <div className="auth-page">
      <div className="auth-card animate-fade-in">
        <div className="auth-header">
          <Link to="/" className="auth-logo">
            <div className="sidebar-logo">
              <Zap size={18} color="#fff" />
            </div>
            <span style={{ fontSize: '18px', fontWeight: 700, color: '#0f172a' }}>
              Resume<span className="text-accent">IQ</span>
            </span>
          </Link>

          {success ? (
            <>
              <div style={{ margin: '20px 0 12px', display: 'flex', justifyContent: 'center' }}>
                <CheckCircle size={44} style={{ color: '#059669' }} />
              </div>
              <h1 style={{ fontSize: '22px', fontWeight: 700, color: '#0f172a', margin: '0 0 8px' }}>
                Password Reset!
              </h1>
              <p style={{ fontSize: '14px', color: '#64748b', marginBottom: '20px' }}>
                Your password has been updated. You can now sign in.
              </p>
              <button className="btn btn-primary btn-lg" style={{ width: '100%' }} onClick={() => navigate('/login')}>
                Sign In <ArrowRight size={15} />
              </button>
            </>
          ) : (
            <>
              <h1 style={{ fontSize: '22px', fontWeight: 700, color: '#0f172a', margin: '20px 0 4px' }}>
                Set new password
              </h1>
              <p style={{ fontSize: '14px', color: '#64748b', margin: 0 }}>
                Choose a strong password for your account
              </p>
            </>
          )}
        </div>

        {!success && (
          <form onSubmit={handleSubmit(onSubmit)} className="auth-form">
            <div className="form-group">
              <label className="input-label" htmlFor="reset-password">New Password</label>
              <div className="input-wrapper">
                <Lock size={15} className="input-icon" />
                <input
                  id="reset-password"
                  type={showPassword ? 'text' : 'password'}
                  className={`input-field input-with-icon ${errors.newPassword ? 'error' : ''}`}
                  placeholder="Min 8 characters"
                  {...register('newPassword', {
                    required: 'Password is required',
                    minLength: { value: 8, message: 'Must be at least 8 characters' },
                  })}
                />
                <button type="button" className="input-toggle" onClick={() => setShowPassword(!showPassword)} tabIndex={-1}>
                  {showPassword ? <EyeOff size={15} /> : <Eye size={15} />}
                </button>
              </div>
              {errors.newPassword && <span className="input-error">{errors.newPassword.message}</span>}
            </div>

            <div className="form-group">
              <label className="input-label" htmlFor="reset-confirm">Confirm Password</label>
              <div className="input-wrapper">
                <Lock size={15} className="input-icon" />
                <input
                  id="reset-confirm"
                  type={showPassword ? 'text' : 'password'}
                  className={`input-field input-with-icon ${errors.confirmPassword ? 'error' : ''}`}
                  placeholder="Repeat your password"
                  {...register('confirmPassword', {
                    required: 'Please confirm your password',
                    validate: (v) => v === password || 'Passwords do not match',
                  })}
                />
              </div>
              {errors.confirmPassword && <span className="input-error">{errors.confirmPassword.message}</span>}
            </div>

            <button type="submit" className="btn btn-primary btn-lg" style={{ width: '100%' }} disabled={submitting}>
              {submitting ? <LoadingSpinner size={18} /> : <>Reset Password <ArrowRight size={15} /></>}
            </button>
          </form>
        )}
      </div>
    </div>
  );
}
