import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { Zap, Mail, Lock, User, ArrowRight, Eye, EyeOff } from 'lucide-react';
import toast from 'react-hot-toast';
import LoadingSpinner from '../components/LoadingSpinner';

export default function RegisterPage() {
  const { register: registerUser } = useAuth();
  const navigate = useNavigate();
  const [showPassword, setShowPassword] = useState(false);
  const [submitting, setSubmitting] = useState(false);

  const {
    register,
    handleSubmit,
    watch,
    formState: { errors },
  } = useForm();

  const password = watch('password');

  const onSubmit = async (data) => {
    setSubmitting(true);
    try {
      await registerUser(data.fullName, data.email, data.password, data.confirmPassword);
      toast.success('Account created successfully!');
      navigate('/dashboard', { replace: true });
    } catch (err) {
      const msg = err.response?.data?.message || 'Registration failed. Please try again.';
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
            Create your account
          </h1>
          <p style={{ fontSize: '14px', color: '#64748b', margin: 0 }}>
            Get started with resume analysis
          </p>
        </div>

        <form onSubmit={handleSubmit(onSubmit)} className="auth-form">
          <div className="form-group">
            <label className="input-label" htmlFor="reg-name">Full Name</label>
            <div className="input-wrapper">
              <User size={15} className="input-icon" />
              <input
                id="reg-name"
                type="text"
                className={`input-field input-with-icon ${errors.fullName ? 'error' : ''}`}
                placeholder="John Doe"
                {...register('fullName', {
                  required: 'Full name is required',
                  minLength: { value: 2, message: 'Must be at least 2 characters' },
                  maxLength: { value: 100, message: 'Must be under 100 characters' },
                })}
              />
            </div>
            {errors.fullName && <span className="input-error">{errors.fullName.message}</span>}
          </div>

          <div className="form-group">
            <label className="input-label" htmlFor="reg-email">Email</label>
            <div className="input-wrapper">
              <Mail size={15} className="input-icon" />
              <input
                id="reg-email"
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
            <label className="input-label" htmlFor="reg-password">Password</label>
            <div className="input-wrapper">
              <Lock size={15} className="input-icon" />
              <input
                id="reg-password"
                type={showPassword ? 'text' : 'password'}
                className={`input-field input-with-icon ${errors.password ? 'error' : ''}`}
                placeholder="Min 8 characters"
                {...register('password', {
                  required: 'Password is required',
                  minLength: { value: 8, message: 'Must be at least 8 characters' },
                })}
              />
              <button type="button" className="input-toggle" onClick={() => setShowPassword(!showPassword)} tabIndex={-1}>
                {showPassword ? <EyeOff size={15} /> : <Eye size={15} />}
              </button>
            </div>
            {errors.password && <span className="input-error">{errors.password.message}</span>}
          </div>

          <div className="form-group">
            <label className="input-label" htmlFor="reg-confirm">Confirm Password</label>
            <div className="input-wrapper">
              <Lock size={15} className="input-icon" />
              <input
                id="reg-confirm"
                type={showPassword ? 'text' : 'password'}
                className={`input-field input-with-icon ${errors.confirmPassword ? 'error' : ''}`}
                placeholder="Repeat your password"
                {...register('confirmPassword', {
                  required: 'Please confirm your password',
                  validate: (value) => value === password || 'Passwords do not match',
                })}
              />
            </div>
            {errors.confirmPassword && <span className="input-error">{errors.confirmPassword.message}</span>}
          </div>

          <button type="submit" className="btn btn-primary btn-lg" style={{ width: '100%', marginTop: '4px' }} disabled={submitting}>
            {submitting ? <LoadingSpinner size={18} /> : <>Create Account <ArrowRight size={15} /></>}
          </button>
        </form>

        <div className="auth-footer">
          <span style={{ color: '#64748b', fontSize: '14px' }}>Already have an account?</span>{' '}
          <Link to="/login" className="auth-link">Sign in</Link>
        </div>
      </div>
    </div>
  );
}
