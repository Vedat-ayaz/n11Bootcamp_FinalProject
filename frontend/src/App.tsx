import { BrowserRouter, Routes, Route, Navigate, useLocation } from 'react-router-dom'
import { Suspense, lazy } from 'react'
import { useAuthStore } from '@/store/authStore'
import MainLayout from '@/components/layout/MainLayout'

const HomePage         = lazy(() => import('@/pages/HomePage'))
const LoginPage        = lazy(() => import('@/pages/auth/LoginPage'))
const RegisterPage     = lazy(() => import('@/pages/auth/RegisterPage'))
const ProductListPage  = lazy(() => import('@/pages/product/ProductListPage'))
const ProductDetailPage = lazy(() => import('@/pages/product/ProductDetailPage'))
const CheckoutPage     = lazy(() => import('@/pages/cart/CheckoutPage'))
const OrdersPage       = lazy(() => import('@/pages/order/OrdersPage'))
const OrderDetailPage  = lazy(() => import('@/pages/order/OrderDetailPage'))
const ProfilePage      = lazy(() => import('@/pages/user/ProfilePage'))
const AboutPage        = lazy(() => import('@/pages/corporate/AboutPage'))
const CareersPage      = lazy(() => import('@/pages/corporate/CareersPage'))
const PressPage        = lazy(() => import('@/pages/corporate/PressPage'))
const FaqPage          = lazy(() => import('@/pages/help/FaqPage'))

const AdminLayout       = lazy(() => import('@/pages/admin/AdminLayout'))
const AdminDashboard    = lazy(() => import('@/pages/admin/AdminDashboard'))
const AdminProductsPage = lazy(() => import('@/pages/admin/AdminProductsPage'))
const AdminOrdersPage   = lazy(() => import('@/pages/admin/AdminOrdersPage'))
const AdminCouponsPage  = lazy(() => import('@/pages/admin/AdminCouponsPage'))
const AdminInventoryPage = lazy(() => import('@/pages/admin/AdminInventoryPage'))
const AdminSellersPage   = lazy(() => import('@/pages/admin/AdminSellersPage'))
const AdminSellerDetailPage = lazy(() => import('@/pages/admin/AdminSellerDetailPage'))
const AiIncidentCopilotPage = lazy(() => import('@/pages/admin/ai/AiIncidentCopilotPage'))
const AdminReturnsPage = lazy(() => import('@/pages/admin/AdminReturnsPage'))

const SellerRegisterPage = lazy(() => import('@/pages/seller/SellerRegisterPage'))
const PublicSellerStorePage = lazy(() => import('@/pages/seller/PublicSellerStorePage'))
const SellerLayout = lazy(() => import('@/pages/seller/dashboard/SellerLayout'))
const SellerDashboardPage = lazy(() => import('@/pages/seller/dashboard/SellerDashboardPage'))
const SellerProductsPage = lazy(() => import('@/pages/seller/dashboard/SellerProductsPage'))
const SellerProfileSettings = lazy(() => import('@/pages/seller/dashboard/SellerProfileSettings'))
const SellerReturnsPage = lazy(() => import('@/pages/seller/dashboard/SellerReturnsPage'))
const WishlistPage = lazy(() => import('@/pages/user/WishlistPage'))
const PrivacyPolicyPage = lazy(() => import('@/pages/legal/PrivacyPolicyPage'))
const TermsOfServicePage = lazy(() => import('@/pages/legal/TermsOfServicePage'))
const KvkkPage = lazy(() => import('@/pages/legal/KvkkPage'))
const SecurityPage = lazy(() => import('@/pages/legal/SecurityPage'))
const ReturnsPage = lazy(() => import('@/pages/help/ReturnsPage'))

function RequireAuth({ children }: { children: React.ReactNode }) {
  const isAuthenticated = useAuthStore(s => s.isAuthenticated)
  const location = useLocation()
  if (!isAuthenticated) return <Navigate to="/login" state={{ from: location }} replace />
  return <>{children}</>
}

