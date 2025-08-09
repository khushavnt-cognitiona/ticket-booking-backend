export interface Product {
  id: number;
  name: string;
  sku: string;
  description?: string;
  price: number;
  discountPrice?: number;
  stockQuantity: number;
  images: string[];
  categoryId: number;
  vendorId?: number;
  attributes?: Record<string, any>;
  avgRating?: number;
}

export interface Category {
  id: number;
  name: string;
  description?: string;
  parentId?: number | null;
}

export interface UserProfile {
  id: number;
  name: string;
  email: string;
  roles: string[];
}

export interface Paginated<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}