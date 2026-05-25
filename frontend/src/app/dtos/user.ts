export interface UserCreate {
  email: string;
  password: string;
  username: string;
  biography?: string;
  preferences: string[];
  locations: string[];
  avatar?: File;
}

export interface UserPreferencesLocations {
  preferences: string[];
  locations: string[];
}

export interface Password {
  currentPassword: string;
  newPassword: string;
}
