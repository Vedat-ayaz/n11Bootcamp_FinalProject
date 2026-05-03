// ─── API envelope ───────────────────────────────────────────────────────────

export interface VedatApiResponse<T> {
  success: boolean
  data: T
  message: string | null
  timestamp: string
}

export interface VedatPagedResponse<T> {
  content: T[]
  pageNumber: number
  pageSize: number
  totalElements: number
  totalPages: number
  last: boolean
}

// ─── Auth ────────────────────────────────────────────────────────────────────

export interface LoginRequest {
  email: string
  password: string
}

export interface RegisterRequest {
  email: string
  password: string
  firstName: string
  lastName: string
}

export interface AuthResponse {
  accessToken: string
  refreshToken: string
  tokenType: string
  expiresIn: number
  userId: number
  email: string
  roles: string[]
}

// ─── Product ─────────────────────────────────────────────────────────────────

export interface Category {
  id: number
  name: string
  slug: string
  parent?: Category
  parentId?: number
  active?: boolean
  children?: Category[]
  altKategoriler?: Category[]
  imageUrl?: string
}

export interface Product {
  id: number
  name: string
  slug: string
  description: string
  price: number
  discountedPrice?: number | null
  stockQuantity: number
  reservedStock: number
  satilabilirStok: number
  brand: string
  mainImageUrl?: string | null
  categoryId: number
  categoryName: string
  categorySlug: string
  images: ProductImage[]
  active: boolean
  averageRating?: number
  reviewCount?: number
  availableColors?: string[]
  availableSizes?: string[]
  sellerId?: number | null
  storeName?: string | null
  storeSlug?: string | null
}

export interface ProductImage {
  id: number
  imageUrl: string
  storageKey?: string | null
  contentType?: string | null
  sizeBytes?: number | null
  displayOrder?: number
  main?: boolean
  altText?: string
}

export interface ProductReview {
  id: number
  productId: number
  userId: number | null
  userName: string
  rating: number
  comment: string
  createdAt: string
}

export interface ProductFilter {
  categoryId?: number
  category?: string
  minPrice?: number
  maxPrice?: number
  minRating?: number
  onlyDiscounted?: boolean
  search?: string
  inStock?: boolean
  page?: number
  size?: number
  sort?: string
  sellerId?: number
}

// ─── Cart ────────────────────────────────────────────────────────────────────

export interface CartItem {
  cartItemId: string
  productId: number
  productName: string
  productSlug: string
  mainImageUrl: string | null
  unitPrice: number
  quantity: number
  totalPrice: number
}

export interface Cart {
  userId: number
  items: CartItem[]
  kalemSayisi: number
  appliedCouponCode: string | null
  subtotal: number
  discountAmount: number
  totalAmount: number
  updatedAt: string
}

// ─── Order ───────────────────────────────────────────────────────────────────

export type OrderStatus =
  | 'PENDING_PAYMENT'
  | 'PAYMENT_PROCESSING'
  | 'PAYMENT_FAILED'
  | 'CONFIRMED'
  | 'PREPARING'
  | 'SHIPPED'
  | 'DELIVERED'
  | 'CANCELLED'
  | 'REFUNDED'

export interface OrderItem {
  id: number
  productId: number
  productName: string
  productSku: string
  unitPrice: number
  quantity: number
  totalPrice: number
}

export interface Order {
  id: number
  orderNumber: string
  status: OrderStatus
  couponCode: string | null
  subtotal: number
  discountAmount: number
  shippingFee: number
  totalAmount: number
  shippingFullName: string
  shippingPhone: string
  shippingAddressLine: string
  shippingCity: string
  shippingDistrict: string
  items: OrderItem[]
  cancelledReason: string | null
  createdAt: string
}

export interface CreateOrderRequest {
  shippingAddress: {
    fullName: string
    phone: string
    addressLine: string
    city: string
    district?: string
    zipCode?: string
  }
  notes?: string
}

// ─── Payment ─────────────────────────────────────────────────────────────────

export type PaymentStatus = 'PENDING' | 'WAITING_3DS' | 'SUCCESS' | 'FAILED' | 'CANCELLED' | 'REFUNDED'

export interface Payment {
  id: number
  orderNumber: string
  status: PaymentStatus
  amount: number
  currency: string
  htmlContent?: string
  callbackToken?: string
  iyzicoPaymentId?: string
  failureReason?: string
  createdAt: string
}

export interface PaymentRequest {
  orderNumber: string
  savedCardId?: number
  cardHolderName?: string
  cardNumber?: string
  expireMonth?: string
  expireYear?: string
  cvc: string
  saveCard?: boolean
  cardAlias?: string
}

export interface SavedPaymentCard {
  id: number
  alias: string
  cardHolderName: string
  maskedCardNumber: string
  expireMonth: string
  expireYear: string
  cardBrand: string
  defaultCard: boolean
  createdAt: string
}

// ─── User / Address ──────────────────────────────────────────────────────────

export interface Address {
  id: number
  title: string
  fullName: string
  phone: string
  addressLine: string
  city: string
  district?: string
  zipCode?: string
  country: string
  isDefault: boolean
}

export interface UserProfile {
  userId: number
  email: string
  firstName?: string
  lastName?: string
  phone?: string
  avatarUrl?: string
  birthDate?: string
  gender?: string
  adresler: Address[]
  createdAt: string
}

// ─── Coupon (Admin) ──────────────────────────────────────────────────────────

export interface Coupon {
  id: number
  code: string
  discountType: 'PERCENTAGE' | 'FIXED_AMOUNT'
  discountValue: number
  minOrderAmount: number
  usageLimit?: number
  usedCount: number
  expiresAt: string
  active: boolean
}

// ─── Analytics (Admin) ───────────────────────────────────────────────────────

export interface AnalyticsSummary {
  totalRevenue: number
  totalOrders: number
  averageOrderValue: number
  confirmedOrders: number
  pendingPaymentOrders: number
  cancelledOrders: number
  refundedOrders: number
  pendingRefundCount: number
}

export interface SalesByDay {
  date: string
  orderCount: number
  revenue: number
  refundAmount: number
  netRevenue: number
}

export interface TopProduct {
  productId: number
  productName: string
  soldQuantity: number
  revenue: number
}

export interface OrderStatusDistribution {
  status: string
  count: number
  percentage: number
}

// ─── BFF ─────────────────────────────────────────────────────────────────────

export interface ProductDetailsAggregate {
  product: Product
  reviews: ProductReview[]
  similar: Product[]
}

// ─── Returns ──────────────────────────────────────────────────────────────────

export type ReturnStatus =
  | 'REQUESTED'
  | 'APPROVED'
  | 'PRODUCT_RECEIVED'
  | 'COMPLETED'
  | 'REJECTED'

export interface ReturnRequest {
  orderId: number
  orderItemId: number
  quantity: number
  reason: string
  description?: string
}

export interface ReturnResponse {
  id: number
  orderId: number
  orderNumber: string
  productId: number
  productName: string
  quantity: number
  status: ReturnStatus
  reason: string
  description: string | null
  returnCargoCode: string | null
  returnInstructions: string | null
  rejectionReason: string | null
  createdAt: string
  approvedAt: string | null
}
