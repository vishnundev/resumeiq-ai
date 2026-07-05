import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { Link } from 'react-router-dom';
import axiosInstance from '../api/axios';
import { Zap, Mail, ArrowLeft, CheckCircle } from 'lucide-react';
import toast from 'react-hot-toast';
import LoadingSpinner from '../components/LoadingSpinner';

export default function ForgotPasswordPage() {
  const [submitting, setSubmitting] = useState(false);
  const [sent, setSent] = useState(false);

  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm();

  const onSubmit = async (data) => {
    setSubmitting(true);
    try {
      await axiosInstance.post('/auth/forgot-password', { email: data.email });
      setSent(true);
    } catch (err) {
      const msg = err.response?.data?.message || 'Something went wrong. Please try again.';
      toast.error(msg);
    } finally {
      setSubmitting(false);
    }
  };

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

          {sent ? (
            <>
              <div style={{ margin: '20px 0 12px', display: 'flex', justifyContent: 'center' }}>
                <CheckCircle size={44} style={{ color: '#059669' }} />
              </div>
              <h1 style={{ fontSize: '22px', fontWeight: 700, color: '#0f172a', margin: '0 0 8px' }}>
                Check your email
              </h1>
              <p style={{ fontSize: '14px', color: '#64748b', margin: '0 0 20px', lineHeight: 1.6 }}>
                If an account with that email exists, we've sent a password reset link.
              </p>
              <Link to="/login" className="btn btn-primary" style={{ width: '100%' }}>
                <ArrowLeft size={15} /> Back to Sign In
              </Link>
            </>
          ) : (
            <>
              <h1 style={{ fontSize: '22px', fontWeight: 700, color: '#0f172a', margin: '20px 0 4px' }}>
                Forgot password?
              </h1>
              <p style={{ fontSize: '14px', color: '#64748b', margin: 0 }}>
                Enter your email and we'll send you a reset link
              </p>
            </>
          )}
        </div>

        {!sent && (
          <form onSubmit={handleSubmit(onSubmit)} className="auth-form">
            <div className="form-group">
              <label className="input-label" htmlFor="forgot-email">Email</label>
              <div className="input-wrapper">
                <Mail size={15} className="input-icon" />
                <input
                  id="forgot-email"
                  type="email"
                  className={`input-field input-with-icon ${errors.email ? 'error' : ''}`}
                  placeholder="you@example.com"
                  {...register('email', {
                    required: 'Email is required',
                    pattern: { value: /^\S+@\S+$/, message: 'Please enter a valid email' },
                  })}
                />
              </div>
              {errors.email && <span className="input-error">{errors.email.message}</span>}
            </div>

            <button type="submit" className="btn btn-primary btn-lg" style={{ width: '100%' }} disabled={submitting}>
              {submitting ? <LoadingSpinner size={18} /> : 'Send Reset Link'}
            </button>
          </form>
        )}

        {!sent && (
          <div className="auth-footer">
            <Link to="/login" className="auth-link" style={{ fontSize: '13px' }}>
              <ArrowLeft size={13} style={{ display: 'inline', verticalAlign: 'middle' }} /> Back to Sign In
            </Link>
          </div>
        )}
      </div>
    </div>
  );
}
