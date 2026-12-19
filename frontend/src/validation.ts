import type { Profile } from './types';

export type ProfileErrors = Partial<Record<keyof Profile, string>>;
const emailRx = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/;
const nameRx = /^[\p{L}][\p{L}\p{M} .'-]{1,79}$/u;
const textRx = /^[\p{L}\p{N}\p{M}\s.,!?;:'"()&+/#@_-]{2,160}$/u;
const aboutRx = /^[\p{L}\p{N}\p{M}\s.,!?;:'"()&+/#@_-]{20,1000}$/u;
const skillRx = /^[\p{L}\p{N}\p{M}\s.,+#&/-]{2,40}$/u;
const urlRx = /^https:\/\/(www\.)?(linkedin\.com\/in\/|github\.com\/)[A-Za-z0-9._%/-]+\/?$/i;

export function validateProfile(profile: Profile): ProfileErrors {
  const errors: ProfileErrors = {};
  if (!nameRx.test(profile.name.trim())) errors.name = 'Enter a name using 2–80 letters.';
  if (!emailRx.test(profile.email.trim()) || profile.email.length > 254) errors.email = 'Enter a valid email address.';
  if (!textRx.test(profile.role.trim())) errors.role = 'Add a professional role (2–160 characters).';
  if (!textRx.test(profile.location.trim())) errors.location = 'Add a location (2–160 characters).';
  if (!aboutRx.test(profile.about.trim())) errors.about = 'Use 20–1000 characters with letters, numbers, and common punctuation.';
  if (profile.skills.length < 1 || profile.skills.length > 15 || profile.skills.some(s => !skillRx.test(s.trim()))) errors.skills = 'Add 1–15 skills using 2–40 letters, numbers, or common punctuation.';
  if (profile.linkedinUrl && !urlRx.test(profile.linkedinUrl)) errors.linkedinUrl = 'Use a valid linkedin.com/in/ profile URL.';
  if (profile.githubUrl && !urlRx.test(profile.githubUrl)) errors.githubUrl = 'Use a valid github.com/ profile URL.';
  return errors;
}
