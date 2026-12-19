export interface Profile {
  id?: number;
  name: string;
  email: string;
  role: string;
  location: string;
  about: string;
  skills: string[];
  linkedinUrl: string;
  githubUrl: string;
}

export interface User { id: number; name: string; email: string }
export interface AuthResponse { token: string; user: User; profile?: Profile | null }
export interface Connection {
  id: number;
  profile: Profile;
  status: 'PENDING' | 'CONNECTED';
  direction: 'INCOMING' | 'OUTGOING';
}
