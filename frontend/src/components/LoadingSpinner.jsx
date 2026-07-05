export default function LoadingSpinner({ size = 28, className = '' }) {
  return (
    <div
      className={`animate-spin ${className}`}
      style={{
        width: size,
        height: size,
        border: '2.5px solid #e2e8f0',
        borderTopColor: '#2563eb',
        borderRadius: '50%',
      }}
      role="status"
      aria-label="Loading"
    />
  );
}

export function FullPageSpinner() {
  return (
    <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', minHeight: '50vh' }}>
      <LoadingSpinner size={40} />
    </div>
  );
}
