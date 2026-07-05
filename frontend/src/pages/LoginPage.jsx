import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { Zap, Mail, Lock, ArrowRight, Eye, EyeOff } from 'lucide-react';
import toast from 'react-hot-toast';
import LoadingSpinner from '../components/LoadingSpinner';

export default function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [showPassword, setShowPassword] = useState(false);
  const [submitting, setSubmitting] = useState(false);

  const from = location.state?.from?.pathname || '/dashboard';

  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm();

  const onSubmit = async (data) => {
    setSubmitting(true);
    try {
      await login(data.email, data.password);
      toast.success('Welcome back!');
      navigate(from, { replace: true });
    } catch (err) {
      const msg = err.response?.data?.message || 'Login failed. Please check your credentials.';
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
          <h1 style={{ fontSize: '22px', fontWeight: 700, color: '#0f172a', margin: '20px 0 4px' }}>
            Welcome back
          </h1>
          <p style={{ fontSize: '14px', color: '#64748b', margin: 0 }}>
            Sign in to your account to continue
          </p>
        </div>

        <form onSubmit={handleSubmit(onSubmit)} className="auth-form">
          <div className="form-group">
            <label className="input-label" htmlFor="login-email">Email</label>
            <div className="input-wrapper">
              <Mail size={15} className="input-icon" />
              <input
                id="login-email"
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

          <div className="form-group">
            <label className="input-label" htmlFor="login-password">Password</label>
            <div className="input-wrapper">
              <Lock size={15} className="input-icon" />
              <input
                id="login-password"
                type={showPassword ? 'text' : 'password'}
                className={`input-field input-with-icon ${errors.password ? 'error' : ''}`}
                placeholder="Enter your password"
                {...register('password', { required: 'Password is required' })}
              />
              <button type="button" className="input-toggle" onClick={() => setShowPassword(!showPassword)} tabIndex={-1}>
                {showPassword ? <EyeOff size={15} /> : <Eye size={15} />}
              </button>
            </div>
            {errors.password && <span className="input-error">{errors.password.message}</span>}
          </div>

          <div style={{ textAlign: 'right', marginBottom: '4px' }}>
            <Link to="/forgot-password" className="auth-link" style={{ fontSize: '13px' }}>Forgot password?</Link>
          </div>

          <button type="submit" className="btn btn-primary btn-lg" style={{ width: '100%' }} disabled={submitting}>
            {submitting ? <LoadingSpinner size={18} /> : <>Sign In <ArrowRight size={15} /></>}
          </button>
        </form>

        <div className="auth-footer">
          <span style={{ color: '#64748b', fontSize: '14px' }}>Don't have an account?</span>{' '}
          <Link to="/register" className="auth-link">Sign up</Link>
        </div>
      </div>
    </div>
  );
}
