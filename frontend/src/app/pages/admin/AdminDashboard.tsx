import { useApp } from '../../context/AppContext';
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, PieChart, Pie, Cell } from 'recharts';
import { Calendar, DollarSign, Users, TrendingUp } from 'lucide-react';

export default function AdminDashboard() {
  const { rooms, bookings } = useApp();

  const totalRevenue = bookings
    .filter(b => b.status === 'completed')
    .reduce((sum, b) => sum + b.totalPrice, 0);

  const activeBookings = bookings.filter(b => b.status === 'confirmed').length;

  const roomBookings = rooms.map(room => ({
    name: room.name,
    bookings: bookings.filter(b => b.roomId === room.id).length
  }));

  const statusData = [
    { name: 'Подтверждено', value: bookings.filter(b => b.status === 'confirmed').length, color: '#22c55e' },
    { name: 'Завершено', value: bookings.filter(b => b.status === 'completed').length, color: '#3b82f6' },
    { name: 'Отменено', value: bookings.filter(b => b.status === 'cancelled').length, color: '#ef4444' },
  ];

  const recentBookings = bookings.slice(0, 5);

  return (
    <div>
      <h1 className="text-3xl font-bold mb-8">Дашборд</h1>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
        <div className="bg-gradient-to-br from-primary/20 to-primary/5 rounded-2xl p-6 border border-primary/20">
          <div className="flex items-center gap-3 mb-2">
            <Calendar className="text-primary" size={24} />
            <h3 className="font-medium text-sm">Активные брони</h3>
          </div>
          <div className="text-3xl font-bold text-primary">{activeBookings}</div>
        </div>

        <div className="bg-gradient-to-br from-secondary/20 to-secondary/5 rounded-2xl p-6 border border-secondary/20">
          <div className="flex items-center gap-3 mb-2">
            <DollarSign className="text-secondary" size={24} />
            <h3 className="font-medium text-sm">Общая выручка</h3>
          </div>
          <div className="text-3xl font-bold text-secondary">{totalRevenue.toLocaleString()} ₽</div>
        </div>

        <div className="bg-gradient-to-br from-muted/50 to-muted/20 rounded-2xl p-6 border border-border">
          <div className="flex items-center gap-3 mb-2">
            <Users className="text-foreground" size={24} />
            <h3 className="font-medium text-sm">Всего залов</h3>
          </div>
          <div className="text-3xl font-bold">{rooms.length}</div>
        </div>

        <div className="bg-gradient-to-br from-blue-500/20 to-blue-500/5 rounded-2xl p-6 border border-blue-500/20">
          <div className="flex items-center gap-3 mb-2">
            <TrendingUp className="text-blue-500" size={24} />
            <h3 className="font-medium text-sm">Всего броней</h3>
          </div>
          <div className="text-3xl font-bold text-blue-500">{bookings.length}</div>
        </div>
      </div>

      <div className="grid lg:grid-cols-2 gap-6 mb-8">
        <div className="bg-card rounded-2xl p-6 border border-border">
          <h2 className="text-xl font-bold mb-4">Загрузка залов</h2>
          <ResponsiveContainer width="100%" height={300}>
            <BarChart data={roomBookings}>
              <CartesianGrid strokeDasharray="3 3" stroke="rgba(166, 161, 94, 0.1)" />
              <XAxis dataKey="name" stroke="#A6A15E" />
              <YAxis stroke="#A6A15E" />
              <Tooltip
                contentStyle={{
                  backgroundColor: '#0d2236',
                  border: '1px solid rgba(166, 161, 94, 0.2)',
                  borderRadius: '12px'
                }}
              />
              <Bar dataKey="bookings" fill="#93032E" radius={[8, 8, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>

        <div className="bg-card rounded-2xl p-6 border border-border">
          <h2 className="text-xl font-bold mb-4">Статусы бронирований</h2>
          <ResponsiveContainer width="100%" height={300}>
            <PieChart>
              <Pie
                data={statusData}
                cx="50%"
                cy="50%"
                labelLine={false}
                label={({ name, value }) => `${name}: ${value}`}
                outerRadius={100}
                fill="#8884d8"
                dataKey="value"
              >
                {statusData.map((entry, index) => (
                  <Cell key={`cell-${index}`} fill={entry.color} />
                ))}
              </Pie>
              <Tooltip
                contentStyle={{
                  backgroundColor: '#0d2236',
                  border: '1px solid rgba(166, 161, 94, 0.2)',
                  borderRadius: '12px'
                }}
              />
            </PieChart>
          </ResponsiveContainer>
        </div>
      </div>

    </div>
  );
}
