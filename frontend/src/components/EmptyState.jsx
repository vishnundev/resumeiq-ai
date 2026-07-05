import { Inbox } from 'lucide-react';

export default function EmptyState({
  icon: Icon = Inbox,
  title = 'Nothing here yet',
  description = '',
  action,
  actionLabel,
}) {
  return (
    <div className="empty-state">
      <div className="empty-state-icon">
        <Icon size={44} />
      </div>
      <h3 style={{ fontSize: '16px', fontWeight: 600, color: '#0f172a', margin: '14px 0 6px' }}>
        {title}
      </h3>
      {description && (
        <p style={{ fontSize: '14px', color: '#64748b', maxWidth: '340px', margin: '0 auto 18px', lineHeight: 1.5 }}>
          {description}
        </p>
      )}
      {action && actionLabel && (
        <button className="btn btn-primary" onClick={action}>
          {actionLabel}
        </button>
      )}
    </div>
  );
}
