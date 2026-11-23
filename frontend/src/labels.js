export const roles = { EMPLOYEE: 'Employé', TECHNICIAN: 'Technicien', ADMIN: 'Administrateur' }
export const status = { OPEN: 'Ouvert', ASSIGNED: 'Affecté', IN_PROGRESS: 'En cours', RESOLVED: 'Résolu', CLOSED: 'Clôturé' }
export const priority = { LOW: 'Faible', MEDIUM: 'Moyenne', HIGH: 'Haute', CRITICAL: 'Critique' }
export const category = { NETWORK: 'Réseau', MALWARE: 'Logiciel malveillant', PHISHING: 'Hameçonnage', ACCESS: 'Accès', SOFTWARE: 'Logiciel', HARDWARE: 'Matériel', DATA_LEAK: 'Fuite de données', OTHER: 'Autre' }
export const ref = id => 'INC-' + String(id).padStart(4, '0')
export const date = value => new Intl.DateTimeFormat('fr-FR', { dateStyle: 'short', timeStyle: 'short' }).format(new Date(value))
export const listPaths = { EMPLOYEE: '/incidents/my', TECHNICIAN: '/incidents/assigned', ADMIN: '/admin/incidents' }
