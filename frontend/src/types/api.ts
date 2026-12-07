export interface ApiError {
  timestamp: string;
  status: number;
  errorCode: string;
  message: string;
  path: string;
  details: Array<{ field: string; message: string }>;
}

export interface Page<T> {
  content: T[];
  pageable: {
    pageNumber: number;
    pageSize: number;
    sort: { empty: boolean; sorted: boolean; unsorted: boolean };
    offset: number;
    paged: boolean;
    unpaged: boolean;
  };
  last: boolean;
  totalPages: number;
  totalElements: number;
  size: number;
  number: number;
  sort: { empty: boolean; sorted: boolean; unsorted: boolean };
  first: boolean;
  numberOfElements: number;
  empty: boolean;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  email: string;
  phone?: string;
  password: string;
  fullName: string;
}

export interface RefreshRequest {
  refreshToken: string;
}

export interface UserView {
  publicId: string;
  fullName: string;
  email: string;
  phone: string | null;
  status: string;
}

export interface MakeView {
  id: number;
  code: string;
  nameEn: string;
  namePs: string;
  nameFa: string;
}

export interface ModelView {
  id: number;
  makeId: number;
  code: string;
  nameEn: string;
  namePs: string;
  nameFa: string;
}

export interface Vehicle {
  id: number;
  publicId: string;
  ownerId: number;
  makeId: number;
  modelId: number;
  year: number;
  engine: string;
  transmission: string;
  fuelType: string;
  mileageKm: number;
  color: string;
  vin: string | null;
  deletedAt: string | null;
  createdAt: string;
  updatedAt: string;
  version: number;
}

export interface VehicleRequest {
  makeId: number;
  modelId: number;
  year: number;
  engine: string;
  transmission: string;
  fuelType: string;
  mileageKm: number;
  color: string;
  vin?: string;
}

export type ListingStatus =
  | 'DRAFT'
  | 'PENDING_REVIEW'
  | 'PUBLISHED'
  | 'PAUSED'
  | 'RESERVED'
  | 'SOLD'
  | 'EXPIRED'
  | 'ARCHIVED'
  | 'REJECTED'
  | 'DELETED';

export type ModerationStatus = 'NONE' | 'PENDING' | 'APPROVED' | 'REJECTED';

export interface ListingRequest {
  vehicleId: number;
  title: string;
  description?: string;
  priceAmount?: number;
  currency?: string;
  negotiable?: boolean;
  province?: string;
  district?: string;
  latitude?: number;
  longitude?: number;
}

export interface ListingStatusRequest {
  status: ListingStatus;
}

export interface VehicleView {
  id: number;
  publicId: string;
  makeId: number;
  modelId: number;
  year: number;
  engine: string;
  transmission: string;
  fuelType: string;
  mileageKm: number;
  color: string;
  vin: string | null;
}

export interface MediaView {
  id: number;
  publicId: string;
  mediaType: string;
  contentType: string;
  sortOrder: number;
  primary: boolean;
}

export interface SellerSummary {
  publicId: string;
  fullName: string;
  dealerVerified: boolean;
}

export interface ListingView {
  id: number;
  publicId: string;
  title: string;
  description: string | null;
  priceAmount: number | null;
  currency: string;
  negotiable: boolean;
  province: string | null;
  district: string | null;
  latitude: number | null;
  longitude: number | null;
  status: ListingStatus;
  moderationStatus: ModerationStatus;
  expiresAt: string | null;
  publishedAt: string | null;
  createdAt: string;
  vehicle: VehicleView | null;
  images: MediaView[];
  primaryImage: MediaView | null;
  seller: SellerSummary;
}

export interface Favorite {
  id: number;
  userId: number;
  listingId: number;
  createdAt: string;
}

export interface Conversation {
  id: number;
  publicId: string;
  buyerId: number;
  sellerId: number;
  listingId: number;
  createdAt: string;
  updatedAt: string;
  version: number;
}

export interface Message {
  id: number;
  publicId: string;
  conversationId: number;
  senderId: number;
  content: string;
  readAt: string | null;
  createdAt: string;
  updatedAt: string;
  version: number;
}

export interface ListingSearchParams {
  makeId?: number;
  modelId?: number;
  fuelType?: string;
  transmission?: string;
  color?: string;
  minYear?: number;
  maxYear?: number;
  minPrice?: number;
  maxPrice?: number;
  province?: string;
  status?: ListingStatus;
  page?: number;
  size?: number;
  sortBy?: string;
  sortDir?: 'ASC' | 'DESC';
}