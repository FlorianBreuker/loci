export interface UserCreate {
  email: string;
  password: string;
  username: string;
  biography?: string;
  preferences: string[];
  locations: string[];
  avatar?: File;
}

