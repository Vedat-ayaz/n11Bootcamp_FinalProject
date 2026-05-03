import { type ClassValue, clsx } from 'clsx'
import { twMerge } from 'tailwind-merge'

export function cn(...inputs: ClassValue[]) {
  return twMerge(clsx(inputs))
}

export function formatCurrency(amount: number): string {
  return new Intl.NumberFormat('tr-TR', {
    style: 'currency',
    currency: 'TRY',
    minimumFractionDigits: 2,
  }).format(amount)
}

export function formatDate(dateStr: string): string {
  return new Intl.DateTimeFormat('tr-TR', {
    day: '2-digit',
    month: 'long',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  }).format(new Date(dateStr))
}

export function orderStatusLabel(status: string): string {
  const labels: Record<string, string> = {
    PENDING_PAYMENT:    'Ödeme Bekleniyor',
    PAYMENT_PROCESSING: 'Ödeme İşleniyor',
    PAYMENT_FAILED:     'Ödeme Başarısız',
    CONFIRMED:          'Onaylandı',
    PREPARING:          'Hazırlanıyor',
    SHIPPED:            'Kargoya Verildi',
    DELIVERED:          'Teslim Edildi',
    CANCELLED:          'İptal Edildi',
    REFUNDED:           'İade Edildi',
  }
  return labels[status] ?? status
}

export function orderStatusColor(status: string): string {
  const colors: Record<string, string> = {
    PENDING_PAYMENT:    'badge-gray',
    PAYMENT_PROCESSING: 'badge-orange',
    PAYMENT_FAILED:     'badge-red',
    CONFIRMED:          'badge-green',
    PREPARING:          'badge-orange',
    SHIPPED:            'badge-orange',
    DELIVERED:          'badge-green',
    CANCELLED:          'badge-red',
    REFUNDED:           'badge-gray',
  }
  return colors[status] ?? 'badge-gray'
}

export function truncate(str: string, length: number): string {
  return str.length > length ? str.slice(0, length) + '…' : str
}
