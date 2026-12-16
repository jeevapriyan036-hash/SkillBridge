export const SKILL_LEVELS = [
  { value: 'BEGINNER', label: 'Beginner', numeric: 1 },
  { value: 'INTERMEDIATE', label: 'Intermediate', numeric: 2 },
  { value: 'ADVANCED', label: 'Advanced', numeric: 3 }
];

export const LEVEL_LABELS = {
  MISSING: 'Missing (0)',
  BEGINNER: 'Beginner (1)',
  INTERMEDIATE: 'Intermediate (2)',
  ADVANCED: 'Advanced (3)'
};

export const LEVEL_SHORT = {
  MISSING: 'Missing',
  BEGINNER: 'Beginner',
  INTERMEDIATE: 'Intermediate',
  ADVANCED: 'Advanced'
};

export function levelBadgeClass(level) {
  switch (level) {
    case 'ADVANCED':
      return 'badge badge-success';
    case 'INTERMEDIATE':
      return 'badge badge-primary';
    case 'BEGINNER':
      return 'badge badge-warning';
    default:
      return 'badge badge-danger';
  }
}

export function statusBadgeClass(status) {
  switch (status) {
    case 'READY':
    case 'COMPLETED':
      return 'badge badge-success';
    case 'PARTIAL':
    case 'IN_PROGRESS':
      return 'badge badge-warning';
    case 'MISSING':
    case 'HIGH':
      return 'badge badge-danger';
    case 'MEDIUM':
      return 'badge badge-indigo';
    default:
      return 'badge badge-neutral';
  }
}
