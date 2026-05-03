import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { Link, useNavigate } from 'react-router-dom'
import { useMutation } from '@tanstack/react-query'
import { authApi } from '@/api/auth'
import { useAuthStore } from '@/store/authStore'
import { Package, Eye, EyeOff } from 'lucide-react'
import { useState } from 'react'
import toast from 'react-hot-toast'

const schema = z.object({
  firstName: z.string().trim().min(2, 'En az 2 karakter').max(80, 'En fazla 80 karakter'),
  lastName:  z.string().trim().min(2, 'En az 2 karakter').max(80, 'En fazla 80 karakter'),
  email:     z.string().trim().email('Geçerli bir e-posta girin'),
  password:  z.string()
    .min(8, 'En az 8 karakter')
    .max(64, 'En fazla 64 karakter')
    .regex(/^(?=.*[A-Za-z])(?=.*\d).+$/, 'Şifre harf ve rakam içermeli'),
  confirmPassword: z.string(),
}).refine(d => d.password === d.confirmPassword, {
  message: 'Şifreler eşleşmiyor',
  path: ['confirmPassword'],
})

type FormData = z.infer<typeof schema>

export default function RegisterPage() {
  const [showPassword, setShowPassword] = useState(false)
  const navigate = useNavigate()
  const setAuth = useAuthStore(s => s.setAuth)

  const { register, handleSubmit, formState: { errors } } = useForm<FormData>({
    resolver: zodResolver(schema),
  })

  const mutation = useMutation({
    mutationFn: (data: FormData) => authApi.register({
      email: data.email.trim(),
      password: data.password,
      firstName: data.firstName.trim(),
      lastName: data.lastName.trim(),
    }),
    onSuccess: (res) => {
      const d = res.data
      setAuth(d.accessToken, d.refreshToken, d.userId, d.email, d.roles)
      toast.success('Kayıt başarılı! Hoş geldiniz.')
      navigate('/')
    },
  })

  return (
    <div className="min-h-screen bg-gray-50 flex items-center justify-center p-4">
      <div className="w-full max-w-md">
        <div className="text-center mb-8">
          <Link to="/" className="inline-flex items-center gap-2">
            <div className="bg-vedat-primary rounded-xl p-2">
              <Package className="h-7 w-7 text-white" />
            </div>
            <span className="text-2xl font-bold text-vedat-secondary">Vedat</span>
          </Link>
          <h1 className="text-2xl font-bold text-gray-900 mt-4">Üye Ol</h1>
          <p className="text-gray-500 mt-1">Hızlı ve güvenli alışveriş için üye olun</p>
        </div>

        <div className="card shadow-md">
          <form onSubmit={handleSubmit(d => mutation.mutate(d))} className="space-y-4">
            <div className="grid grid-cols-2 gap-3">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Ad</label>
                <input {...register('firstName')} className="input-field" placeholder="Adınız" />
                {errors.firstName && <p className="text-red-500 text-xs mt-1">{errors.firstName.message}</p>}
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Soyad</label>
                <input {...register('lastName')} className="input-field" placeholder="Soyadınız" />
                {errors.lastName && <p className="text-red-500 text-xs mt-1">{errors.lastName.message}</p>}
              </div>
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">E-posta</label>
              <input {...register('email')} type="email" className="input-field" placeholder="ornek@mail.com" />
              {errors.email && <p className="text-red-500 text-xs mt-1">{errors.email.message}</p>}
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Şifre</label>
              <div className="relative">
                <input
                  {...register('password')}
                  type={showPassword ? 'text' : 'password'}
                  className="input-field pr-10"
                  placeholder="En az 8 karakter"
                />
                <button type="button" onClick={() => setShowPassword(v => !v)}
                  className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400">
                  {showPassword ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
                </button>
              </div>
              {errors.password && <p className="text-red-500 text-xs mt-1">{errors.password.message}</p>}
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Şifre Tekrar</label>
              <input
                {...register('confirmPassword')}
                type="password"
                className="input-field"
                placeholder="Şifrenizi tekrar girin"
              />
              {errors.confirmPassword && <p className="text-red-500 text-xs mt-1">{errors.confirmPassword.message}</p>}
            </div>

            <button type="submit" disabled={mutation.isPending} className="btn-primary w-full py-2.5">
              {mutation.isPending ? 'Kayıt yapılıyor...' : 'Üye Ol'}
            </button>
          </form>

          <p className="text-center text-sm text-gray-500 mt-4">
            Zaten hesabınız var mı?{' '}
            <Link to="/login" className="text-vedat-primary font-medium hover:underline">
              Giriş Yap
            </Link>
          </p>
        </div>
      </div>
    </div>
  )
}