function RequireAdmin({ children }: { children: React.ReactNode }) {
  const isAdmin = useAuthStore(s => s.isAdmin())
  if (!isAdmin) return <Navigate to="/" replace />
  return <>{children}</>
}

function RequireSeller({ children }: { children: React.ReactNode }) {
  const isSeller = useAuthStore(s => s.isSeller())
  if (!isSeller) return <Navigate to="/" replace />
  return <>{children}</>
}

const PageLoader = () => (
  <div className="flex items-center justify-center min-h-[50vh]">
    <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-vedat-primary" />
  </div>
)

import AiAssistantWidget from '@/components/common/AiAssistantWidget'

export default function App() {
  return (
    <BrowserRouter>
      <Suspense fallback={<PageLoader />}>
        <Routes>
          {/* Public routes with main layout */}
          <Route element={<MainLayout />}>
            <Route path="/" element={<HomePage />} />
            <Route path="/products" element={<ProductListPage />} />
            <Route path="/products/:id" element={<ProductDetailPage />} />
            <Route path="/about" element={<AboutPage />} />
            <Route path="/careers" element={<CareersPage />} />
            <Route path="/press" element={<PressPage />} />
            <Route path="/faq" element={<FaqPage />} />
            <Route path="/privacy-policy" element={<PrivacyPolicyPage />} />
            <Route path="/terms-of-service" element={<TermsOfServicePage />} />
            <Route path="/kvkk" element={<KvkkPage />} />
            <Route path="/security" element={<SecurityPage />} />
            <Route path="/returns" element={<ReturnsPage />} />

            {/* Auth routes */}
            <Route path="/login" element={<LoginPage />} />
            <Route path="/register" element={<RegisterPage />} />

            {/* Protected user routes */}
            <Route path="/checkout" element={<RequireAuth><CheckoutPage /></RequireAuth>} />
            <Route path="/orders" element={<RequireAuth><OrdersPage /></RequireAuth>} />
            <Route path="/orders/:id" element={<RequireAuth><OrderDetailPage /></RequireAuth>} />
            <Route path="/profile" element={<RequireAuth><ProfilePage /></RequireAuth>} />

            {/* Public Seller Store Page */}
            <Route path="/seller-store/:slug" element={<PublicSellerStorePage />} />

            {/* Favoriler */}
            <Route path="/wishlist" element={<RequireAuth><WishlistPage /></RequireAuth>} />
          </Route>

          {/* Satıcı Kayıt Sayfası — Auth gerektirmez */}
          <Route path="/seller-register" element={<SellerRegisterPage />} />

          {/* Admin routes */}
          <Route path="/admin" element={
            <RequireAuth>
              <RequireAdmin>
                <AdminLayout />
              </RequireAdmin>
            </RequireAuth>
          }>
            <Route index element={<AdminDashboard />} />
            <Route path="products" element={<AdminProductsPage />} />
            <Route path="orders" element={<AdminOrdersPage />} />
            <Route path="coupons" element={<AdminCouponsPage />} />
            <Route path="inventory" element={<AdminInventoryPage />} />
            <Route path="sellers" element={<AdminSellersPage />} />
            <Route path="sellers/:id" element={<AdminSellerDetailPage />} />
            <Route path="returns" element={<AdminReturnsPage />} />
            <Route path="ai-incident-copilot" element={<AiIncidentCopilotPage />} />
          </Route>

          {/* Seller routes */}
          <Route path="/seller" element={
            <RequireAuth>
              <RequireSeller>
                <SellerLayout />
              </RequireSeller>
            </RequireAuth>
          }>
            <Route index element={<SellerDashboardPage />} />
            <Route path="products" element={<SellerProductsPage />} />
            <Route path="returns" element={<SellerReturnsPage />} />
            <Route path="profile" element={<SellerProfileSettings />} />
          </Route>

          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
        <AiAssistantWidget />
      </Suspense>
    </BrowserRouter>
  )
}
