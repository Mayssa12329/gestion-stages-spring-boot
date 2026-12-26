export type UserRole = 'admin' | 'enseignant' | 'etudiant';

export interface UserSession {
  id: number;
  nom: string;
  email: string;
  role: UserRole;
  token: string;
}

export interface NavItem {
  label: string;
  route: string;
  icon: string;
}

export interface Etudiant {
  id: number;
  nom: string;
  nomFamille: string;
  prenom: string;
  email: string;
  filiere: string;
  niveau: string;
  entreprise: string;
  sujet?: string;
  encadrant: string | null;
  statut: 'Affecté' | 'À affecter';
}

export interface Enseignant {
  id: number;
  nom: string;
  nomFamille: string;
  prenom: string;
  email: string;
  specialite: string;
  stagesEnCours: number;
}

export interface Entreprise {
  id: number;
  nom: string;
  contact: string;
  secteur: string;
  adresse: string;
  stagesEnCours: number;
}

export interface Stage {
  id: number;
  titre: string;
  periode: string;
  dateDebut: string | null;
  dateFin: string | null;
  etudiantId: number | null;
  etudiant: string | null;
  entrepriseId: number;
  entreprise: string;
  encadrantId: number | null;
  encadrant: string | null;
  candidatureId?: number | null;
  offreId?: number | null;
  offreTitre?: string | null;
  backendStatut: 'EN_ATTENTE_AFFECTATION' | 'EN_COURS' | 'TERMINE' | 'ANNULE';
  statut: 'En cours' | 'À affecter' | 'Terminé' | 'Annulé';
}

export interface Reunion {
  id: number;
  stagiaire: string;
  dateHeure: string;
  dateIso?: string;
  lieu: string;
  objet: string;
  statut: 'Prévue' | 'Terminée';
}

export interface Recommandation {
  id: number;
  texte: string;
  date: string;
}

export interface Observation {
  id: number;
  auteur: string;
  etudiant: string;
  titre: string;
  date: string;
  reunionId: number | null;
  type: 'Observation' | 'Recommandation';
  message: string;
  recommandations: Recommandation[];
}

export interface EtapeValidation {
  id: number;
  etudiant: string;
  etape: string;
  dateDeclaration: string;
  statut: 'À valider' | 'Validée';
  valideeLe?: string;
}

export interface Avancement {
  id: number;
  etudiant?: string;
  description: string;
  pourcentage: number;
  date: string;
}

export interface Livrable {
  id: number;
  etudiant?: string;
  titre: string;
  lien: string | null;
  nomFichier?: string | null;
  typeContenu?: string | null;
  avancementId?: number | null;
  avancementDescription?: string | null;
  date: string;
}

export interface OffreStage {
  id: number;
  titre: string;
  description: string;
  dateLimite: string;
  statut: 'OUVERTE' | 'FERMEE';
  entrepriseId: number;
  entreprise: string;
}

export interface Candidature {
  id: number;
  dateCandidature: string;
  statut: 'EN_ATTENTE' | 'ACCEPTEE' | 'REFUSEE';
  lienCV: string;
  etudiantId: number;
  etudiant: string;
  offreId: number;
  offre: string;
}
