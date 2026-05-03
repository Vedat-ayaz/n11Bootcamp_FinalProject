import apiClient from './client'

export interface SellerProfile {
  id: number;
  userId: number;
  storeName: string;
  storeSlug: string;
  description?: string;
  logoUrl?: string;
  contactEmail: string;
  contactPhone?: string;
  taxNumber?: string;
  taxDocumentUrl?: string;
  iban?: string;
  status: 'PENDING_APPROVAL' | 'ACTIVE' | 'SUSPENDED' | 'REJECTED';
  commissionRate: number;
  rejectionReason?: string;
  approvedAt?: string;
  suspendedAt?: string;
  createdAt: string;
}

export interface SellerApplicationRequest {
  storeName: string;
  description?: string;
  contactEmail: string;
  contactPhone?: string;
  taxNumber?: string;
  taxDocumentUrl?: string;
  iban?: string;
}

export interface SellerProfileUpdateRequest {
  storeName: string;
  description?: string;
  contactEmail: string;
  contactPhone?: string;
  logoUrl?: string;
  iban?: string;
}

export const sellerApi = {
  // Apply to become a seller
  apply: async (data: SellerApplicationRequest) => {
    const response = await apiClient.post('/sellers/register', data)
    return response.data;
  },

  // Get current user's seller profile
  getMyProfile: async () => {
    const response = await apiClient.get('/sellers/me', { _suppressToast: true } as any)
    return response.data;
  },

  // Update current user's seller profile
  updateMyProfile: async (data: SellerProfileUpdateRequest) => {
    const response = await apiClient.put('/sellers/me', data)
    return response.data;
  },

  // Get a public seller profile by slug
  getBySlug: async (slug: string) => {
    const response = await apiClient.get(`/sellers/${encodeURIComponent(slug)}`)
    return response.data;
  },

  // Get a public seller profile by userId
  getByUserId: async (userId: number) => {
    const response = await apiClient.get(`/sellers/user/${userId}`)
    return response.data;
  },

  // Upload store logo
  uploadStoreLogo: async (file: File) => {
    const formData = new FormData();
    formData.append('file', file);
    
    const response = await apiClient.post('/sellers/me/logo', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
    return response.data;
  },

  // Get all products of the current seller
  getMyProducts: async (params?: any) => {
    const response = await apiClient.get('/seller/products', { params, _suppressToast: true } as any)
    return response.data;
  },

  // Create a new product as a seller
  createProduct: async (data: any) => {
    const response = await apiClient.post('/seller/products', data)
    return response.data;
  },

  // Update a product as a seller
  updateProduct: async (id: number, data: any) => {
    const response = await apiClient.put(`/seller/products/${id}`, data)
    return response.data;
  },

  // Delete (soft) a product as a seller
  deleteProduct: async (id: number) => {
    const response = await apiClient.delete(`/seller/products/${id}`)
    return response.data;
  },

  // Upload product images
  uploadProductImages: async (productId: number, files: File[]) => {
    const formData = new FormData();
    files.forEach(file => formData.append('files', file));
    
    const response = await apiClient.post(`/seller/products/${productId}/images`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
    return response.data;
  },
  
  // Admin endpoints
  getPendingApplications: async () => {
    const response = await apiClient.get('/admin/sellers/pending')
    return response.data;
  },
  
  getActiveSellers: async () => {
    const response = await apiClient.get('/admin/sellers?status=ACTIVE')
    return response.data;
  },
  
  reviewApplication: async (sellerId: number, data: { approved: boolean, reason?: string }) => {
    const response = await apiClient.post(`/admin/sellers/${sellerId}/review`, data)
    return response.data;
  },

  adminGetById: async (sellerId: number) => {
    const response = await apiClient.get(`/admin/sellers/${sellerId}`)
    return response.data;
  }
};
