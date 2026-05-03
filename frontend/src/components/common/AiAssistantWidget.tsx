import { useState } from 'react'
import { MessageSquare, Send, X, Bot, ArrowRight } from 'lucide-react'
import { Link } from 'react-router-dom'
import apiClient from '@/api/client'

interface ProductRecommendation {
  id: number
  name: string
  slug: string
  price: number
  mainImageUrl: string
  brand: string
}

export default function AiAssistantWidget() {
  const [isOpen, setIsOpen] = useState(false)
  const [query, setQuery] = useState('')
  const [messages, setMessages] = useState<{ type: 'user' | 'bot'; text: string; products?: ProductRecommendation[] }[]>([
    { type: 'bot', text: 'Merhaba! Ben Vedat AI Alışveriş Danışmanı. Sana nasıl yardımcı olabilirim? (Örn: "Bana siyah XL tişört bul")' }
  ])
  const [loading, setLoading] = useState(false)

  async function handleSend() {
    if (!query.trim() || loading) return
    
    const userMsg = query
    setMessages(prev => [...prev, { type: 'user', text: userMsg }])
    setQuery('')
    setLoading(true)

    try {
      const res = await apiClient.get(`/ai-assistant/recommend`, { params: { q: userMsg } })
      const products = res.data
      
      let botText = products.length > 0 
        ? `İşte senin için bulduğum öneriler:` 
        : `Üzgünüm, kriterlerine uygun ürün bulamadım. Başka bir şey denemek ister misin?`
      
      setMessages(prev => [...prev, { type: 'bot', text: botText, products }])
    } catch (err) {
      setMessages(prev => [...prev, { type: 'bot', text: 'Üzgünüm, şu an bağlantı kuramıyorum. Lütfen sonra tekrar dene.' }])
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="fixed bottom-6 right-6 z-50 flex flex-col items-end">
      {isOpen && (
        <div className="bg-white w-80 sm:w-96 h-[500px] shadow-2xl rounded-2xl border border-slate-200 flex flex-col overflow-hidden mb-4 animate-in fade-in slide-in-from-bottom-4 duration-300">
          {/* Header */}
          <div className="bg-blue-600 p-4 text-white flex items-center justify-between">
            <div className="flex items-center gap-2">
              <Bot className="w-6 h-6" />
              <span className="font-bold">Vedat AI Danışman</span>
            </div>
            <button onClick={() => setIsOpen(false)} className="hover:bg-blue-700 p-1 rounded-lg">
              <X className="w-5 h-5" />
            </button>
          </div>

          {/* Messages */}
          <div className="flex-1 overflow-y-auto p-4 space-y-4 bg-slate-50">
            {messages.map((m, i) => (
              <div key={i} className={`flex ${m.type === 'user' ? 'justify-end' : 'justify-start'}`}>
                <div className={`max-w-[85%] p-3 rounded-2xl text-sm ${
                  m.type === 'user' 
                    ? 'bg-blue-600 text-white rounded-tr-none' 
                    : 'bg-white text-slate-800 shadow-sm border border-slate-100 rounded-tl-none'
                }`}>
                  {m.text}
                  
                  {m.products && m.products.length > 0 && (
                    <div className="mt-3 space-y-2">
                      {m.products.map(p => (
                        <Link 
                          key={p.id} 
                          to={`/products/${p.id}`}
                          className="flex items-center gap-2 bg-slate-50 hover:bg-slate-100 p-2 rounded-xl transition-colors border border-slate-200 group"
                        >
                          <img src={p.mainImageUrl || '/placeholder.png'} className="w-10 h-10 object-cover rounded-lg" alt={p.name} />
                          <div className="flex-1 min-w-0">
                            <p className="font-bold text-slate-900 truncate text-xs">{p.name}</p>
                            <p className="text-[10px] text-blue-600 font-bold">{p.price} ₺</p>
                          </div>
                          <ArrowRight className="w-3 h-3 text-slate-400 group-hover:text-blue-600" />
                        </Link>
                      ))}
                    </div>
                  )}
                </div>
              </div>
            ))}
            {loading && (
              <div className="flex justify-start">
                <div className="bg-white p-3 rounded-2xl shadow-sm border border-slate-100 rounded-tl-none flex gap-1">
                  <div className="w-1.5 h-1.5 bg-slate-300 rounded-full animate-bounce" />
                  <div className="w-1.5 h-1.5 bg-slate-300 rounded-full animate-bounce [animation-delay:0.2s]" />
                  <div className="w-1.5 h-1.5 bg-slate-300 rounded-full animate-bounce [animation-delay:0.4s]" />
                </div>
              </div>
            )}
          </div>

          {/* Input */}
          <div className="p-4 border-t border-slate-100 bg-white">
            <div className="flex items-center gap-2 bg-slate-100 p-1.5 rounded-xl border border-slate-200 focus-within:ring-2 focus-within:ring-blue-500/20 transition-all">
              <input 
                value={query}
                onChange={e => setQuery(e.target.value)}
                onKeyDown={e => e.key === 'Enter' && handleSend()}
                placeholder="Bir şeyler sorun..."
                className="flex-1 bg-transparent border-none outline-none px-2 text-sm text-slate-700 h-9"
              />
              <button 
                onClick={handleSend}
                disabled={loading || !query.trim()}
                className="bg-blue-600 text-white p-2 rounded-lg hover:bg-blue-700 disabled:opacity-50 transition-colors"
              >
                <Send className="w-4 h-4" />
              </button>
            </div>
          </div>
        </div>
      )}

      <button 
        onClick={() => setIsOpen(!isOpen)}
        className="w-14 h-14 bg-blue-600 text-white rounded-full shadow-2xl flex items-center justify-center hover:bg-blue-700 transition-all hover:scale-110 active:scale-95 group"
      >
        {isOpen ? <X className="w-7 h-7" /> : <MessageSquare className="w-7 h-7 group-hover:rotate-12 transition-transform" />}
        {!isOpen && (
          <div className="absolute -top-1 -right-1 w-4 h-4 bg-red-500 rounded-full border-2 border-white animate-pulse" />
        )}
      </button>
    </div>
  )
}
