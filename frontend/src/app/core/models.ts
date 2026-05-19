export type UserRole = 'ADMIN' | 'OPERADOR' | 'USER';

export interface AuthUser {
  userId: number;
  username: string;
  email: string;
  role: UserRole;
}

export interface AuthResponse {
  token: string;
  userId: number;
  username: string;
  email: string;
  role: UserRole;
}

export interface Horse {
  id: number;
  name: string;
  father: string;
  mother: string;
  preferredDistance: string;
  preferredTrack: string;
  coatColor: string;
  birthDate: string | null;
  /** Precio de referencia del ejemplar (USD), igual que unitPrice en productos. */
  unitPrice: number;
  hasPhoto: boolean;
  photoUrl: string;
  createdByUserId: number;
  createdAt: string;
}

export interface Product {
  id: number;
  name: string;
  category: string;
  description: string | null;
  unitPrice: number;
  stock: number;
  active: boolean;
  hasPhoto: boolean;
  photoUrl: string;
  createdByUserId: number;
  createdAt: string;
}

export interface AccessUser {
  id: number;
  username: string;
  email: string;
  role: UserRole;
  active: boolean;
  createdAt: string;
}

export interface InventoryMovement {
  id: number;
  productId: number;
  movementType: string;
  quantity: number;
  reason: string;
  performedByUserId: number;
  movementDate: string;
}

export interface AuditLog {
  id: number;
  username: string;
  role: string;
  action: string;
  entityType: string;
  entityId: number | null;
  details: string | null;
  actionDate: string;
}

export interface CartItem {
  key: string;
  label: string;
  price: number;
  qty: number;
  /** product | horse — para mostrar y límites de stock */
  kind?: 'product' | 'horse';
  /** Solo productos: tope al subir cantidad */
  maxStock?: number;
}

export interface RecentItem {
  type: 'horse' | 'product';
  id: number;
  label: string;
  at: string;
}

export type RaceStatus = 'OPEN' | 'CLOSED' | 'FINISHED';

export interface OwnedHorse {
  ownershipId: number;
  horseId: number;
  horseName: string;
  father: string;
  mother: string;
  preferredDistance: string;
  preferredTrack: string;
  coatColor: string;
  unitPrice: number;
  hasPhoto: boolean;
  photoUrl: string;
  ownerUserId: number;
  ownerUsername: string;
  acquiredType: 'CREACION' | 'COMPRA';
  acquiredPrice: number | null;
  acquiredAt: string;
}

export interface RaceRegistration {
  registrationId: number;
  horseId: number;
  horseName: string;
  horseHasPhoto: boolean;
  horsePhotoUrl: string;
  ownerUserId: number;
  ownerUsername: string;
  registeredAt: string;
}

export interface RaceResult {
  firstHorseId: number;
  firstHorseName: string;
  awardedFirst: number;
  secondHorseId: number | null;
  secondHorseName: string | null;
  awardedSecond: number;
  thirdHorseId: number | null;
  thirdHorseName: string | null;
  awardedThird: number;
  recordedByUserId: number;
  recordedAt: string;
}

export interface Race {
  id: number;
  name: string;
  description: string;
  distanceType: string;
  trackType: string;
  maxParticipants: number;
  enrolledCount: number;
  status: RaceStatus;
  prizeFirst: number;
  prizeSecond: number;
  prizeThird: number;
  visibleInMarketplace: boolean;
  createdByUserId: number;
  createdByUsername: string;
  createdAt: string;
  participants: RaceRegistration[];
  result: RaceResult | null;
}

export interface SaleItem {
  id: number;
  productId: number;
  productName: string;
  quantity: number;
  unitPrice: number;
  subtotal: number;
}

export interface Sale {
  id: number;
  customerName: string;
  total: number;
  createdByUserId: number;
  saleDate: string;
  items: SaleItem[];
}
