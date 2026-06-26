import { useState } from 'react';
import { useNavigate } from 'react-router';
import { useApp } from './../context/AppContext';
import { User, Lock, Mail } from 'lucide-react';
import { toast } from 'sonner';
import { SyntheticEvent } from 'react';

export default function LoginPage() {
  const { login, register } = useApp();
  const navigate = useNavigate();

  const [mode, setMode] = useState<'login' | 'register'>('login');
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [role, setRole] = useState<'user' | 'admin'>('user');
  const [isLoading, setIsLoading] = useState(false);

  const handleSubmit = async (e: SyntheticEvent) => {
    e.preventDefault();
    setIsLoading(true);

    if (mode === 'register') {
      const success = await register(name, email, password);
      setIsLoading(false);

      if (success) {
        toast.success('Пользователь зарегистрирован!');
        navigate('/');
      } else {
        toast.error('Не удалось зарегистрироваться. Возможно, такая почта или имя уже заняты');
      }
      return;
    }

    const success = await login(email, password, role);
    setIsLoading(false);

    if (success) {
      toast.success('Успешный вход!');
      navigate(role === 'admin' ? '/admin' : '/');
    } else {
      toast.error('Неверные данные для входа');
    }
  };

  const switchMode = (newMode: 'login' | 'register') => {
    setMode(newMode);
    setRole('user');
  };

  return (
    <div className="min-h-screen flex items-center justify-center px-4 py-12">
      <div className="w-full max-w-md">
        <div className="text-center mb-8">
          <div className="w-20 h-20 mx-auto mb-4 rounded-full bg-gradient-to-br from-primary to-secondary flex items-center justify-center">
            <User size={40} />
          </div>
          <h1 className="text-3xl font-bold mb-2">
            {mode === 'login' ? 'Вход в систему' : 'Регистрация'}
          </h1>
          <p className="text-muted-foreground">
            {mode === 'login'
              ? 'Войдите для доступа к своему аккаунту'
              : 'Создайте новый пользовательский аккаунт'}
          </p>
        </div>

        <div className="bg-card p-8 rounded-3xl border border-border">
          <div className="flex gap-2 mb-6 p-1 bg-muted rounded-2xl">
            <button
              type="button"
              onClick={() => switchMode('login')}
              className={`flex-1 py-2 px-4 rounded-xl transition ${
                mode === 'login'
                  ? 'bg-primary text-primary-foreground'
                  : 'hover:bg-background'
              }`}
            >
              Вход
            </button>
            <button
              type="button"
              onClick={() => switchMode('register')}
              className={`flex-1 py-2 px-4 rounded-xl transition ${
                mode === 'register'
                  ? 'bg-primary text-primary-foreground'
                  : 'hover:bg-background'
              }`}
            >
              Регистрация
            </button>
          </div>

          {mode === 'login' && (
            <div className="flex gap-2 mb-6 p-1 bg-muted rounded-2xl">
              <button
                type="button"
                onClick={() => setRole('user')}
                className={`flex-1 py-2 px-4 rounded-xl transition ${
                  role === 'user'
                    ? 'bg-primary text-primary-foreground'
                    : 'hover:bg-background'
                }`}
              >
                Пользователь
              </button>
              <button
                type="button"
                onClick={() => setRole('admin')}
                className={`flex-1 py-2 px-4 rounded-xl transition ${
                  role === 'admin'
                    ? 'bg-primary text-primary-foreground'
                    : 'hover:bg-background'
                }`}
              >
                Администратор
              </button>
            </div>
          )}

          <form onSubmit={handleSubmit} className="space-y-6">
            {mode === 'register' && (
              <div>
                <label className="block mb-2 text-sm">Имя</label>
                <div className="relative">
                  <User size={20} className="absolute left-3 top-1/2 -translate-y-1/2 text-muted-foreground" />
                  <input
                    type="text"
                    value={name}
                    onChange={(e) => setName(e.target.value)}
                    className="w-full pl-10 pr-4 py-3 rounded-xl bg-input-background border border-border focus:border-primary focus:outline-none transition"
                    placeholder="Ваше имя"
                    required
                  />
                </div>
              </div>
            )}

            <div>
              <label className="block mb-2 text-sm">Email</label>
              <div className="relative">
                <Mail size={20} className="absolute left-3 top-1/2 -translate-y-1/2 text-muted-foreground" />
                <input
                  type="email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  className="w-full pl-10 pr-4 py-3 rounded-xl bg-input-background border border-border focus:border-primary focus:outline-none transition"
                  placeholder={role === 'user' ? 'user@example.com' : 'admin@example.com'}
                  required
                />
              </div>
            </div>

            <div>
              <label className="block mb-2 text-sm">Пароль</label>
              <div className="relative">
                <Lock size={20} className="absolute left-3 top-1/2 -translate-y-1/2 text-muted-foreground" />
                <input
                  type="password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  className="w-full pl-10 pr-4 py-3 rounded-xl bg-input-background border border-border focus:border-primary focus:outline-none transition"
                  placeholder="••••••••"
                  required
                />
              </div>
            </div>

            <button
              type="submit"
              disabled={isLoading}
              className="w-full py-3 bg-primary hover:bg-primary/80 rounded-xl transition font-medium disabled:opacity-50 disabled:cursor-not-allowed"
            >
              {isLoading
                ? mode === 'login' ? 'Вход...' : 'Регистрация...'
                : mode === 'login' ? 'Войти' : 'Зарегистрироваться'}
            </button>
          </form>

          {mode === 'login' && (
            <div className="mt-6 p-4 bg-muted/50 rounded-xl">
              <p className="text-sm text-muted-foreground mb-2">Тестовые данные:</p>
              <div className="text-sm space-y-1">
                <div><strong>Пользователь:</strong> user@example.com / password</div>
                <div><strong>Админ:</strong> admin@example.com / admin</div>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
